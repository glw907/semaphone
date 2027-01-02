package io.github.glw907.semaphone.dialer.state

import android.telecom.Call
import android.telecom.DisconnectCause
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SwitchboardTest {
    private val exchange = Exchange()
    private val board = exchange.board

    private val states = listOf(
        Call.STATE_NEW, Call.STATE_DIALING, Call.STATE_RINGING, Call.STATE_HOLDING,
        Call.STATE_ACTIVE, Call.STATE_SELECT_PHONE_ACCOUNT, Call.STATE_CONNECTING,
        Call.STATE_DISCONNECTING, Call.STATE_PULLING_CALL, Call.STATE_AUDIO_PROCESSING,
        Call.STATE_SIMULATED_RINGING, 99
    )
    private val refused = DisconnectCause(DisconnectCause.ERROR, null, "Call failed.", null)

    // Every call, in any state

    @Test
    fun everyStateOfACallHasAWayToEndIt() {
        for (state in states) {
            val call = exchange.add(dialed().copy(state = state))
            call.asked.clear()
            board.end(exchange.newest().id)

            val declines = state == Call.STATE_RINGING || state == Call.STATE_SIMULATED_RINGING
            val expected = if (declines) "decline" else "disconnect"
            assertEquals("state $state", listOf(expected), call.asked)
        }
    }

    @Test
    fun everyStateOfACallHasAPageThatCanEndIt() {
        for (state in states) {
            val alone = Exchange()
            alone.add(dialed().copy(state = state))

            val onPage = when (val page = alone.page()) {
                is Shown.Ringing -> page.call
                is Shown.During -> page.call
                is Shown.Failed, Shown.Nothing -> null
            }
            assertEquals("state $state", alone.newest(), onPage)
        }
    }

    @Test
    fun endingCanBeAskedAgain() {
        val call = exchange.add(dialed())
        board.end(exchange.newest().id)
        exchange.now(call, Call.STATE_DISCONNECTING)
        assertEquals(Stage.ENDING, exchange.newest().stage)

        board.end(exchange.newest().id)
        assertEquals(listOf("disconnect", "disconnect"), call.asked)
    }

    @Test
    fun eachCallHasItsOwnIdAndNoneIsZero() {
        exchange.add(incoming())
        exchange.add(incoming())
        val (first, second) = board.all.value.map(OneCall::id)
        assertNotEquals(first, second)
        assertNotEquals(0, first)
    }

    @Test
    fun aRequestForACallThatIsGoneDoesNothing() {
        val call = exchange.add(incoming())
        val id = exchange.newest().id
        exchange.ends(call, cause = null)

        board.answer(id)
        board.end(id)
        board.hold(id)
        board.uncovered(id)

        assertTrue(call.asked.isEmpty())
        assertTrue(board.all.value.isEmpty())
    }

    @Test
    fun aReportOfACallNobodyAddedChangesNothing() {
        board.changed(FakePhoneCall(incoming()))
        board.remove(FakePhoneCall(incoming()))
        assertTrue(exchange.told.isEmpty())
    }

    // What Telecom refuses

    @Test
    fun aRefusedRequestLeavesThePageAsTelecomReportsIt() {
        val live = exchange.add(incoming().copy(state = Call.STATE_ACTIVE, canHold = true))
        val held = exchange.add(incoming("Ben Holt").copy(state = Call.STATE_HOLDING))
        val ringing = exchange.add(incoming("Cora Lind").copy(canText = true))
        val before = board.all.value
        val told = exchange.told.size
        val (liveId, heldId, ringingId) = before.map(OneCall::id)

        board.hold(liveId)
        board.end(liveId)
        board.startTone(liveId, '5')
        board.stopTone(liveId)
        board.unhold(heldId)
        board.answer(ringingId)
        board.declineWithText(ringingId, "Can't talk now.")
        board.end(ringingId)
        // Telecom reports them again, as they were.
        board.changed(live)
        board.changed(held)
        board.changed(ringing)

        assertEquals(before, board.all.value)
        assertEquals(told, exchange.told.size)
        assertEquals(listOf("hold", "disconnect", "tone 5", "no tone"), live.asked)
        assertEquals(listOf("unhold"), held.asked)
        assertEquals(listOf("answer", "decline: Can't talk now.", "decline"), ringing.asked)
    }

    // Two lines

    @Test
    fun withTwoLinesTheFirstIsChosenOnce() {
        val waiting = dialed().copy(state = Call.STATE_SELECT_PHONE_ACCOUNT)
        val call = exchange.add(waiting.copy(lines = listOf(line("one"), line("two"))))
        exchange.now(call, call.report.copy(who = "Anna B."))
        assertEquals(listOf("line one"), call.asked)
    }

    @Test
    fun theLineThatIsPickedIsChosen() {
        exchange.picks = 1
        val waiting = dialed().copy(state = Call.STATE_SELECT_PHONE_ACCOUNT)
        val call = exchange.add(waiting.copy(lines = listOf(line("one"), line("two"))))
        assertEquals(listOf("line two"), call.asked)
    }

    @Test
    fun linesThatComeLateAreStillChosen() {
        val call = exchange.add(dialed().copy(state = Call.STATE_CONNECTING))
        assertTrue(call.asked.isEmpty())
        exchange.now(
            call,
            call.report.copy(
                state = Call.STATE_SELECT_PHONE_ACCOUNT,
                lines = listOf(line("one"))
            )
        )
        assertEquals(listOf("line one"), call.asked)
    }

    @Test
    fun withNoLineTheCallEndsAndSaysSo() {
        val call = exchange.add(dialed().copy(state = Call.STATE_SELECT_PHONE_ACCOUNT))
        assertEquals(listOf("disconnect"), call.asked)

        exchange.ends(call, DisconnectCause(DisconnectCause.CANCELED))
        assertEquals(NO_REASON, exchange.newest().failure)
    }

    // Keypad tones

    @Test
    fun aToneRunsUntilItIsStopped() {
        val call = exchange.add(dialed().copy(state = Call.STATE_ACTIVE))
        val id = exchange.newest().id
        for (key in "0123456789*#") board.startTone(id, key)
        board.stopTone(id)
        assertEquals("0123456789*#".map { "tone $it" } + "no tone", call.asked)
    }

    @Test
    fun whatIsNoKeyMakesNoTone() {
        val call = exchange.add(dialed().copy(state = Call.STATE_ACTIVE))
        for (key in "+A;, ") board.startTone(exchange.newest().id, key)
        assertTrue(call.asked.isEmpty())
    }

    // Dialed pauses

    @Test
    fun aDialedPauseAlwaysGoesOn() {
        val call = exchange.add(dialed().copy(state = Call.STATE_ACTIVE))
        board.waitsToDial(call)
        board.waitsToDial(call)
        assertEquals(listOf("send the rest", "send the rest"), call.asked)
        assertEquals(Shown.During(exchange.newest(), emptyList()), exchange.page())
    }

    @Test
    fun aPauseGoesOnEvenWhenTheCallIsNotTheOneOnThePage() {
        val waiting = exchange.add(dialed().copy(state = Call.STATE_HOLDING))
        exchange.add(incoming())
        board.waitsToDial(waiting)
        assertEquals(listOf("send the rest"), waiting.asked)
    }

    // Why a call failed

    @Test
    fun aFailedCallKeepsItsPageAfterTelecomForgetsIt() {
        val call = exchange.add(dialed())
        exchange.ends(call, refused)

        val failed = exchange.newest()
        assertEquals("Call failed.", failed.failure)
        assertEquals("+19075550142", failed.number)
        assertEquals(Shown.Failed(failed), exchange.page())
        assertFalse(failed.needsPage)

        board.end(failed.id)
        assertEquals(Shown.Nothing, exchange.page())
    }

    @Test
    fun callingAFailedNumberAgainStillDialsItsExtension() {
        exchange.kinds["+19075550142"] = "Work"
        val call = exchange.add(dialed().copy(number = "+19075550142;42"))
        // Telephony keeps the extension to itself once it has placed the call.
        exchange.now(call, call.report.copy(number = "+19075550142"))
        exchange.ends(call, refused)
        assertEquals("+19075550142;42", exchange.newest().number)
        assertEquals("Work", exchange.newest().kind)
    }

    @Test
    fun aFailedCallCanBeLetGoOfBeforeTelecomForgetsIt() {
        val call = exchange.add(dialed())
        exchange.now(call, call.report.copy(state = Call.STATE_DISCONNECTED, cause = refused))
        assertEquals(Shown.Failed(exchange.newest()), exchange.page())

        board.end(exchange.newest().id)
        assertEquals(Shown.Nothing, exchange.page())
        board.remove(call)
        assertTrue(board.all.value.isEmpty())
    }

    @Test
    fun aDialedCallThatVanishesWithoutACauseSaysThatItFailed() {
        exchange.ends(exchange.add(dialed()), cause = null)
        assertEquals(NO_REASON, exchange.newest().failure)
    }

    @Test
    fun aCallThatWeEndedLeavesNothing() {
        val call = exchange.add(dialed())
        board.end(exchange.newest().id)
        exchange.ends(call, refused)
        assertTrue(board.all.value.isEmpty())
    }

    @Test
    fun aCallThatCouldNotBeEndedStillSaysWhenItIsCutOff() {
        val call = exchange.add(dialed())
        exchange.now(call, Call.STATE_ACTIVE)
        board.end(exchange.newest().id)
        exchange.now(call, Call.STATE_DISCONNECTING)
        exchange.now(call, Call.STATE_ACTIVE)
        exchange.ends(call, refused)
        assertEquals("The call was cut off.", exchange.newest().failure)
    }

    @Test
    fun aCallerWhoGaveUpLeavesNothing() {
        exchange.ends(exchange.add(incoming()), DisconnectCause(DisconnectCause.MISSED))
        assertTrue(board.all.value.isEmpty())
    }

    @Test
    fun someoneWhoHangsUpLeavesNothing() {
        val call = exchange.add(dialed())
        exchange.now(call, Call.STATE_ACTIVE)
        exchange.ends(call, DisconnectCause(DisconnectCause.REMOTE))
        assertTrue(board.all.value.isEmpty())
    }

    @Test
    fun aCallThatDropsSaysSo() {
        val call = exchange.add(dialed())
        exchange.now(call, Call.STATE_ACTIVE)
        exchange.ends(call, refused)
        assertEquals("The call was cut off.", exchange.newest().failure)
    }

    @Test
    fun callingAgainLetsGoOfTheCallThatFailed() {
        exchange.ends(exchange.add(dialed()), refused)
        exchange.add(dialed("Ben Holt"))
        assertEquals(listOf("Ben Holt"), board.all.value.map(OneCall::who))
    }

    @Test
    fun aCallFromSomeoneElseGoesOverTheOneThatFailed() {
        exchange.ends(exchange.add(dialed()), refused)
        val failed = exchange.newest()

        val caller = exchange.add(incoming("Ben Holt"))
        assertEquals(Shown.Ringing(exchange.newest(), null), exchange.page())
        // They give up, and the reason is still there to read.
        exchange.ends(caller, DisconnectCause(DisconnectCause.MISSED))
        assertEquals(Shown.Failed(failed), exchange.page())
    }

    @Test
    fun theReasonOutlivesTheServiceAndNothingElseDoes() {
        exchange.ends(exchange.add(dialed()), refused)
        exchange.add(incoming("Ben Holt"))
        val failed = board.all.value.first()
        val told = exchange.told.size

        board.release()

        assertEquals(listOf(failed), board.all.value)
        board.end(failed.id)
        assertTrue(board.all.value.isEmpty())
        assertEquals("the service is gone", told, exchange.told.size)
    }

    @Test
    fun aCallThatFailsAsTheServiceGoesKeepsItsReason() {
        val call = exchange.add(dialed())
        exchange.now(call, call.report.copy(state = Call.STATE_DISCONNECTED, cause = refused))
        board.release()
        assertEquals("Call failed.", exchange.newest().failure)
    }

    // A hidden number

    @Test
    fun aHiddenCallerHasNoNumberToCallBack() {
        exchange.kinds["+19075550142"] = "Mobile"
        exchange.add(Report(Call.STATE_RINGING, "Hidden number", known = false, hidden = true))
        assertTrue(exchange.newest().hidden)
        assertNull(exchange.newest().number)
        assertNull(exchange.newest().kind)
        assertEquals("Calling you", callingLine(exchange.newest()))
    }

    // The saved number's word

    @Test
    fun aSavedNumberSaysWhichItIs() {
        exchange.kinds["+19075550142"] = "Mobile"
        exchange.add(incoming().copy(number = "+19075550142"))
        assertEquals("Calling from Mobile", callingLine(exchange.newest()))
    }

    @Test
    fun theWordOfAnOldNumberIsNotShownForTheNewOne() {
        val answers = mutableListOf<(String) -> Unit>()
        val board = Switchboard(
            FakeSound(),
            { Arrival(screenOff = false, lockShown = false) },
            { _, found -> answers += found },
            { null },
            {}
        )
        val call = FakePhoneCall(incoming().copy(number = "+19075550142"))
        board.add(call)
        call.report = call.report.copy(number = "+19075550177")
        board.changed(call)

        answers[0]("Work")
        assertNull(board.all.value.single().kind)
        answers[1]("Home")
        assertEquals("Home", board.all.value.single().kind)
        board.remove(call)
        answers[1]("Mobile")
        assertTrue(board.all.value.isEmpty())
    }

    // A second call

    @Test
    fun aSecondCallTakesThePageAndAnsweringSaysWhatItCosts() {
        exchange.add(incoming().copy(state = Call.STATE_ACTIVE))
        val second = exchange.add(incoming("Ben Holt").copy(endsLive = true))
        val (live, ringing) = board.all.value

        assertEquals(Shown.Ringing(ringing, ends = live), exchange.page())
        assertEquals("Answering ends your call with Anna Beck.", endsNote(live))

        board.answer(ringing.id)
        assertEquals(listOf("answer"), second.asked)
    }

    @Test
    fun switchingOnlyAsksForTheOneOnHold() {
        val live = exchange.add(incoming().copy(state = Call.STATE_ACTIVE, canHold = true))
        val held = exchange.add(incoming("Ben Holt").copy(state = Call.STATE_HOLDING))
        board.unhold(exchange.newest().id)
        // Telecom puts the live one on hold by itself.
        assertTrue(live.asked.isEmpty())
        assertEquals(listOf("unhold"), held.asked)
    }

    @Test
    fun whenTheOtherPersonHangsUpTheOneOnHoldStaysOnHold() {
        val live = exchange.add(incoming().copy(state = Call.STATE_ACTIVE))
        val held = exchange.add(incoming("Ben Holt").copy(state = Call.STATE_HOLDING))
        exchange.ends(live, DisconnectCause(DisconnectCause.REMOTE))

        assertEquals(Shown.During(exchange.newest(), emptyList()), exchange.page())
        assertEquals("On hold", duringLine(exchange.newest(), now = 0))
        assertTrue("nobody is reconnected by itself", held.asked.isEmpty())
    }

    // Typing

    @Test
    fun typingIsRefusedByTheNumberOfTheRequest() {
        val call = exchange.add(incoming().copy(state = Call.STATE_ACTIVE))
        board.wantsToType(call, 7)
        assertEquals(listOf("no typing 7"), call.asked)
    }

    // Declining with a text

    @Test
    fun aTextGoesOnlyToACallThatRingsAndAllowsIt() {
        val call = exchange.add(incoming())
        val id = exchange.newest().id
        board.declineWithText(id, "I'll call you back.")
        assertTrue(call.asked.isEmpty())
        assertFalse(exchange.newest().canText)

        exchange.now(call, call.report.copy(canText = true))
        board.declineWithText(id, "I'll call you back.")
        assertEquals(listOf("decline: I'll call you back."), call.asked)

        exchange.now(call, Call.STATE_ACTIVE)
        board.declineWithText(id, "I'll call you back.")
        assertEquals(1, call.asked.size)
    }

    // The lock and the pocket

    private fun ringOn(screenOff: Boolean, lockShown: Boolean): OneCall {
        exchange.arrival = Arrival(screenOff, lockShown)
        exchange.add(incoming())
        return exchange.newest()
    }

    @Test
    fun aPhoneInUseIsNeitherLockedNorBlack() {
        val call = ringOn(screenOff = false, lockShown = false)
        assertFalse(call.locked)
        assertFalse(call.mayBeBlack)
    }

    @Test
    fun aLitLockScreenIsLockedButNeverBlack() {
        val call = ringOn(screenOff = false, lockShown = true)
        assertTrue(call.locked)
        assertFalse(call.mayBeBlack)
    }

    @Test
    fun aDarkScreenIsLockedAndMayBeBlack() {
        val call = ringOn(screenOff = true, lockShown = false)
        assertTrue(call.locked)
        assertTrue(call.mayBeBlack)
    }

    @Test
    fun aCallStaysLockedUntilItEndsAndTheNextLooksAgain() {
        exchange.arrival = Arrival(screenOff = true, lockShown = true)
        val first = exchange.add(incoming())
        exchange.arrival = Arrival(screenOff = false, lockShown = false)
        exchange.now(first, Call.STATE_ACTIVE)
        assertTrue(exchange.newest().locked)

        exchange.add(incoming("Ben Holt"))
        assertEquals(listOf(true, false), board.all.value.map(OneCall::locked))
    }

    @Test
    fun theFirstUncoveredReadingEndsTheBlackForGood() {
        exchange.arrival = Arrival(screenOff = true, lockShown = true)
        val call = exchange.add(incoming())
        board.uncovered(exchange.newest().id)
        assertFalse(exchange.newest().mayBeBlack)
        assertTrue("it stays locked", exchange.newest().locked)

        exchange.now(call, call.report.copy(who = "Anna B."))
        assertFalse(exchange.newest().mayBeBlack)
    }

    @Test
    fun aWaitingCallIsNeverBlack() {
        exchange.arrival = Arrival(screenOff = true, lockShown = true)
        exchange.add(incoming().copy(state = Call.STATE_ACTIVE))
        exchange.add(incoming("Ben Holt"))
        assertFalse(exchange.newest().mayBeBlack)
    }

    @Test
    fun aCallThatFailedEarlierDoesNotLightAPocket() {
        exchange.ends(exchange.add(dialed()), refused)
        assertTrue(ringOn(screenOff = true, lockShown = true).mayBeBlack)
    }

    // Silencing by a key

    @Test
    fun aCallWhoseRingingWasStoppedKeepsItsPage() {
        // Telecom stops the sound by itself, and the call goes on ringing.
        val call = exchange.add(incoming())
        board.changed(call)
        assertEquals(Shown.Ringing(exchange.newest(), null), exchange.page())
    }
}
