package io.github.glw907.semaphone.dialer.state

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
