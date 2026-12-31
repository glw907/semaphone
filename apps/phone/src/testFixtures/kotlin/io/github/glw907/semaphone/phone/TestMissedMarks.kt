package io.github.glw907.semaphone.phone

import kotlinx.coroutines.flow.MutableStateFlow

/** A [MissedMarks] that a test sets. */
class TestMissedMarks(vararg packages: String) : MissedMarks {
    override val packages = MutableStateFlow(packages.toSet())
}
