package io.github.glw907.semaphone.phone

import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow

/** A [MorningStart] that a test sets, or that keeps the hour a page chose. */
class TestMorningStart(hour: LocalTime = STARTING_MORNING) : MorningStart {
    override val hour = MutableStateFlow(hour)

    override fun choose(hour: LocalTime) {
        this.hour.value = hour
    }
}
