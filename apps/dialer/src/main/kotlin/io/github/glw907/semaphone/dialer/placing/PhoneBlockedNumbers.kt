package io.github.glw907.semaphone.dialer.placing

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

    override val all: Flow<List<String>?> = atEachChange {
        resolver.query(
            Table.CONTENT_URI,
            arrayOf(Table.COLUMN_ORIGINAL_NUMBER),
            null,
            null,
            "${Table.COLUMN_ID} DESC"
        )?.use { rows -> buildList { while (rows.moveToNext()) add(rows.getString(0)) } }
    }

    override fun isBlocked(number: String): Flow<Boolean?> = atEachChange {
        waysToWrite(number).any { BlockedNumberContract.isBlocked(context, it) }
    }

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
        if (resolver.insert(Table.CONTENT_URI, row) != null) {
            Blocking.DONE
        } else {
            Blocking.NOT_ALLOWED
        }
    }

    override suspend fun unblock(number: String) = change {
        waysToWrite(number).forEach { BlockedNumberContract.unblock(context, it) }
        Blocking.DONE
    }

    /** LineageOS's Phone app may have stored the text as it was given, so both are looked for. */
    private fun waysToWrite(number: String): List<String> =
        listOfNotNull(number, withCountryCode(number, countries())).distinct()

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
 * code, stays as its digits. Null when there is no digit in it.
 *
 * @param countries two-letter codes. The first that isn't empty says where the number is from.
 */
internal fun withCountryCode(number: String, countries: List<String>): String? {
    val digits = numberIn(number)?.let(::beforePause) ?: return null
    if (digits.none(Char::isDigit)) return null
    val country = countries.firstOrNull(String::isNotEmpty).orEmpty().uppercase(Locale.ROOT)
    return PhoneNumberUtils.formatNumberToE164(digits, country) ?: digits
}
