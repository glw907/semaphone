package io.github.glw907.semaphone.phone

import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow

/** A [MorningStart] that keeps the chosen hour for as long as the test runs. */
class TestMorningStart : MorningStart {
    override val hour = MutableStateFlow(STARTING_MORNING)

    override fun choose(hour: LocalTime) {
        this.hour.value = hour
    }
}
