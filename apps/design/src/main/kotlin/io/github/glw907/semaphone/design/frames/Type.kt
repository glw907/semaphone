package io.github.glw907.semaphone.design.frames

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import io.github.glw907.semaphone.design.TitleStyle
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText

/**
 * Words in the serif on lines of [line], which can be lower than the typeface is tall. Compose then
 * makes the first and last lines too tall, unless it trims them. On a higher line, trimming would
 * take away the space above and below.
 */
internal fun serif(size: TextUnit, line: TextUnit): TextStyle {
    val isLow = line.value < size.value * SERIF_HEIGHT
    return TitleStyle.copy(
        fontSize = size,
        lineHeight = line,
        lineHeightStyle =
            LineHeightStyle(
                LineHeightStyle.Alignment.Center,
                if (isLow) LineHeightStyle.Trim.Both else LineHeightStyle.Trim.None,
                LineHeightStyle.Mode.Tight
            )
    )
}

/** From the top of the serif's tallest letters to the foot of its lowest, as part of its size. */
private const val SERIF_HEIGHT = 1.448f

/**
 * These words with each "…" written as three dots. The serif draws its own "…" at the middle of the
 * line, as Japanese does.
 */
internal fun String.withLowDots() = replace("…", "...")

/** Has a screen reader say [words], whatever is drawn. */
internal fun Modifier.saidAs(words: String) = clearAndSetSemantics { text = AnnotatedString(words) }

/** How high a line of this style is. */
internal val TextStyle.lineDp: Dp
    @Composable @ReadOnlyComposable
    get() = with(LocalDensity.current) { lineHeight.toDp() }

/** Words in ochre, for a mistake or a loss. They are heavier, so that color isn't the only sign. */
@Composable
internal fun OchreText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    edge: InkEdge = InkEdge.Left
) {
    InkText(
        text,
        style.copy(fontWeight = FontWeight.Medium),
        modifier,
        colors.ochre,
        edge,
        maxLines = Int.MAX_VALUE
    )
}
