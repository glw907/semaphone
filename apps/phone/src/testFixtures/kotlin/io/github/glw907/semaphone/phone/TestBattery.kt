package io.github.glw907.semaphone.phone

import kotlinx.coroutines.flow.MutableStateFlow

/** A [Battery] that a test sets. */
class TestBattery(charge: Charge?) : Battery {
    override val charge = MutableStateFlow(charge)
}
