package io.github.glw907.semaphone.dialer.state

import android.os.Bundle
import android.telecom.Call
import io.github.glw907.semaphone.dialer.noticed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Telecom's mark on a call that Quiet silenced. Only a true one keeps the page away. */
@RunWith(RobolectricTestRunner::class)
class QuietMarkTest {
    private val quiet = Call.EXTRA_IS_SUPPRESSED_BY_DO_NOT_DISTURB
    private val exchange = Exchange()

    private fun extras(mark: String, value: Boolean) = Bundle().apply { putBoolean(mark, value) }

    private fun ring(extras: Bundle?) = exchange.add(
        incoming().copy(silenced = isSilenced(extras))
    )

    @Test
    fun aTrueMarkKeepsThePageAway() {
        ring(extras(quiet, true))

        assertTrue(exchange.newest().silenced)
        assertFalse(exchange.newest().needsPage)
        assertEquals(Shown.Nothing, exchange.page())
    }

    @Test
    fun aFalseMarkShowsThePage() {
        ring(extras(quiet, false))

        assertFalse(exchange.newest().silenced)
        assertEquals(Shown.Ringing(exchange.newest(), null), exchange.page())
    }

    @Test
    fun aMissingMarkShowsThePage() {
        ring(Bundle())
        assertEquals(Shown.Ringing(exchange.newest(), null), exchange.page())
    }

    @Test
    fun missingExtrasShowThePage() {
        ring(null)
        assertEquals(Shown.Ringing(exchange.newest(), null), exchange.page())
    }

    @Test
    fun aMarkThatIsNoYesOrNoShowsThePage() {
        ring(Bundle().apply { putString(quiet, "true") })
        assertEquals(Shown.Ringing(exchange.newest(), null), exchange.page())
    }

    @Test
    fun theMarkOfAnotherAppShowsThePage() {
        ring(extras(Call.EXTRA_SILENT_RINGING_REQUESTED, true))
        assertEquals(Shown.Ringing(exchange.newest(), null), exchange.page())
    }

    @Test
    fun aMarkThatChangesWhileItRingsChangesNothing() {
        val loud = ring(null)
        exchange.now(loud, loud.report.copy(silenced = true))
        assertTrue(exchange.newest().needsPage)

        val quiet = ring(extras(quiet, true))
        exchange.now(quiet, quiet.report.copy(silenced = false))
        assertFalse(exchange.newest().needsPage)
    }

    @Test
    fun aSilencedCallNeverTakesThePageOfTheCallYoureOn() {
        exchange.add(incoming("Ben Holt").copy(state = Call.STATE_ACTIVE))
        ring(extras(quiet, true))

        val live = exchange.board.all.value.first()
        assertEquals(Shown.During(live, emptyList()), exchange.page())
    }

    @Test
    fun aSilencedCallThatWasAnsweredGetsItsPage() {
        val call = ring(extras(quiet, true))
        exchange.now(call, Call.STATE_ACTIVE)
        assertEquals(Shown.During(exchange.newest(), emptyList()), exchange.page())
    }

    @Test
    fun aSilencedCallDeclinedElsewhereStaysDarkToItsEnd() {
        exchange.now(ring(extras(quiet, true)), Call.STATE_DISCONNECTING)

        assertFalse(exchange.newest().needsPage)
        assertEquals(Shown.Nothing, exchange.page())
        assertNull(noticed(exchange.board.all.value))
    }

    @Test
    fun aSilencedCallThatWasAnsweredKeepsItsPageToItsEnd() {
        val call = ring(extras(quiet, true))
        exchange.now(call, Call.STATE_ACTIVE)
        exchange.now(call, Call.STATE_DISCONNECTING)
        assertEquals(Shown.During(exchange.newest(), emptyList()), exchange.page())
    }

    @Test
    fun aSilencedCallDoesNotSayThatThePhoneIsInUse() {
        exchange.arrival = Arrival(screenOff = true, lockShown = true)
        ring(extras(quiet, true))
        ring(null)
        assertTrue(exchange.newest().mayBeBlack)
    }

    @Test
    fun aSilencedCallThatEndsLeavesNothing() {
        exchange.ends(ring(extras(quiet, true)), cause = null)
        assertTrue(exchange.board.all.value.isEmpty())
    }
}
