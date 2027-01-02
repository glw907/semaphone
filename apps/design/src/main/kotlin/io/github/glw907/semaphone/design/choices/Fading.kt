package io.github.glw907.semaphone.design.choices

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.glw907.semaphone.design.Times

/**
 * Fades from one [state] to the next in place. The first is there from the start. Two of different
 * sizes meet at [alignment], and the larger one's space is kept until the fade is over.
 */
@Composable
internal fun <T> Fading(
    state: T,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.TopStart,
    content: @Composable (state: T) -> Unit
) {
    AnimatedContent(
        state,
        modifier,
        transitionSpec = {
            fadeIn(tween(Times.FADE)) togetherWith fadeOut(tween(Times.FADE)) using null
        },
        contentAlignment = alignment,
        label = "line"
    ) { content(it) }
}
