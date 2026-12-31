package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.phone.Notice
import io.github.glw907.semaphone.phone.markedPackage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val CALLS = "org.example.phone"
private const val TEXTS = "org.example.texts"

/** Which notification sets which app's dot. */
class MissedDotTest {
    @Test
    fun aMissedCallMarksThePhoneApp() {
        // LineageOS's Phone app names only a channel, and others name only the category.
        assertEquals(CALLS, marked(CALLS, channel = "phone_missed_call"))
        assertEquals(CALLS, marked(CALLS, category = "missed_call"))
    }

    @Test
    fun aMissedCallThatAndroidReportsMarksThePhoneApp() =
        assertEquals(CALLS, marked("com.android.server.telecom", channel = "TelecomMissedCalls"))

    @Test
    fun aVoicemailMarksThePhoneApp() {
        assertEquals(CALLS, marked(CALLS, channel = "phone_voicemail_account_:1"))
        assertEquals(CALLS, marked("com.android.phone", channel = "voiceMail"))
        assertNull(marked("com.android.phone", channel = "sim"))
        assertNull(marked("org.example.chat", channel = "phone_voicemail"))
    }

    @Test
    fun aTextMarksTheTextApp() = assertEquals(TEXTS, marked(TEXTS, category = "msg"))

    @Test
    fun otherNotificationsFromTheSameAppsMarkNothing() {
        assertNull(marked(CALLS, category = "call"))
        assertNull(marked(CALLS, category = "msg"))
        assertNull(marked(TEXTS, category = "err"))
        assertNull(marked(TEXTS))
        assertNull(marked("com.android.server.telecom", channel = "TelecomIncomingCalls"))
    }

    @Test
    fun anotherAppsMessageOrMissedCallMarksNothing() {
        assertNull(marked("org.example.chat", category = "msg"))
        assertNull(marked("org.example.chat", category = "missed_call"))
        assertNull(marked("org.example.chat", channel = "phone_missed_call"))
    }

    @Test
    fun aPhoneWithNoAppForCallsOrTextsMarksNothing() {
        val notice = Notice("com.android.server.telecom", "TelecomMissedCalls", category = null)

        assertNull(markedPackage(notice, callApp = { null }, textApp = { null }))
    }

    @Test
    fun anOrdinaryNotificationAsksAndroidNothing() {
        val notice = Notice(CALLS, channel = "downloads", category = "progress")
        val asks = { error("asked which app it is") }

        assertNull(markedPackage(notice, callApp = asks, textApp = asks))
    }

    private fun marked(from: String, channel: String? = null, category: String? = null) =
        markedPackage(Notice(from, channel, category), { CALLS }, { TEXTS })
}
