package io.github.glw907.semaphone.dialer

import android.content.Intent
import android.os.Binder
import android.os.IBinder
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class GuardedStartTest {
    private val binder = Binder()
    private val told = mutableListOf<String?>()

    private fun start(
        lastStartHung: () -> Boolean = { false },
        watch: () -> Unit = {},
        bind: () -> IBinder = { binder },
        handOver: (Throwable) -> Unit = { told += it.message }
    ) = CallStart(lastStartHung, watch, bind, handOver).run()

    @Test
    fun aGoodStartGivesItsBinder() {
        assertSame(binder, start())
        assertTrue(told.isEmpty())
    }

    @Test
    fun whicheverPartThrowsTheKeeperIsToldAndTheAnswerIsNull() {
        assertNull(start(lastStartHung = { error("mark") }))
        assertNull(start(watch = { error("watch") }))
        assertNull(start(bind = { error("bind") }))
        assertEquals(listOf<String?>("mark", "watch", "bind"), told)
    }

    @Test
    fun aClassThatWillNotLoadCountsToo() {
        assertNull(start(bind = { throw NoClassDefFoundError("gone") }))
        assertEquals(listOf<String?>("gone"), told)
    }

    @Test
    fun aStartThatHungLastTimeIsNotTriedAgain() {
        var bound = false
        val answer = start(
            lastStartHung = { true },
            bind = {
                bound = true
                binder
            }
        )
        assertNull(answer)
        assertEquals(1, told.size)
        assertEquals(false, bound)
    }

    @Test
    fun theAnswerIsNullEvenWhenTheKeeperCannotBeTold() {
        assertNull(start(bind = { error("bind") }, handOver = { error("keeper") }))
    }

    private val telecom = Intent("android.telecom.InCallService")
    private val app = RuntimeEnvironment.getApplication()

    /** How often the keeper was told to ask at once. */
    private fun startsGivenAway() = generateSequence { shadowOf(app).nextStartedService }
        .count { it.action == PageKeeper.START_FAILED }

    @Test
    fun theServiceAnswersWithABinder() {
        val service = Robolectric.setupService(CallService::class.java)

        assertNotNull(service.onBind(telecom))
        assertEquals(0, startsGivenAway())
        service.onUnbind(telecom)
    }

    @Test
    fun theServiceGivesAFailedStartAway() {
        val service = Robolectric.setupService(BrokenCallService::class.java)

        assertNull(service.onBind(telecom))
        assertEquals(1, startsGivenAway())
        service.onUnbind(telecom)
    }

    @Test
    fun theServiceGivesItsCallAwayOnceAfterAStartThatHung() {
        HungStart(File(app.noBackupFilesDir, "hung-start"), System::currentTimeMillis).remember()
        val service = Robolectric.setupService(CallService::class.java)

        assertNull(service.onBind(telecom))
        assertEquals(1, startsGivenAway())
        service.onUnbind(telecom)

        val next = Robolectric.setupService(CallService::class.java)
        assertNotNull(next.onBind(telecom))
        next.onUnbind(telecom)
    }

    @Test
    fun nothingOfOursRunsBeforeTheServiceInItsProcess() {
        val manifest = mergedManifest()
        val application = manifest.named("application").single()

        // With no name it is LineageOS's own class, which does nothing.
        assertEquals("", application["name"])
        assertEquals("", application["process"])
        for (provider in manifest.named("provider")) {
            assertEquals(provider["name"], "", provider["process"])
            assertTrue(provider["name"], provider["multiprocess"] != "true")
        }
    }
}

internal class BrokenCallService : CallService() {
    override fun connect(intent: Intent): IBinder = error("A start that fails")
}
