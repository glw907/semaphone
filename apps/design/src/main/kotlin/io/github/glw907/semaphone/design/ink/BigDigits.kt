package io.github.glw907.semaphone.design.ink

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TimeStyle
import io.github.glw907.semaphone.design.colors

/**
 * A large number that changes while it is on screen, such as a timer or a sum. Each digit has a
 * space of one fixed width, so a new digit moves no other. The first character's ink starts at the
 * page's left margin.
 *
 * ```
 * BigDigits("8:42", spoken = "8 minutes 42 seconds")
 * ```
 *
 * It stays on one line at one size. A page between two margins has room for ten digits.
 *
 * @param spoken what a screen reader says for it.
 */
@Composable
fun BigDigits(text: String, spoken: String, modifier: Modifier = Modifier) {
    val typeface = typefaceOf(BigDigitsStyle)
    val digits = remember(typeface) { ('0'..'9').associateWith { inkOf("$it", typeface) } }
    val (lefts, width) =
        remember(text, digits) {
            val widest = digits.values.maxOf { it.width }
            // The first digit starts at its ink, so its space has to fit only what follows that.
            val widestFirst = digits.values.maxOf { it.width - it.left }
            var end = 0f
            val lefts =
                text.mapIndexed { index, character ->
                    val digit = digits[character]
                    val ink = digit ?: inkOf(character.toString(), typeface)
                    val start = end
                    if (index == 0) {
                        end += if (digit == null) ink.width - ink.left else widestFirst
                        -ink.left
                    } else {
                        val space = if (digit == null) ink.width else widest
                        end += space
                        start + (space - ink.width) / 2
                    }
                }
            lefts to end
        }
    PlacedText(
        text,
        spoken,
        BigDigitsStyle.copy(color = colors.mainText),
        lefts,
        width,
        modifier.padding(start = PageMargin)
    )
}

/** The size doesn't grow with Larger text. */
private val BigDigitsStyle = TimeStyle.copy(fontSize = 60.sp, lineHeight = 76.sp)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun BigDigitsPreview() = PreviewPage(dark = false) {
    BigDigits("8:42", spoken = "8 minutes 42 seconds")
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun BigDigitsNightPreview() = PreviewPage(dark = true, larger = true) {
    BigDigits("1,284.50", spoken = "1,284.50")
}
