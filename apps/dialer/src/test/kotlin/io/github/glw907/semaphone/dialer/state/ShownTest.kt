package io.github.glw907.semaphone.dialer.state

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShownTest {
    private val anna = OneCall(1, "Anna Beck", Stage.LIVE)
    private val ben = OneCall(2, "Ben Holt", Stage.HELD)
    private val cora = OneCall(3, "Cora Lind", Stage.RINGING)
    private val failed = OneCall(4, "Dan Moe", Stage.ENDED, failure = NO_REASON)
    private val unknown = OneCall(5, "Hidden number", Stage.HELD, known = false)

    @Test
    fun noCallShowsNothing() {
        assertEquals(Shown.Nothing, shown(emptyList()))
        assertEquals(Shown.Nothing, shown(listOf(anna.copy(stage = Stage.ENDED))))
    }

    @Test
    fun aRingingCallGoesBeforeAllElse() {
        assertEquals(cora, (shown(listOf(anna, cora, failed)) as Shown.Ringing).call)
    }

    @Test
    fun theFirstOfTwoCallersKeepsThePage() {
        val second = cora.copy(id = 9, who = "Eve Dahl")
        assertEquals(Shown.Ringing(cora, null), shown(listOf(cora, second)))
    }

    @Test
    fun oneLiveCallCostsNothingToAnswerOver() {
        assertEquals(Shown.Ringing(cora, null), shown(listOf(anna, cora)))
    }

    @Test
    fun withOneLiveAndOneHeldAnsweringEndsTheHeldOne() {
        assertEquals(Shown.Ringing(cora, ben), shown(listOf(anna, ben, cora)))
    }

    @Test
    fun aLiveCallThatCanStillBeHeldCostsNobodyTheirs() {
        assertEquals(Shown.Ringing(cora, null), shown(listOf(anna.copy(canHold = true), ben, cora)))
    }

    @Test
    fun theMarkOfTelecomsMeansTheLiveCall() {
        val marked = cora.copy(endsLive = true)
        assertEquals(Shown.Ringing(marked, anna), shown(listOf(anna, ben, marked)))
        assertEquals(Shown.Ringing(marked, ben), shown(listOf(ben, marked)))
        assertEquals(Shown.Ringing(marked, null), shown(listOf(marked)))
    }

    @Test
    fun endIsForTheCallYoureOn() {
        val page = shown(listOf(ben, anna)) as Shown.During
        assertEquals(anna, page.call)
        assertEquals(ben, page.held)
        assertEquals("Switch to Ben Holt", switchTo(ben))
    }

    @Test
    fun aNumberBeingDialedGoesBeforeTheCallItLeaves() {
        val dialing = OneCall(6, "Eve Dahl", Stage.CALLING)
        assertEquals(dialing, (shown(listOf(anna, dialing)) as Shown.During).call)
        val ending = shown(listOf(dialing.copy(stage = Stage.ENDING), anna)) as Shown.During
        assertEquals(anna, ending.call)
    }

    @Test
    fun aCallThatFailedWaitsForTheCallYoureOn() {
        assertEquals(Shown.During(anna, emptyList()), shown(listOf(anna, failed)))
        assertEquals(Shown.Failed(failed), shown(listOf(ben, failed)))
    }

    @Test
    fun theLastOfTwoFailuresIsTheOneToRead() {
        val later = failed.copy(id = 8)
        assertEquals(Shown.Failed(later), shown(listOf(failed, later)))
    }

    @Test
    fun aPersonLeftOnHoldHasThePage() {
        assertEquals(Shown.During(ben, emptyList()), shown(listOf(ben)))
        assertEquals("On hold", duringLine(ben, 0))
        assertEquals("Turn this off to talk to Ben Holt.", holdNote(ben))
    }

    @Test
    fun aCallerWithoutANameFitsEverySentence() {
        assertEquals("Switch calls", switchTo(unknown))
        assertEquals("Turn this off to talk again.", holdNote(unknown))
        assertEquals("Answering ends your other call.", endsNote(unknown))
        assertNull(endsNote(null))
    }

    @Test
    fun theLineCountsFromWhenTheyWereConnected() {
        val call = anna.copy(kind = "Mobile", since = 1_000)
        assertEquals("Mobile, 0:00", duringLine(call, 1_000))
        assertEquals("Mobile, 4:12", duringLine(call, 253_999))
        assertEquals("Mobile, 1:00:05", duringLine(call, 3_606_000))
        assertEquals("0:09", duringLine(call.copy(kind = null), 10_000))
    }

    @Test
    fun aClockThatWasSetBackNeverCountsBelowZero() {
        assertEquals("0:00", duringLine(anna.copy(since = 90_000), 1_000))
        assertEquals("0:00", duringLine(anna, 90_000))
    }

    @Test
    fun theLineNamesEachStage() {
        val dialed = anna.copy(stage = Stage.CALLING, kind = "Mobile")
        assertEquals("Calling, Mobile", duringLine(dialed, 0))
        assertEquals("Calling", duringLine(anna.copy(stage = Stage.CALLING), 0))
        assertEquals("Ending the call", duringLine(anna.copy(stage = Stage.ENDING), 0))
        assertEquals("Calling you", duringLine(cora, 0))
        assertEquals(NO_REASON, duringLine(failed, 0))
        assertEquals("Call ended", duringLine(anna.copy(stage = Stage.ENDED), 0))
    }
}
