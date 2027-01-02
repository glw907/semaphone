package io.github.glw907.semaphone.dialer.person

import androidx.compose.runtime.Composable
import io.github.glw907.semaphone.dialer.Stub

/** A stub. Asks before it blocks, and closes on either answer. */
@Composable
internal fun BlockScreen(entry: String, onClose: () -> Unit) = Stub("Block")
