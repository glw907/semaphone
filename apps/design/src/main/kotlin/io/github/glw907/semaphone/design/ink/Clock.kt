package io.github.glw907.semaphone.design.ink

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TimeStyle
import io.github.glw907.semaphone.design.colors

/**
 * The time in the largest type, at the page's left margin. Each pair of characters has its own
 * space between, so that the time looks evenly set.
 *
 * ```
 * Clock("2:29", Modifier.paddingFromBaseline(top = 211.dp))
 * ```
 *
 * @param time digits and a colon, such as `2:29`. A screen reader reads it as it is.
 */
@Composable
fun Clock(time: String, modifier: Modifier = Modifier) {
    val typeface = typefaceOf(TimeStyle)
    val characters = remember(time, typeface) { time.map { inkOf(it.toString(), typeface) } }
    val lefts =
        remember(time, characters) {
            var left = -(characters.firstOrNull()?.left ?: 0f) - overhang(time) / THOUSANDTHS
            clockGaps(time).mapIndexed { index, gap ->
                left += gap / THOUSANDTHS
                left.also { left += characters[index].width }
            }
        }
    val width = if (time.isEmpty()) 0f else lefts.last() + characters.last().width
    PlacedText(
        time,
        time,
        TimeStyle.copy(color = colors.mainText),
        lefts,
        width,
        modifier.padding(start = PageMargin)
    )
}

/** What a digit adds to the space beside it, in thousandths of the text's size. */
private class Spacing(val before: Int, val after: Int, val toColon: Int, val fromColon: Int)

/** Set by eye, one digit at a time, in the approved drawings. */
private val Spacings =
    mapOf(
        '0' to Spacing(before = 2, after = 2, toColon = -25, fromColon = 15),
        '1' to Spacing(before = -32, after = -21, toColon = -68, fromColon = -19),
        '2' to Spacing(before = -7, after = 0, toColon = -20, fromColon = 9),
        '3' to Spacing(before = -9, after = -4, toColon = -25, fromColon = 14),
        '4' to Spacing(before = 0, after = 5, toColon = 9, fromColon = 35),
        '5' to Spacing(before = 7, after = -4, toColon = -25, fromColon = 22),
        '6' to Spacing(before = 1, after = -1, toColon = -20, fromColon = 17),
        '7' to Spacing(before = -12, after = -13, toColon = -35, fromColon = 11),
        '8' to Spacing(before = -5, after = -7, toColon = -26, fromColon = 14),
        '9' to Spacing(before = 5, after = -6, toColon = -31, fromColon = 26)
    )

/**
 * The space that is added before each character of [time], in thousandths of the text's size. The
 * space before a colon depends only on the hour, so a new minute moves neither.
 */
internal fun clockGaps(time: String): List<Int> = time.mapIndexed { index, character ->
    val last = time.getOrNull(index - 1)
    when {
        last == null -> 0
        character == ':' -> Spacings[last]?.toColon ?: 0
        last == ':' -> Spacings[character]?.fromColon ?: 0
        else -> (Spacings[last]?.after ?: 0) + (Spacings[character]?.before ?: 0)
    }
}

/**
 * How far the first digit reaches past the margin, in thousandths of the text's size. A round
 * shape set exactly on a margin looks as if it starts inside it. This is 0.75 dp.
 */
private fun overhang(time: String): Float = if (time.firstOrNull() in "03689".toSet()) 5.2f else 0f

private const val THOUSANDTHS = 1000f

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ClockPreview() = PreviewPage(dark = false) { Clock("2:29") }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ClockNightPreview() = PreviewPage(dark = true, larger = true) { Clock("10:45") }
