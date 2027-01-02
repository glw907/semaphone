package io.github.glw907.semaphone.dialer.placing

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.database.ContentObserver
import android.provider.BlockedNumberContract
import android.provider.BlockedNumberContract.BlockedNumbers as Table
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** LineageOS's own list. The dialer role lets us read and change it. */
internal class PhoneBlockedNumbers(
    private val context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : BlockedNumbers {
    private val resolver = context.contentResolver

    private val changes: Flow<Unit> = callbackFlow {
        val observer =
            object : ContentObserver(null) {
                override fun onChange(selfChange: Boolean) {
                    trySend(Unit)
                }
            }
        resolver.registerContentObserver(Table.CONTENT_URI, true, observer)
        trySend(Unit)
        awaitClose { resolver.unregisterContentObserver(observer) }
    }.conflate()

    override val all: Flow<List<String>?> = atEachChange { read(null) }

    override fun isBlocked(number: String): Flow<Boolean?> = atEachChange {
        val numbers = waysToWrite(number)
        if (numbers.isEmpty()) false else read(numbers)?.isNotEmpty()
    }

    /** The rows that hold one of [numbers], or every row when it is null. */
    private fun read(numbers: List<String>?): List<String>? = resolver.query(
        Table.CONTENT_URI,
        arrayOf(Table.COLUMN_ORIGINAL_NUMBER),
        numbers?.let(::holding),
        numbers?.let(::twice),
        "${Table.COLUMN_ID} DESC"
    )?.use { rows -> buildList { while (rows.moveToNext()) add(rows.getString(0)) } }

    private fun holding(numbers: List<String>): String {
        val marks = numbers.joinToString { "?" }
        return "${Table.COLUMN_ORIGINAL_NUMBER} IN ($marks) OR " +
            "${Table.COLUMN_E164_NUMBER} IN ($marks)"
    }

    private fun twice(numbers: List<String>) = (numbers + numbers).toTypedArray()

    private fun <T> atEachChange(read: () -> T?): Flow<T?> = changes.map {
        try {
            read()
        } catch (_: SecurityException) {
            null
        }
    }.distinctUntilChanged().flowOn(io)

    override suspend fun block(number: String) = change {
        val full = withCountryCode(number, countries()) ?: return@change Blocking.NOT_A_NUMBER
        val row = ContentValues().apply {
            put(Table.COLUMN_ORIGINAL_NUMBER, full)
            // A short code has no international form, and LineageOS then matches its text.
            if (full.startsWith("+")) put(Table.COLUMN_E164_NUMBER, full)
        }
        // LineageOS answers with row -1 when it couldn't write.
        val written = resolver.insert(Table.CONTENT_URI, row)
        if (written != null && ContentUris.parseId(written) >= 0) {
            Blocking.DONE
        } else {
            Blocking.NOT_ALLOWED
        }
    }

    /**
     * It deletes the rows itself. `BlockedNumberContract.unblock` tells no observer, and it adds
     * the country the phone is in now, which abroad could unblock someone else.
     */
    override suspend fun unblock(number: String) = change {
        val numbers = waysToWrite(number)
        if (numbers.isNotEmpty()) {
            resolver.delete(Table.CONTENT_URI, holding(numbers), twice(numbers))
        }
        Blocking.DONE
    }

    /**
     * LineageOS's Phone app may have stored the text as it was given, so both are looked for. An
     * empty number, such as a hidden caller's, has none. LineageOS keeps an empty international
     * form for each short code, so looking for one would find them all.
     */
    private fun waysToWrite(number: String): List<String> =
        listOfNotNull(number, withCountryCode(number, countries()))
            .filter(String::isNotEmpty)
            .distinct()

    private suspend fun change(write: () -> Blocking): Blocking = withContext(io) {
        try {
            if (BlockedNumberContract.canCurrentUserBlockNumbers(context)) {
                write()
            } else {
                Blocking.NOT_MAIN_USER
            }
        } catch (_: SecurityException) {
            Blocking.NOT_ALLOWED
        }
    }

    /** The SIM's country is first, because a saved number is a home number while traveling. */
    private fun countries(): List<String> {
        val telephony = context.getSystemService(TelephonyManager::class.java)
        return listOf(
            telephony.simCountryIso.orEmpty(),
            telephony.networkCountryIso.orEmpty(),
            Locale.getDefault().country
        )
    }
}

/**
 * The number as `+`, its country code, and the rest. A number with no such form, such as a short
 * code, stays as its digits. Null when it holds a letter or no digit.
 *
 * @param countries two-letter codes. The first that isn't empty says where the number is from.
 */
internal fun withCountryCode(number: String, countries: List<String>): String? {
    if (number.any(Char::isLetter)) return null
    val digits = numberIn(number)?.let(::beforePause) ?: return null
    if (digits.none(Char::isDigit)) return null
    val country = countries.firstOrNull(String::isNotEmpty).orEmpty().uppercase(Locale.ROOT)
    return PhoneNumberUtils.formatNumberToE164(digits, country) ?: digits
}
