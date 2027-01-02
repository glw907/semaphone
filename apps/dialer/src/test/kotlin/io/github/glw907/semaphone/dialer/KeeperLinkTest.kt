package io.github.glw907.semaphone.dialer

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Intent
import android.os.Binder
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Stage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
class KeeperLinkTest {
    private val app = RuntimeEnvironment.getApplication()
    private val name = ComponentName(app, PageKeeper::class.java)
    private val told = mutableListOf<Int>()
    private val keeper = Messenger(
        Handler(Looper.getMainLooper()) { message ->
            if (message.what == PageKeeper.HOLD) {
                assertNotNull(message.data.getBinder(PageKeeper.TOKEN))
            }
            told.add(message.what)
        }
    )
    private val link = KeeperLink(app)

    private fun bound() = shadowOf(app).boundServiceConnections

    private fun told(): List<Int> {
        ShadowLooper.idleMainLooper()
        return told
    }

    @Before
    fun theKeeperAnswers() =
        shadowOf(app).setComponentNameAndServiceForBindService(name, keeper.binder)

    @Test
    fun theKeeperGetsTheTokenOnceUntilItIsLetGo() {
        link.hold()
        link.hold()
        assertEquals(listOf(PageKeeper.HOLD), told())

        link.letGo()
        link.letGo()
        assertEquals(listOf(PageKeeper.HOLD, PageKeeper.LET_GO), told())
        assertTrue(bound().isEmpty())
    }

    @Test
    fun aKeeperThatComesBackGetsTheTokenAgain() {
        link.hold()
        bound().single().apply {
            onServiceDisconnected(name)
            onServiceConnected(name, keeper.binder)
        }
        assertEquals(listOf(PageKeeper.HOLD, PageKeeper.HOLD), told())
    }

    @Test
    fun aKeeperThatLineageOsGaveUpOnIsBoundAgain() {
        link.hold()
        val lost = bound().single()
        lost.onServiceDisconnected(name)
        lost.onBindingDied(name)

        assertTrue(bound().single() !== lost)
        assertEquals(listOf(PageKeeper.HOLD, PageKeeper.HOLD), told())
    }

    @Test
    fun aBindingThatDiesAfterItWasLetGoStaysGone() {
        link.hold()
        val lost = bound().single()
        link.letGo()
        lost.onBindingDied(name)
        assertTrue(bound().isEmpty())
    }

    /** Through the real keeper. The notice it takes back shows that it heard of the death. */
    @Test
    fun theKeeperHearsOfADeathFromTheTokenItWasSent() {
        val notices = app.getSystemService(NotificationManager::class.java)
        CallNotice(app).show(listOf(OneCall(1, "Anna Beck", Stage.RINGING)))
        assertEquals(1, notices.activeNotifications.size)
        val token = object : Binder() {
            @Volatile
            var heir: IBinder.DeathRecipient? = null

            override fun linkToDeath(recipient: IBinder.DeathRecipient, flags: Int) {
                heir = recipient
            }
        }
        val real = Robolectric.setupService(PageKeeper::class.java).onBind(Intent())

        Messenger(real).send(
            Message.obtain(null, PageKeeper.HOLD).apply {
                data = Bundle().apply { putBinder(PageKeeper.TOKEN, token) }
            }
        )
        waitUntil { token.heir != null }
        assertEquals(1, notices.activeNotifications.size)
        token.heir?.binderDied()
        waitUntil { notices.activeNotifications.isEmpty() }
    }

    /** The keeper works on a real thread of its own. */
    private fun waitUntil(holds: () -> Boolean) {
        val end = System.nanoTime() + 10_000_000_000
        while (!holds()) {
            assertTrue("Nothing came in 10 seconds", System.nanoTime() < end)
            Thread.sleep(10)
        }
    }
}
