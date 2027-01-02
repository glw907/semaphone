package io.github.glw907.semaphone.dialer.placing

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlacingTest {
    private val first = line(1)
    private val second = line(2)
    private val lines = FakeLines().apply { inPhone = listOf(first, second) }
    private val dialing = FakeDialing()
    private var chosen: Int? = null
    private val placing = Placing(lines, dialing) { chosen }

    private val number = "9075550142"

    @Test
    fun aNumberGoesOutOnTheChosenLine() {
        chosen = 2
        assertEquals(Placed.Calling, placing.callTyped("907-555-0142"))
        assertEquals(listOf(Asked.Call(number, second)), dialing.asked)
    }

    @Test
    fun aMissingLineFallsBackToTheFirst() {
        chosen = 2
        lines.inPhone = listOf(first)
        placing.callTyped(number)
        chosen = null
        lines.inPhone = listOf(second, first)
        placing.callNumber(number)
        val onFirst = Asked.Call(number, first)
        assertEquals(listOf(onFirst, onFirst), dialing.asked)
    }

    @Test
    fun aPhoneThatMayNotBeReadStillCalls() {
        lines.inPhone = emptyList()
        chosen = 1
        assertEquals(Placed.Calling, placing.callTyped(number))
        assertEquals(listOf(Asked.Call(number, null)), dialing.asked)
    }

    @Test
    fun anEmergencyNumberSkipsEveryCheck() {
        dialing.emergency = true
        chosen = 2
        for (signal in Signal.entries) {
            lines.signal = signal
            assertEquals(Placed.Calling, placing.callTyped("555"))
            assertEquals(Placed.Calling, placing.callNumber("555"))
        }
        assertEquals(List(6) { Asked.Call("555", null) }, dialing.asked)
        assertEquals(0, lines.signalReads)
    }

    @Test
    fun anEmergencyNumberIsCalledWithNoLineChosen() {
        dialing.emergency = true
        lines.inPhone = emptyList()
        assertEquals(Placed.Calling, placing.callTyped("555"))
        assertEquals(listOf(Asked.Call("555", null)), dialing.asked)
    }

    @Test
    fun anEmergencyNumberIsNeverReadAsACode() {
        dialing.emergency = true
        placing.callTyped("*#06#")
        placing.callNumber("*#06#")
        assertEquals(List(2) { Asked.Call("*#06#", null) }, dialing.asked)
    }

    @Test
    fun nothingStopsANumberThatTelephonyCannotSayIsAnEmergency() {
        dialing.emergency = null
        lines.signal = Signal.NONE
        placing.callTyped("555")
        placing.callNumber("555")
        assertEquals(List(2) { Asked.Call("555", null) }, dialing.asked)
    }

    @Test
    fun airplaneModeAndNoSignalStopACallWithASentence() {
        lines.signal = Signal.AIRPLANE_MODE
        assertEquals(NotPlaced.AIRPLANE_MODE, placing.callTyped(number))
        lines.signal = Signal.NONE
        assertEquals(NotPlaced.NO_SIGNAL, placing.callNumber(number))
        assertEquals(emptyList<Asked>(), dialing.asked)
    }

    @Test
    fun eachKeypadCodeGoesWhereItSays() {
        chosen = 2
        for (code in listOf("**04*0000*5555*5555#", "**05*55555555*5555*5555#")) {
            assertEquals(Placed.CodeRan, placing.callTyped(code))
        }
        assertEquals(Placed.CodeRan, placing.callTyped("*#*#555#*#*"))
        assertEquals(Placed.CodeRan, placing.callTyped("*#07#"))
        assertEquals(
            listOf(
                Asked.SimPin("**04*0000*5555*5555#", second),
                Asked.SimPin("**05*55555555*5555*5555#", second),
                Asked.Secret("555"),
                Asked.Regulatory
            ),
            dialing.asked
        )
    }

    @Test
    fun theIdentifierCodeDoesNothing() {
        assertEquals(Placed.NothingToDo, placing.callTyped("*#06#"))
        assertEquals(emptyList<Asked>(), dialing.asked)
    }

    @Test
    fun aCodeRunsWithNoSignal() {
        lines.signal = Signal.NONE
        assertEquals(Placed.CodeRan, placing.callTyped("**04*0000*5555*5555#"))
    }

    @Test
    fun carrierAndShortCodesArePlacedLikeNumbers() {
        val codes = listOf("*100#", "**21*9075550142#", "#31#9075550142", "555")
        codes.forEach { assertEquals(Placed.Calling, placing.callTyped(it)) }
        assertEquals(codes.map { Asked.Call(it, first) }, dialing.asked)
    }

    @Test
    fun aCodeThatLineageRefusesSaysSo() {
        dialing.works = false
        for (code in listOf("**04*0000*5555*5555#", "*#*#555#*#*", "*#07#")) {
            assertEquals(NotPlaced.CODE_FAILED, placing.callTyped(code))
        }
    }

    @Test
    fun aNumberNobodyTypedNeverRunsACode() {
        val codes = listOf("**21*9075550142#", "*729075550142", "100#", "*#07#", "+*100#")
        for (emergency in listOf(false, null)) {
            dialing.emergency = emergency
            codes.forEach { assertEquals(it, NotPlaced.SAVED_CODE, placing.callNumber(it)) }
        }
        assertEquals(emptyList<Asked>(), dialing.asked)
    }

    @Test
    fun aShortNumberNobodyTypedRunsNoCodeButMayBeAnEmergency() {
        val short = listOf("2", "55", "1,,5", "++2")
        short.forEach { assertEquals(it, NotPlaced.SAVED_CODE, placing.callNumber(it)) }
        assertEquals(emptyList<Asked>(), dialing.asked)
        for (emergency in listOf(true, null)) {
            dialing.emergency = emergency
            short.forEach { assertEquals(it, Placed.Calling, placing.callNumber(it)) }
        }
        assertEquals((short + short).map { Asked.Call(it, null) }, dialing.asked)
    }

    @Test
    fun aSimsPinIsNeverDialed() {
        dialing.emergency = null
        val code = "**04*0000*5555*5555#"
        assertEquals(Placed.CodeRan, placing.callTyped(code))
        assertEquals(listOf(Asked.SimPin(code, first)), dialing.asked)
    }

    @Test
    fun anExtensionKeepsItsPause() {
        placing.callNumber("907-555-0142,,12#")
        placing.callNumber("907-555-0142;12")
        assertEquals(
            listOf(Asked.Call("$number,,12#", first), Asked.Call("$number;12", first)),
            dialing.asked
        )
    }

    @Test
    fun textWithNoNumberIsNotCalled() {
        for (text in listOf("", " - ", ",12", ";12", "someone@example.com")) {
            assertEquals(text, NotPlaced.NOT_A_NUMBER, placing.callTyped(text))
            assertEquals(text, NotPlaced.NOT_A_NUMBER, placing.callNumber(text))
        }
        assertEquals(emptyList<Asked>(), dialing.asked)
    }

    @Test
    fun aCallThatLineageRefusesSaysSo() {
        dialing.works = false
        assertEquals(NotPlaced.NOT_ALLOWED, placing.callTyped(number))
    }

    @Test
    fun theMailboxIsCalledOnTheChosenLine() {
        chosen = 2
        lines.hasMailbox = true
        assertEquals(Placed.Calling, placing.callMailbox())
        assertEquals(listOf(Asked.Mailbox(second)), dialing.asked)
    }

    @Test
    fun anEmptyMailboxNumberGivesASentence() {
        assertFalse(placing.hasMailbox())
        val answer = placing.callMailbox() as NotPlaced
        assertEquals(NotPlaced.NO_MAILBOX, answer)
        assertTrue(answer.sentence.isNotEmpty())
        assertEquals(emptyList<Asked>(), dialing.asked)
    }

    @Test
    fun theMailboxWaitsForSignalToo() {
        lines.hasMailbox = true
        lines.signal = Signal.AIRPLANE_MODE
        assertEquals(NotPlaced.AIRPLANE_MODE, placing.callMailbox())
    }

    @Test
    fun voicemailIsHeardFromTheChosenLine() = runTest {
        lines.waiting.value = setOf(second)
        val waiting = placing.voicemailWaiting()
        assertFalse(waiting.first())
        chosen = 2
        assertTrue(waiting.first())
    }
}
