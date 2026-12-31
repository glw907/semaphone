package io.github.glw907.semaphone.phone

import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow

/** A [Clock] that a test sets. */
class TestClock(time: LocalDateTime) : Clock {
    override val now = MutableStateFlow(time)
}
