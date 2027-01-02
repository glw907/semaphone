package io.github.glw907.semaphone.dialer.history

import android.annotation.SuppressLint
import android.content.ContentResolver
import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.net.Uri
import android.provider.CallLog.Calls
import android.provider.ContactsContract
import android.provider.ContactsContract.PhoneLookup
import android.telecom.TelecomManager
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/** Telecom writes a row for each call. Names come from Contacts, and never from that row. */
internal class PhoneHistory(
    private val context: Context,
    io: CoroutineDispatcher = Dispatchers.IO
) : History {
    private val resolver = context.contentResolver

    override val entries: Flow<List<Entry>?> = combine(
        resolver.changesOf(Calls.CONTENT_URI).map { readCalls() },
        // A change in Contacts starts with nothing remembered.
        resolver.changesOf(ContactsContract.AUTHORITY_URI).map { SavedNumbers(resolver) }
    ) { calls, saved ->
        val country = country()
        calls?.let { entriesOf(it, saved::personOf) { a, b -> isSameNumber(a, b, country) } }
    }.distinctUntilChanged().flowOn(io)

    /** It does nothing when Phone doesn't hold the phone role. The calls then stay new. */
    // Lint asks for a permission only system apps get. LineageOS takes the phone role in its place.
    @SuppressLint("MissingPermission")
    override fun clearMissedNotice() {
        try {
            context.getSystemService(TelecomManager::class.java).cancelMissedCallsNotification()
        } catch (_: SecurityException) {
            // The app that does hold the role clears it.
        }
    }

    private fun readCalls(): List<LoggedCall>? = resolver.read(Calls.CONTENT_URI, callColumns) {
        val country = country()
        buildList { while (it.moveToNext()) callIn(it, country)?.let(::add) }
    }

    private fun callIn(row: Cursor, country: String): LoggedCall? {
        val outcome = outcomeOf(row.getInt(2)) ?: return null
        val allowed = row.getInt(1) == Calls.PRESENTATION_ALLOWED
        val number = row.getString(3)?.takeIf { allowed && it.isNotBlank() }
        return LoggedCall(
            id = row.getLong(0),
            number = number,
            shown = number?.let { shown(it, country) },
            outcome = outcome,
            at = row.getLong(4),
            seconds = row.getLong(5),
            // Telecom marks a call of any kind as new, and only takes the mark off missed ones.
            isNew = outcome == Outcome.MISSED && row.getInt(6) != 0
        )
    }

    /** ContactsProvider also compares numbers by the country that the phone is in. */
    private fun country(): String {
        val telephony = context.getSystemService(TelephonyManager::class.java)
        return listOf(telephony.networkCountryIso, telephony.simCountryIso)
            .firstOrNull { !it.isNullOrEmpty() }
            ?: Locale.getDefault().country
    }
}

private val callColumns = arrayOf(
    Calls._ID,
    Calls.NUMBER_PRESENTATION,
    Calls.TYPE,
    Calls.NUMBER,
    Calls.DATE,
    Calls.DURATION,
    Calls.NEW
)

/** Null for a row that the list leaves out, such as a blocked call. */
private fun outcomeOf(type: Int): Outcome? = when (type) {
    Calls.INCOMING_TYPE, Calls.ANSWERED_EXTERNALLY_TYPE -> Outcome.CALLED_YOU
    Calls.OUTGOING_TYPE -> Outcome.YOU_CALLED
    Calls.MISSED_TYPE -> Outcome.MISSED
    Calls.REJECTED_TYPE -> Outcome.DECLINED
    else -> null
}

/** Who each number belongs to. It asks Contacts once for each, however often the calls change. */
private class SavedNumbers(private val resolver: ContentResolver) {
    private val people = mutableMapOf<String, Person?>()

    fun personOf(number: String): Person? {
        if (number !in people) people[number] = find(number)
        return people[number]
    }

    private fun find(number: String): Person? {
        // Contacts would look for the digits in an internet address.
        if (isInternetAddress(number)) return null
        val address = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
        return resolver.read(address, arrayOf(PhoneLookup.LOOKUP_KEY, PhoneLookup.DISPLAY_NAME)) {
            val key = if (it.moveToFirst()) it.getString(0) else null
            if (key == null) null else Person(key, name = it.getString(1)?.ifBlank { null })
        }
    }
}

/** Whether two numbers that nobody saved are one. Seven digits alone match no longer number. */
internal fun isSameNumber(a: String, b: String, country: String): Boolean = when {
    a == b -> true
    isInternetAddress(a) || isInternetAddress(b) -> false
    else -> PhoneNumberUtils.areSamePhoneNumber(a, b, country)
}

/** The number as it is written in [country], or as it came when it is no phone number. */
private fun shown(number: String, country: String): String = when {
    isInternetAddress(number) -> number
    else -> PhoneNumberUtils.formatNumber(number, country) ?: number
}

/** An internet call can come from an address, such as `sam@example.com`. */
private fun isInternetAddress(number: String) = '@' in number

/** Null when Phone may not read [address], or when LineageOS can't answer. */
private fun <T> ContentResolver.read(
    address: Uri,
    columns: Array<String>,
    from: (Cursor) -> T
): T? = try {
    query(address, columns, null, null)?.use(from)
} catch (_: SecurityException) {
    null
}

/** Sends at once, then at each change. Without the permission to read it, nothing more comes. */
private fun ContentResolver.changesOf(address: Uri): Flow<Unit> = callbackFlow {
    val observer =
        object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
    try {
        registerContentObserver(address, true, observer)
    } catch (_: SecurityException) {
        // LineageOS refuses to report changes to an app that may not read.
    }
    trySend(Unit)
    awaitClose { unregisterContentObserver(observer) }
}.conflate()
