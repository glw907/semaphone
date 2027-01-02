package io.github.glw907.semaphone.design.frames

import androidx.compose.ui.Modifier

/** The guard of a page that opens by itself, which only parts of `design` can put on a page. */
fun Modifier.guarded() = tapGuard()
