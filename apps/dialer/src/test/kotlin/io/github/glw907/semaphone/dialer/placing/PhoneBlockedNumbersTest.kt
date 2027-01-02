package io.github.glw907.semaphone.dialer.placing

import android.app.Application
import android.content.ContentProvider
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
    private val blocked = PhoneBlockedNumbers(context, UnconfinedTestDispatcher())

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
        assertEquals("+442079460018", withCountryCode("+44 20 7946 0018", listOf("us")))
    }

    @Test
    fun aShortCodeStaysAsItsDigits() {
        assertEquals("55555", withCountryCode("555-55", listOf("us")))
    }
}

/** LineageOS's store, as far as these tests need it. */
class FakeStore : ContentProvider() {
    val rows = mutableListOf<ContentValues>()
    var mainUser = true
    var refuses = false

    private fun check() {
        if (refuses) throw SecurityException("made up")
    }

    override fun onCreate() = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        val answer = Bundle()
        if (method == "can_current_user_block_numbers") {
            answer.putBoolean("can_block", mainUser)
        } else {
            check()
            val found = rows.filter { it.getAsString(Table.COLUMN_ORIGINAL_NUMBER) == arg }
            when (method) {
                "is_blocked" -> answer.putBoolean("blocked", found.isNotEmpty())
                "unblock" -> rows.removeAll(found)
                else -> error(method)
            }
        }
        return answer
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri {
        check()
        rows += checkNotNull(values)
        return uri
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
            rows.asReversed().forEach { addRow(arrayOf(it.getAsString(columns.single()))) }
        }
    }

    override fun getType(uri: Uri) = null

    override fun delete(uri: Uri, where: String?, arguments: Array<String>?) = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        where: String?,
        arguments: Array<String>?
    ) = 0
}
