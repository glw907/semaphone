package io.github.glw907.semaphone.dialer.state

import kotlinx.coroutines.flow.MutableStateFlow

/** Calls that only the test changes. */
internal class FakeCalls(vararg calls: OneCall) : Calls {
    override val all = MutableStateFlow(calls.asList())
    override val sound = FakeSound()
    val answered = mutableListOf<Int>()
    val ended = mutableListOf<Int>()

    /** Every other request, in order, such as "hold 1". */
    val asked = mutableListOf<String>()

    override fun answer(id: Int) {
        answered += id
    }

    override fun end(id: Int) {
        ended += id
    }

    override fun declineWithText(id: Int, text: String) = note("text $id $text")

    override fun hold(id: Int) = note("hold $id")

    override fun unhold(id: Int) = note("unhold $id")

    override fun startTone(id: Int, key: Char) = note("tone $id $key")

    override fun stopTone(id: Int) = note("quiet $id")

    override fun uncovered(id: Int) = note("uncovered $id")

    private fun note(request: String) {
        asked += request
    }
}

/** A sound that only the test changes. */
internal class FakeSound(now: Sound = Sound()) : CallSound {
    override val now = MutableStateFlow(now)

    /** Every request, in order, such as "mute true". */
    val asked = mutableListOf<String>()

    override fun mute(on: Boolean) = note("mute $on")

    override fun speaker(on: Boolean) = note("speaker $on")

    override fun moveTo(place: Place) = note("move ${place.name}")

    private fun note(request: String) {
        asked += request
    }
}
