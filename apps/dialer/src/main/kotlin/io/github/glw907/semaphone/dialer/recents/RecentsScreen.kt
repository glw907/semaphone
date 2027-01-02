package io.github.glw907.semaphone.dialer.recents

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.dialer.Stub

/** A stub. The first page of Phone, with one entry for each person. */
@Composable
internal fun RecentsScreen(onOpen: (NavKey) -> Unit) = Stub("Phone")
