package io.github.glw907.semaphone.design.reading

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.ink.inkOf
import io.github.glw907.semaphone.design.ink.typefaceOf
import io.github.glw907.semaphone.design.sizes
import kotlin.math.roundToInt

/**
 * Words being typed, for a page or a field that is made of nothing else. The first letter's ink is
 * at the left of its place, as near as a field can have it. When the words are longer than the
 * place, they scroll and stop on whole lines.
 *
 * ```
 * TypedWords(text, onType, PaddingValues(horizontal = PageMargin), Modifier.fillMaxSize())
 * ```
 *
 * @param space what is around the words and still takes a tap for them. The left has to hold the
 *   space that the typeface puts beside a letter.
 * @param ghost gray words that say what to type. They are gone at the first letter.
 */
@Composable
internal fun TypedWords(
    text: String,
    onType: (String) -> Unit,
    space: PaddingValues,
    modifier: Modifier = Modifier,
    lines: TextFieldLineLimits = TextFieldLineLimits.Default,
    ghost: String? = null,
    scroll: ScrollState = rememberScrollState()
) {
    val style = sizes.reading.copy(color = colors.mainText)
    val line = heightOfLine(style)
    val wisteria = colors.wisteria
    val faint = colors.faintText
    // A field can't place each line by its ink, so the space beside a usual letter comes off here.
    val typeface = typefaceOf(style)
    val share = remember(typeface) { inkOf(USUAL_LETTER, typeface).left }
    val beside = with(LocalDensity.current) { (style.fontSize * share).toDp() }
    val typed = rememberTextFieldState(text)
    KeepInStep(typed, text, onType)
    SettleWhenStopped(scroll) {
        val nearest = (scroll.value.toFloat() / line).roundToInt() * line
        nearest.coerceAtMost(scroll.maxValue) - scroll.value
    }
    CompositionLocalProvider(
        LocalTextSelectionColors provides
            TextSelectionColors(wisteria, wisteria.copy(alpha = 0.4f))
    ) {
        BasicTextField(
            typed,
            modifier,
            textStyle = style,
            keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences),
            lineLimits = lines,
            cursorBrush = SolidColor(wisteria),
            decorator = { words ->
                Box(
                    Modifier.padding(
                        start = space.calculateLeftPadding(LayoutDirection.Ltr) - beside,
                        top = space.calculateTopPadding(),
                        end = space.calculateRightPadding(LayoutDirection.Ltr),
                        bottom = space.calculateBottomPadding()
                    )
                ) {
                    if (ghost != null && typed.text.isEmpty()) {
                        BasicText(ghost, style = style.copy(color = faint), maxLines = 1)
                    }
                    words()
                }
            },
            scrollState = scroll
        )
    }
}

/** How many pixels a line of [style] takes once it is laid out, which rounds it up. */
@Composable
internal fun heightOfLine(style: TextStyle) = rememberTextMeasurer().measure("", style).size.height

/**
 * Tells the caller what is typed, and takes in a [text] that the caller changes itself. The field
 * can be some letters ahead of [text], so a [text] that only repeats what was typed is left.
 */
@Composable
private fun KeepInStep(typed: TextFieldState, text: String, onType: (String) -> Unit) {
    val currentOnType by rememberUpdatedState(onType)
    val told = remember { ToldWords(text) }
    LaunchedEffect(text) {
        if (told.isNew(text)) typed.setTextAndPlaceCursorAtEnd(text)
    }
    LaunchedEffect(typed) {
        snapshotFlow { typed.text.toString() }.collect { words ->
            if (told.tell(words)) currentOnType(words)
        }
    }
}

/**
 * The words that a caller has, then those it was told since and hasn't given back, oldest first. A
 * caller that saves the words first gives them back late, when more has been typed.
 */
internal class ToldWords(text: String) {
    private val told = mutableListOf(text)

    /** Takes in the words now in the field. True when the caller must be told of them. */
    fun tell(words: String): Boolean {
        if (words == told.last()) return false
        told += words
        return true
    }

    /** Takes in the caller's [text]. True when the field needs it, as the caller's change. */
    fun isNew(text: String): Boolean {
        val back = told.indexOf(text)
        if (back >= 0) {
            told.subList(0, back).clear()
            return false
        }
        told.clear()
        told += text
        return true
    }
}

private const val USUAL_LETTER = "e"

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TypedWordsPreview() = PreviewPage(dark = false) {
    TypedWords("The north rail first", onType = {}, space = PaddingValues(PageMargin))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TypedWordsNightPreview() = PreviewPage(dark = true, larger = true) {
    TypedWords("", onType = {}, space = PaddingValues(PageMargin), ghost = "Write")
}
