package io.github.glw907.semaphone.dialer.state

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.PhoneLookup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.shadows.ShadowContentResolver

@RunWith(RobolectricTestRunner::class)
class ContactKindsTest {
    private val kinds = ContactKinds(RuntimeEnvironment.getApplication())
    private val contacts = Robolectric.setupContentProvider(
        FakeContacts::class.java,
        ContactsContract.AUTHORITY
    )

    @Test
    fun itFindsTheWordOfASavedNumber() {
        contacts.answer = { saved(Phone.TYPE_MOBILE, null) }
        assertEquals("Mobile", kinds.kindOf("+19075550142"))
        assertEquals("+19075550142", contacts.asked?.lastPathSegment)

        contacts.answer = { saved(Phone.TYPE_CUSTOM, "Cabin") }
        assertEquals("Cabin", kinds.kindOf("+19075550142"))
    }

    @Test
    fun aNumberNobodySavedHasNoWord() {
        contacts.answer = { saved() }
        assertNull(kinds.kindOf("+19075550142"))
        contacts.answer = { saved(null, null) }
        assertNull(kinds.kindOf("+19075550142"))
        contacts.answer = { null }
        assertNull(kinds.kindOf("+19075550142"))
    }

    @Test
    fun aFaultInContactsCostsOnlyTheWord() {
        for (fault in listOf(SecurityException(), IllegalStateException())) {
            contacts.answer = { throw fault }
            assertNull(kinds.kindOf("+19075550142"))
        }
    }

    @Test
    fun noContactsAtAllIsNoFault() {
        ShadowContentResolver.reset()
        assertNull(kinds.kindOf("+19075550142"))
    }

    private fun saved(vararg row: Any?): Cursor =
        MatrixCursor(arrayOf(PhoneLookup.TYPE, PhoneLookup.LABEL)).apply {
            if (row.isNotEmpty()) addRow(row)
        }
}

/** The contacts of a phone, which answer every question with [answer]. */
class FakeContacts : ContentProvider() {
    var answer: () -> Cursor? = { null }
    var asked: Uri? = null

    override fun onCreate() = true

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? {
        asked = uri
        return answer()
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
