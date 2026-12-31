package io.github.glw907.semaphone.design

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** How many milliseconds a changed word takes. A page's own fade is in `res/anim`. */
private const val WORD_FADE = 150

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
            fadeIn(tween(WORD_FADE)) togetherWith fadeOut(tween(WORD_FADE)) using null
        },
        contentAlignment = alignment,
        label = "word"
    ) { shown ->
        if (shown != null) content(shown)
    }
}
