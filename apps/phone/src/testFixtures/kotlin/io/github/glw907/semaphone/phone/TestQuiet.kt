package io.github.glw907.semaphone.phone

import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow

/** A [Quiet] that keeps the rule and the alarm it was given. A test can lose the alarm. */
class TestQuiet(private val parts: QuietParts) : Quiet {
    override val state = MutableStateFlow<QuietState>(QuietState.Off)
    var rule: QuietRule? = null
        private set
    var alarm: Instant? = null

    /** The state is read back from the rule's address, as on a phone. */
    override fun turnOn(choice: QuietChoice, until: Instant) {
        val given = quietRule(choice, until, parts.page.name)
        rule = given
        state.value = checkNotNull(quietIn(given.address))
        alarm = until
    }

    override fun turnOff() {
        state.value = QuietState.Off
        alarm = null
    }
}
