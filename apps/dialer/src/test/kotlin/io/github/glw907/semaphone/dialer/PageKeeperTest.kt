package io.github.glw907.semaphone.dialer

import android.os.Binder
import android.os.DeadObjectException
import android.os.IBinder
import io.github.glw907.semaphone.dialer.state.OneCall
import io.github.glw907.semaphone.dialer.state.Stage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PageKeeperTest {
    /** A token that dies when the test says so. */
    private class Token : Binder() {
        private val told = mutableSetOf<IBinder.DeathRecipient>()

        override fun linkToDeath(recipient: IBinder.DeathRecipient, flags: Int) {
            told += recipient
        }

        override fun unlinkToDeath(recipient: IBinder.DeathRecipient, flags: Int) =
            told.remove(recipient)

        fun die() = told.toList().forEach { it.binderDied() }
    }

    private var now = 0L
    private val waiting = mutableListOf<Pair<Long, () -> Unit>>()
    private val asked = mutableListOf<Long>()
    private var deaths = 0
    private val asking = PageAsking(
        later = { delay, then -> waiting += now + delay to then },
        ask = { asked += now },
        onDeath = { deaths++ }
    )

    private val token = Token()
    private val calls = CallSafety(
        Watchdog(askMain = {}, act = {}),
        hold = { asking.hold(token) },
        letGo = asking::letGo,
        openPage = {},
        inCall = { false }
    )

    private val ringing = OneCall(1, "Anna Beck", Stage.RINGING)
    private val fiveSeconds = (500L..5000L step 500L).toList()

    private fun pass(time: Long) {
        val end = now + time
        while (true) {
            val next = waiting.filter { it.first <= end }.minByOrNull { it.first } ?: break
            waiting -= next
            now = next.first
            next.second()
        }
        now = end
    }

    @Test
    fun itAsksEveryHalfSecondForFiveAfterADeathWithARingingCall() {
        calls.changed(listOf(ringing))
        token.die()
        pass(60_000)
        assertEquals(fiveSeconds, asked)
        assertEquals(1, deaths)
    }

    @Test
    fun itAsksAfterADeathWithAnAnsweredCall() {
        calls.changed(listOf(ringing))
        calls.changed(listOf(ringing.copy(stage = Stage.LIVE)))
        token.die()
        pass(60_000)
        assertEquals(fiveSeconds, asked)
    }

    @Test
    fun itAsksAfterADeathAsTheCallArrives() {
        calls.callComing()
        token.die()
        pass(60_000)
        assertEquals(fiveSeconds, asked)
    }

    @Test
    fun itAsksAfterAFailedStart() {
        asking.startFailed()
        pass(60_000)
        assertEquals(fiveSeconds, asked)
    }

    @Test
    fun aFailedStartWhileItAsksGivesFiveMoreSecondsAndNoSecondRound() {
        calls.changed(listOf(ringing))
        token.die()
        pass(1000)
        asking.startFailed()
        pass(60_000)
        assertEquals((500L..6000L step 500L).toList(), asked)
    }

    @Test
    fun itNeverAsksAfterTheLastCallEnded() {
        calls.callComing()
        calls.changed(listOf(ringing))
        calls.changed(listOf(ringing.copy(stage = Stage.ENDED)))
        calls.changed(emptyList())
        token.die()
        pass(60_000)
        assertTrue(asked.isEmpty())
    }

    @Test
    fun itNeverAsksWhenTheTokenIsTakenBackAsTheDeathArrives() {
        calls.changed(listOf(ringing))
        token.die()
        calls.changed(emptyList())
        pass(60_000)
        assertTrue(asked.isEmpty())
    }

    @Test
    fun itNeverAsksWhenQuietSilencedTheOnlyCall() {
        calls.callComing()
        calls.changed(listOf(ringing.copy(silenced = true)))
        token.die()
        pass(60_000)
        assertTrue(asked.isEmpty())
    }

    @Test
    fun itAsksWhenOneCallIsSilencedAndAnotherIsNot() {
        calls.changed(
            listOf(ringing.copy(stage = Stage.LIVE), ringing.copy(id = 2, silenced = true))
        )
        token.die()
        pass(60_000)
        assertEquals(fiveSeconds, asked)
    }

    @Test
    fun aTokenThatArrivesDeadCountsAsADeath() {
        asking.hold(
            object : Binder() {
                override fun linkToDeath(recipient: IBinder.DeathRecipient, flags: Int) =
                    throw DeadObjectException()
            }
        )
        pass(60_000)
        assertEquals(fiveSeconds, asked)
    }
}
