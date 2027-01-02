package io.github.glw907.semaphone.dialer.during

import androidx.compose.runtime.Composable
import io.github.glw907.semaphone.dialer.state.Calls
import io.github.glw907.semaphone.dialer.state.OneCall

/**
 * A stub. Darkens the screen at an ear. It is there for as long as the page is, because a second
 * call can ring while the phone is at an ear.
 */
@Composable
internal fun EarSensor(now: List<OneCall>, calls: Calls) = Unit
