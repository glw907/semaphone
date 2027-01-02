package io.github.glw907.semaphone.dialer.placing

import android.app.Application
import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle
import android.provider.BlockedNumberContract
import android.provider.BlockedNumberContract.BlockedNumbers as Table
import android.telephony.TelephonyManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class PhoneBlockedNumbersTest {
    private val context: Application = RuntimeEnvironment.getApplication()
    private val store =
        Robolectric.setupContentProvider(FakeStore::class.java, BlockedNumberContract.AUTHORITY)
    private val io = UnconfinedTestDispatcher()
    private val blocked = PhoneBlockedNumbers(context, io)

    @Before
    fun putInASim() {
        shadowOf(context.getSystemService(TelephonyManager::class.java)).setSimCountryIso("us")
    }

    @Test
    fun aNumberIsBlockedWithItsCountryCode() = runTest {
        assertEquals(Blocking.DONE, blocked.block("(907) 555-0142"))
        val row = store.rows.single()
        assertEquals("+19075550142", row.getAsString(Table.COLUMN_ORIGINAL_NUMBER))
        assertEquals("+19075550142", row.getAsString(Table.COLUMN_E164_NUMBER))
    }

    @Test
    fun aBlockedNumberIsListedAndUnblocked() = runTest {
        blocked.block("907-555-0142")
        assertEquals(listOf("+19075550142"), blocked.all.first())
        assertEquals(Blocking.DONE, blocked.unblock("907-555-0142"))
        assertEquals(emptyList<String>(), blocked.all.first())
    }

    @Test
    fun aNumberIsBlockedHoweverItIsWritten() = runTest {
        assertEquals(false, blocked.isBlocked("907-555-0142").first())
        blocked.block("907-555-0142")
        for (text in listOf("907-555-0142", "(907) 555-0142", "+19075550142")) {
            assertEquals(text, true, blocked.isBlocked(text).first())
        }
        assertEquals(false, blocked.isBlocked("907-555-0143").first())
    }

    @Test
    fun anOpenPageHearsEachChange() = runTest(io) {
        val lists = mutableListOf<List<String>?>()
        val answers = mutableListOf<Boolean?>()
        backgroundScope.launch { blocked.all.toList(lists) }
        backgroundScope.launch { blocked.isBlocked("907-555-0142").toList(answers) }
        blocked.block("907-555-0142")
        blocked.unblock("907-555-0142")
        assertEquals(listOf(emptyList(), listOf("+19075550142"), emptyList<String>()), lists)
        assertEquals(listOf<Boolean?>(false, true, false), answers)
    }

    @Test
    fun unblockingLeavesEveryOtherNumber() = runTest {
        blocked.block("907-555-0142")
        blocked.block("907-555-0143")
        blocked.unblock("(907) 555-0142")
        assertEquals(listOf("+19075550143"), blocked.all.first())
    }

    @Test
    fun anEmptyNumberMatchesNoBlockedShortCode() = runTest {
        blocked.block("7726")
        assertEquals(false, blocked.isBlocked("").first())
        assertEquals(Blocking.DONE, blocked.unblock(""))
        assertEquals(listOf("7726"), blocked.all.first())
    }

    @Test
    fun lettersAreNeverTurnedIntoANumber() = runTest {
        blocked.block("7726")
        for (text in listOf("SPAM", "907-555-0142 x12")) {
            assertEquals(text, Blocking.NOT_A_NUMBER, blocked.block(text))
            blocked.unblock(text)
        }
        assertEquals(listOf("7726"), blocked.all.first())
    }

    @Test
    fun aRowThatWasNotWrittenIsTold() = runTest {
        store.full = true
        assertEquals(Blocking.NOT_ALLOWED, blocked.block("907-555-0142"))
    }

    @Test
    fun aRowThatLineageWroteAsTypedIsFound() = runTest {
        store.rows += ContentValues().apply { put(Table.COLUMN_ORIGINAL_NUMBER, "907-555-0142") }
        assertEquals(true, blocked.isBlocked("907-555-0142").first())
    }

    @Test
    fun aRowThatIsNoNumberCanStillBeUnblocked() = runTest {
        store.rows += ContentValues().apply { put(Table.COLUMN_ORIGINAL_NUMBER, "a@example.com") }
        assertEquals(Blocking.DONE, blocked.unblock("a@example.com"))
        assertEquals(emptyList<String>(), blocked.all.first())
    }

    @Test
    fun aHiddenNumberCannotBeBlocked() = runTest {
        assertEquals(Blocking.NOT_A_NUMBER, blocked.block(""))
        assertEquals(emptyList<ContentValues>(), store.rows)
    }

    @Test
    fun aSecondUserIsTold() = runTest {
        store.mainUser = false
        assertEquals(Blocking.NOT_MAIN_USER, blocked.block("907-555-0142"))
    }

    @Test
    fun aRefusalIsToldAndNeverThrown() = runTest {
        store.refuses = true
        assertEquals(Blocking.NOT_ALLOWED, blocked.block("907-555-0142"))
        assertEquals(Blocking.NOT_ALLOWED, blocked.unblock("907-555-0142"))
        assertEquals(null, blocked.all.first())
        assertEquals(null, blocked.isBlocked("907-555-0142").first())
    }

    @Test
    fun theSimsCountryComesBeforeTheNetworks() {
        assertEquals("+19075550142", withCountryCode("907 555 0142", listOf("us", "fr")))
        assertEquals("+19075550142", withCountryCode("907 555 0142", listOf("", "us", "FR")))
    }

    @Test
    fun anotherCountrysNumberKeepsItsCode() {
        assertEquals("+525555550142", withCountryCode("+52 55 5555 0142", listOf("us")))
    }

    @Test
    fun aShortCodeStaysAsItsDigits() {
        assertEquals("55555", withCountryCode("555-55", listOf("us")))
    }
}

/** LineageOS's store, as far as these tests need it. Like the real one, it tells each change. */
class FakeStore : ContentProvider() {
    val rows = mutableListOf<ContentValues>()
    var mainUser = true
    var refuses = false
    var full = false

    private fun check() {
        if (refuses) throw SecurityException("made up")
    }

    override fun onCreate() = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        check(method == "can_current_user_block_numbers") { method }
        return Bundle().apply { putBoolean("can_block", mainUser) }
    }

    /** The one question these tests ask: which rows hold one of the numbers, in either column. */
    private fun holding(where: String?, numbers: Array<String>?) = rows.filter { row ->
        where == null ||
            listOf(Table.COLUMN_ORIGINAL_NUMBER, Table.COLUMN_E164_NUMBER)
                .any { row.getAsString(it) in checkNotNull(numbers) }
    }

    private fun tell(uri: Uri) = checkNotNull(context).contentResolver.notifyChange(uri, null)

    override fun insert(uri: Uri, values: ContentValues?): Uri {
        check()
        if (full) return ContentUris.withAppendedId(uri, -1)
        rows += checkNotNull(values).apply {
            // LineageOS keeps an empty international form, never a null one.
            put(Table.COLUMN_E164_NUMBER, getAsString(Table.COLUMN_E164_NUMBER).orEmpty())
        }
        tell(uri)
        return ContentUris.withAppendedId(uri, rows.size.toLong())
    }

    override fun query(
        uri: Uri,
        columns: Array<String>?,
        where: String?,
        arguments: Array<String>?,
        order: String?
    ): Cursor {
        check()
        return MatrixCursor(checkNotNull(columns)).apply {
            holding(where, arguments).asReversed()
                .forEach { addRow(arrayOf(it.getAsString(columns.single()))) }
        }
    }

    override fun getType(uri: Uri) = null

    override fun delete(uri: Uri, where: String?, arguments: Array<String>?): Int {
        check()
        val found = holding(where, arguments)
        rows.removeAll(found)
        tell(uri)
        return found.size
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        where: String?,
        arguments: Array<String>?
    ) = 0
}
