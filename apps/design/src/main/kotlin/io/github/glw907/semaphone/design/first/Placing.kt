package io.github.glw907.semaphone.design.first

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight

/**
 * Stands the words in this on a baseline this far from its top. Compose's `paddingFromBaseline`
 * moves words up when their line is too high for the place, and a line here can reach past it.
 */
internal fun Modifier.standingOn(baseline: Dp) = layout { measurable, limits ->
    val words =
        measurable.measure(limits.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val top = baseline.roundToPx() - words[FirstBaseline]
    layout(words.width, limits.constrainHeight(top + words.height)) { words.place(0, top) }
}

/** Takes this off the page while [isShown] is false, so that it can't be tapped or read out. */
internal fun Modifier.placedWhile(isShown: () -> Boolean) = layout { measurable, limits ->
    val content = measurable.measure(limits)
    layout(content.width, content.height) { if (isShown()) content.place(0, 0) }
}

/** Shows [part] of this, from 0 to 1. It is read as each frame is drawn. */
internal fun Modifier.fading(part: () -> Float) = graphicsLayer { alpha = part() }
