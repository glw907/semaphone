package io.github.glw907.semaphone.dialer.recents

import androidx.compose.runtime.Composable
import io.github.glw907.semaphone.dialer.Stub
import io.github.glw907.semaphone.dialer.ToDial

/** A stub. [toDial] fills it, and only a tap on Call places the call, which closes it. */
@Composable
internal fun KeypadScreen(toDial: ToDial?, onClose: () -> Unit) = Stub("Keypad")
