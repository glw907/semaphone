package io.github.glw907.semaphone.design.ink

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TimeStyle
import io.github.glw907.semaphone.design.colors

/**
 * A large number that changes while it is on screen, such as a timer or a sum. Each digit has a
 * space of one fixed width, so a new digit moves no other. The first character's ink starts at the
 * left of its place.
 *
 * ```
 * BigDigits("8:42", spoken = "8 minutes 42 seconds", Modifier.padding(start = PageMargin))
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
    val spaces =
        remember(text, digits) {
            text.map { digits[it] ?: inkOf(it.toString(), typeface) }
        }
    val (lefts, width) =
        remember(text, spaces) {
            val widest = digits.values.maxOf { it.width }
            // The first digit starts at its ink, so its space has to fit only what follows that.
            val widestFirst = digits.values.maxOf { it.width - it.left }
            var end = 0f
            val lefts =
                text.mapIndexed { index, character ->
                    val ink = spaces[index]
                    val isFirst = index == 0
                    val start = end
                    end +=
                        when {
                            character !in digits -> ink.width - if (isFirst) ink.left else 0f
                            isFirst -> widestFirst
                            else -> widest
                        }
                    when {
                        isFirst -> -ink.left
                        character in digits -> start + (widest - ink.width) / 2
                        else -> start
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
        modifier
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
