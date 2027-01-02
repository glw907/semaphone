package io.github.glw907.semaphone.dialer

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Person
import android.content.Intent
import io.github.glw907.semaphone.dialer.state.CurrentCalls
import io.github.glw907.semaphone.dialer.state.FakeCalls
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Stage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
class CallNoticeTest {
    private val app = RuntimeEnvironment.getApplication()
    private val notices = app.getSystemService(NotificationManager::class.java)
    private val notice = CallNotice(app)

    private val live = OneCall(1, "Anna Beck", Stage.LIVE)
    private val ringing = OneCall(2, "(907) 555-0142", Stage.RINGING)

    @After
    fun forget() {
        CurrentCalls.release()
    }

    private fun shown() = notices.activeNotifications.single().notification

    @Test
    fun itNamesTheCallerAndLeadsBackToThePage() {
        notice.show(listOf(live))

        assertEquals("Anna Beck", caller())
        assertEquals(
            CallActivity::class.java.name,
            shadowOf(shown().contentIntent).savedIntent.component?.className
        )
        assertTrue(shown().flags and Notification.FLAG_ONGOING_EVENT != 0)
    }

    private fun caller() = shown().extras
        .getParcelable(Notification.EXTRA_CALL_PERSON, Person::class.java)?.name

    @Test
    fun itNeverRingsOrDropsDown() {
        notice.show(listOf(live))

        assertEquals(
            NotificationManager.IMPORTANCE_LOW,
            notices.getNotificationChannel(shown().channelId).importance
        )
    }

    @Test
    fun hangingUpFromItEndsTheCallItShows() {
        val calls = FakeCalls(live, ringing)
        CurrentCalls.connect(calls) {}
        notice.show(calls.all.value)

        checkNotNull(
            shown().extras.getParcelable(
                Notification.EXTRA_HANG_UP_INTENT,
                PendingIntent::class.java
            )
        ).send()
        ShadowLooper.idleMainLooper()

        assertEquals(listOf(1), calls.ended)
    }

    @Test
    fun hangingUpAfterTheServiceIsGoneDoesNothing() {
        EndCallReceiver().onReceive(app, Intent())
    }

    @Test
    fun itIsPostedAgainOnlyForAnotherCallOrName() {
        notice.show(listOf(ringing))
        notices.cancelAll()

        notice.show(listOf(ringing.copy(stage = Stage.LIVE)))
        notice.show(listOf(ringing.copy(kind = "Mobile", since = 1, mayBeBlack = true)))
        assertEquals(0, notices.activeNotifications.size)

        notice.show(listOf(ringing.copy(who = "Anna Beck")))
        assertEquals("Anna Beck", caller())
    }

    @Test
    fun itTellsSlauncherOfAHiddenCaller() {
        notice.show(listOf(ringing.copy(hidden = true)))
        assertTrue(shown().extras.getBoolean(CallNotice.HIDDEN_CALLER))
    }

    @Test
    fun itGoesOnceTheCallsHaveEnded() {
        notice.show(listOf(live))
        notice.show(listOf(live.copy(stage = Stage.ENDED)))

        assertEquals(0, notices.activeNotifications.size)
    }

    @Test
    fun aCallPeopleTalkInComesBeforeOneThatRingsOrWaits() {
        val held = live.copy(stage = Stage.HELD)

        assertEquals(live, noticed(listOf(live, ringing)))
        assertEquals(ringing, noticed(listOf(held, ringing)))
        // The page shows the number being dialed, so "Hang up" has to end the same call.
        val dialing = ringing.copy(stage = Stage.CALLING)
        assertEquals(dialing, noticed(listOf(live, dialing)))
        assertEquals(held, noticed(listOf(held, ringing.copy(stage = Stage.ENDED))))
        assertNull(noticed(emptyList()))
    }

    @Test
    fun aCallThatQuietSilencedHasNoneUntilItIsAnswered() {
        val silenced = ringing.copy(silenced = true)

        notice.show(listOf(silenced))
        assertEquals(0, notices.activeNotifications.size)

        notice.show(listOf(silenced.copy(stage = Stage.LIVE)))
        assertEquals("(907) 555-0142", caller())
    }
}
