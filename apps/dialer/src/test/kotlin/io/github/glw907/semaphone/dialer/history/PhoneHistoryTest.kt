package io.github.glw907.semaphone.dialer.history

import android.app.Application
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.CallLog
import android.provider.CallLog.Calls
import android.provider.ContactsContract
import android.provider.ContactsContract.PhoneLookup
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowTelecomManager

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [NoticeTelecom::class])
class PhoneHistoryTest {
    private val context: Application = RuntimeEnvironment.getApplication()
    private val calls = Robolectric.setupContentProvider(CallRows::class.java, CallLog.AUTHORITY)
    private val contacts =
        Robolectric.setupContentProvider(ContactRows::class.java, ContactsContract.AUTHORITY)
    private val io = UnconfinedTestDispatcher()
    private val history = PhoneHistory(context, io)

    @Before
    fun joinANetwork() {
        shadowOf(context.getSystemService(TelephonyManager::class.java)).setNetworkCountryIso("us")
    }

    private suspend fun read() = history.entries.first()

    @Test
    fun aCallIsReadWhole() = runTest(io) {
        calls.add(Calls.INCOMING_TYPE, at = 5_000, seconds = 42)
        assertEquals(
            LoggedCall(
                id = 1,
                number = "9075550142",
                outcome = Outcome.CALLED_YOU,
                at = 5_000,
                seconds = 42,
                shown = "(907) 555-0142"
            ),
            read()?.single()?.latest
        )
    }

    @Test
    fun eachKindOfCallHasItsWords() = runTest(io) {
        val words = mapOf(
            Calls.INCOMING_TYPE to "Called you",
            Calls.ANSWERED_EXTERNALLY_TYPE to "Called you",
            Calls.OUTGOING_TYPE to "You called",
            Calls.MISSED_TYPE to "Missed",
            Calls.REJECTED_TYPE to "You declined"
        )
        for ((type, said) in words) {
            calls.rows.clear()
            calls.add(type)
            assertEquals(said, read()?.single()?.words)
        }
    }

    @Test
    fun onlyAMissedCallIsNew() = runTest(io) {
        calls.add(Calls.MISSED_TYPE, number = "9075550101")
        calls.add(Calls.MISSED_TYPE, number = "9075550102", new = 0)
        calls.add(Calls.REJECTED_TYPE, number = "9075550103")
        calls.add(Calls.INCOMING_TYPE, number = "9075550104")
        assertEquals(
            listOf("9075550101"),
            read()?.filter(Entry::isNew)?.map { it.latest.number }
        )
    }

    @Test
    fun aBlockedCallAndAVoicemailAreLeftOut() = runTest(io) {
        calls.add(Calls.BLOCKED_TYPE)
        calls.add(Calls.VOICEMAIL_TYPE)
        assertEquals(emptyList<Entry>(), read())
    }

    @Test
    fun aNumberThatMayNotBeShownIsNeverRead() = runTest(io) {
        val kinds = listOf(
            Calls.PRESENTATION_RESTRICTED,
            Calls.PRESENTATION_UNKNOWN,
            Calls.PRESENTATION_PAYPHONE,
            Calls.PRESENTATION_UNAVAILABLE
        )
        for (kind in kinds) calls.add(Calls.MISSED_TYPE, presentation = kind)
        calls.add(Calls.MISSED_TYPE, number = "")
        contacts.people["9075550142"] = Person("a", "Anna")
        assertEquals(List(5) { null }, read()?.map { it.latest.number })
        assertEquals(List(5) { null }, read()?.map { it.person })
    }

    @Test
    fun theNameComesFromContacts() = runTest(io) {
        calls.add(Calls.INCOMING_TYPE)
        contacts.people["9075550142"] = Person("a", "Anna")
        assertEquals(Person("a", "Anna"), read()?.single()?.person)
        contacts.people["9075550142"] = Person("a", "")
        assertEquals(Person("a", null), read()?.single()?.person)
    }

    @Test
    fun whatIsNoPhoneNumberIsShownAsItCame() = runTest(io) {
        calls.add(Calls.OUTGOING_TYPE, number = "*98")
        calls.add(Calls.INCOMING_TYPE, number = "9075550142@example.com")
        assertEquals(
            setOf("*98", "9075550142@example.com"),
            read()?.map { it.latest.shown }?.toSet()
        )
    }

    @Test
    fun anInternetAddressFindsNobody() = runTest(io) {
        calls.add(Calls.INCOMING_TYPE, number = "9075550142@example.com")
        calls.add(Calls.INCOMING_TYPE)
        contacts.people["9075550142@example.com"] = Person("a", "Anna")
        assertEquals(listOf(null, null), read()?.map { it.person })
    }

    @Test
    fun anOpenListHearsEachChange() = runTest(io) {
        var shown: List<Entry>? = null
        backgroundScope.launch { history.entries.collect { shown = it } }
        calls.add(Calls.MISSED_TYPE)
        context.contentResolver.notifyChange(Calls.CONTENT_URI, null)
        assertNull(shown?.single()?.person)
        contacts.people["9075550142"] = Person("a", "Anna")
        context.contentResolver.notifyChange(ContactsContract.AUTHORITY_URI, null)
        assertEquals("Anna", shown?.single()?.person?.name)
    }

    @Test
    fun aNewCallAsksContactsOnlyAboutItsOwnNumber() = runTest(io) {
        calls.add(Calls.MISSED_TYPE, number = "9075550101")
        backgroundScope.launch { history.entries.collect {} }
        calls.add(Calls.MISSED_TYPE, number = "9075550102")
        context.contentResolver.notifyChange(Calls.CONTENT_URI, null)
        assertEquals(listOf("9075550101", "9075550102"), contacts.asked)
    }

    @Test
    fun callsThatMayNotBeReadAreNull() = runTest(io) {
        calls.refuses = true
        assertNull(read())
    }

    @Test
    fun withoutContactsTheNumbersStay() = runTest(io) {
        calls.add(Calls.INCOMING_TYPE)
        contacts.refuses = true
        assertEquals("9075550142", read()?.single()?.latest?.number)
        assertNull(read()?.single()?.person)
    }

    @Test
    fun theNoticeIsClearedOrTheRefusalIsTaken() {
        val telecom =
            Shadow.extract<NoticeTelecom>(context.getSystemService(TelecomManager::class.java))
        history.clearMissedNotice()
        assertEquals(1, telecom.asked)
        telecom.refuses = true
        history.clearMissedNotice()
        assertEquals(2, telecom.asked)
    }

    @Test
    fun sevenDigitsAreNotALongerNumber() {
        assertTrue(isSameNumber("+1 907 555 0142", "907-555-0142", "us"))
        assertFalse(isSameNumber("5550142", "9075550142", "us"))
        assertFalse(isSameNumber("9075550142", "9075550142@example.com", "us"))
    }
}

/** Counts each time it is asked to clear the notice. It refuses an app without the phone role. */
@Implements(TelecomManager::class)
class NoticeTelecom : ShadowTelecomManager() {
    var asked = 0
    var refuses = false

    @Implementation
    override fun cancelMissedCallsNotification() {
        asked++
        if (refuses) throw SecurityException()
    }
}

/** A provider that answers a question with rows, or refuses it. */
abstract class Rows : ContentProvider() {
    var refuses = false

    abstract fun rowsFor(uri: Uri): List<Map<String, Any?>>

    override fun onCreate() = true

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor {
        if (refuses) throw SecurityException()
        val columns = checkNotNull(projection)
        return MatrixCursor(columns).apply {
            for (row in rowsFor(uri)) addRow(columns.map(row::getValue))
        }
    }

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?) = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?
    ) = 0
}

class CallRows : Rows() {
    val rows = mutableListOf<Map<String, Any?>>()

    fun add(
        type: Int,
        number: String = "9075550142",
        presentation: Int = Calls.PRESENTATION_ALLOWED,
        at: Long = 0,
        seconds: Long = 0,
        new: Int = 1
    ) {
        rows += mapOf(
            Calls._ID to rows.size + 1,
            Calls.TYPE to type,
            Calls.NUMBER to number,
            Calls.NUMBER_PRESENTATION to presentation,
            Calls.DATE to at,
            Calls.DURATION to seconds,
            Calls.NEW to new
        )
    }

    override fun rowsFor(uri: Uri) = rows
}

class ContactRows : Rows() {
    internal val people = mutableMapOf<String, Person>()
    val asked = mutableListOf<String>()

    override fun rowsFor(uri: Uri): List<Map<String, Any?>> {
        val number = checkNotNull(uri.lastPathSegment)
        asked += number
        val person = people[number] ?: return emptyList()
        return listOf(
            mapOf(
                PhoneLookup.LOOKUP_KEY to person.lookupKey,
                PhoneLookup.DISPLAY_NAME to person.name
            )
        )
    }
}
