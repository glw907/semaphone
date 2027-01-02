package io.github.glw907.semaphone.dialer

import io.github.glw907.semaphone.dialer.state.Calls
import io.github.glw907.semaphone.dialer.state.OneCall
import kotlinx.coroutines.flow.MutableStateFlow

/** Calls that only the test changes. */
internal class FakeCalls(vararg calls: OneCall) : Calls {
    override val all = MutableStateFlow(calls.asList())
    val answered = mutableListOf<Int>()
    val ended = mutableListOf<Int>()

    override fun answer(id: Int) {
        answered += id
    }

    override fun end(id: Int) {
        ended += id
    }
}
