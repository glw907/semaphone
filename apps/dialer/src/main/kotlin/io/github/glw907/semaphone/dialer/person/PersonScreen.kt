package io.github.glw907.semaphone.dialer.person

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.dialer.Stub

/** A stub. Everything about one person, number, or the hidden callers. */
@Composable
internal fun PersonScreen(entry: String, onOpen: (NavKey) -> Unit) = Stub("Person")
