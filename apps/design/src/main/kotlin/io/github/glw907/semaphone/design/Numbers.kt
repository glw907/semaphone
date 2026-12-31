package io.github.glw907.semaphone.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** The space between the characters of the time, as a share of the text's size. */
private const val TIME_SPACING = -0.02f

/** How far the time's colon is raised, to sit level with the digits. */
private const val COLON_RISE = 0.125f

/**
 * The time in the largest type. The first digit's visible edge sits at the left of its place, and
 * the whole shrinks when it is wider than the room it has.
 */
@Composable
fun LargeTime(text: String, color: Color, modifier: Modifier = Modifier) {
    val size = with(LocalDensity.current) { TimeStyle.fontSize.toDp() }
    val first = text.take(1)
    val besideFirst = (widestDigit(TimeStyle) - textWidth(first, TimeStyle)) / 2
    EvenDigits(
        text,
        TimeStyle.copy(color = color),
        modifier
            .clearAndSetSemantics { contentDescription = text }
            .shrinkToWidth()
            .trimLine(size)
            .trimStart(besideFirst + spaceBefore(first, TimeStyle)),
        gap = size * TIME_SPACING,
        colonRise = size * COLON_RISE
    )
}

/**
 * A number that changes while it is on screen, such as a percentage.
 *
 * @param spoken what a screen reader says for it.
 */
@Composable
fun ChangingNumber(
    text: String,
    spoken: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    EvenDigits(
        text,
        style.copy(color = color),
        modifier.clearAndSetSemantics { contentDescription = spoken }
    )
}

/**
 * Gives each digit the width of the widest one, so that a new digit doesn't move the others.
 * Neither typeface has a set of digits of equal width.
 */
@Composable
private fun EvenDigits(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    gap: Dp = 0.dp,
    colonRise: Dp = 0.dp
) {
    val digitWidth = widestDigit(style)
    val centered = style.copy(textAlign = TextAlign.Center)
    Row(modifier, Arrangement.spacedBy(gap)) {
        for (character in text) {
            val place =
                when {
                    character.isDigit() -> Modifier.width(digitWidth)
                    character == ':' -> Modifier.offset(y = -colonRise)
                    else -> Modifier
                }
            BasicText(character.toString(), place, style = centered, softWrap = false)
        }
    }
}

@Composable
private fun widestDigit(style: TextStyle): Dp = ('0'..'9').maxOf { textWidth("$it", style) }

@Composable
private fun textWidth(text: String, style: TextStyle): Dp {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val width = remember(text, style, measurer) { measurer.measure(text, style).size.width }
    return with(LocalDensity.current) { width.toDp() }
}

/**
 * Makes a line of text [height] tall, with the text still at its middle. A line height does this
 * only for a line taller than the typeface's natural one. Below that, Compose adds the space back.
 */
private fun Modifier.trimLine(height: Dp) = layout { measurable, constraints ->
    val content = measurable.measure(constraints)
    val trimmed = height.roundToPx()
    layout(content.width, trimmed) { content.place(0, (trimmed - content.height) / 2) }
}

/** Draws the content smaller, from its top left corner, when it is wider than the room it has. */
private fun Modifier.shrinkToWidth() = layout { measurable, constraints ->
    val content = measurable.measure(Constraints())
    val scale = (constraints.maxWidth.toFloat() / content.width).coerceAtMost(1f)
    layout((content.width * scale).roundToInt(), (content.height * scale).roundToInt()) {
        content.placeWithLayer(0, 0) {
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(0f, 0f)
        }
    }
}
