package io.github.glw907.semaphone.design

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Fades from one [word] to the next in place, where null is no word. The first is there from the
 * start. Two words of different lengths meet at [alignment].
 */
@Composable
fun FadingWord(
    word: String?,
    alignment: Alignment,
    modifier: Modifier = Modifier,
    content: @Composable (word: String) -> Unit
) {
    AnimatedContent(
        word,
        modifier,
        transitionSpec = {
            fadeIn(tween(Times.FADE)) togetherWith fadeOut(tween(Times.FADE)) using null
        },
        contentAlignment = alignment,
        label = "word"
    ) { shown ->
        if (shown != null) content(shown)
    }
}
