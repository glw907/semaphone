package io.github.glw907.semaphone.design

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** Shippori Mincho, for the time, app names, and page titles. */
private val Serif = FontFamily(Font(R.font.shippori_mincho))

/** Zen Kaku Gothic New, for everything else. */
private val Sans =
    FontFamily(Font(R.font.zen_kaku), Font(R.font.zen_kaku_medium, FontWeight.Medium))

/** Centers text in its line, first and last lines included, as the drawings do. */
private val Centered =
    LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

/** Words in the sans, on the typeface's natural line when the rules give no [line]. */
internal fun sans(
    size: TextUnit,
    line: TextUnit = TextUnit.Unspecified,
    weight: FontWeight? = null
) = TextStyle(
    fontFamily = Sans,
    fontSize = size,
    fontWeight = weight,
    lineHeight = line,
    lineHeightStyle = Centered
)

/**
 * Words in the serif on lines of [line], which can be lower than the typeface is tall. Compose then
 * makes the first and last lines too tall, unless it trims them. On a higher line, trimming would
 * take away the space above and below.
 */
internal fun serif(size: TextUnit, line: TextUnit): TextStyle {
    val isLow = line.value < size.value * SERIF_HEIGHT
    return TextStyle(
        fontFamily = Serif,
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

internal val TimeStyle =
    TextStyle(
        fontFamily = Serif,
        fontSize = 144.sp,
        lineHeight = 144.sp,
        // Tight, because a line shorter than the typeface's natural one is otherwise padded out.
        lineHeightStyle =
            LineHeightStyle(
                LineHeightStyle.Alignment.Center,
                LineHeightStyle.Trim.Both,
                LineHeightStyle.Mode.Tight
            )
    )

/** An app's name on the first screen. */
internal val AppNameStyle = TextStyle(fontFamily = Serif, fontSize = 48.sp)
