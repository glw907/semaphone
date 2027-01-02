package io.github.glw907.semaphone.design.choices

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.sizes

/**
 * An amount that a finger sets, such as how loud calls ring. The finger can be anywhere in the
 * line's height, and a tap on the track sets it too.
 *
 * ```
 * SliderLine("Calls", part, spoken = "70 percent", onChange = ::setVolume, onRelease = ::playSound)
 * ```
 *
 * @param part how much of it is filled, from 0 to 1.
 * @param spoken the amount as a screen reader says it.
 * @param onChange gets each new amount while the finger moves.
 * @param onRelease runs once when the finger lifts, after the last [onChange].
 */
@Composable
fun SliderLine(
    name: String,
    part: Float,
    spoken: String,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onRelease: (() -> Unit)? = null
) {
    val filled = part.coerceIn(0f, 1f)
    Line(
        name,
        modifier.semantics(mergeDescendants = true) {
            stateDescription = spoken
            progressBarRangeInfo = ProgressBarRangeInfo(filled, 0f..1f)
            setProgress { asked ->
                onChange(asked.coerceIn(0f, 1f))
                onRelease?.invoke()
                true
            }
        },
        end = { Track(filled, onChange, onRelease) }
    )
}

@Composable
private fun Track(part: Float, onChange: (Float) -> Unit, onRelease: (() -> Unit)?) {
    val change by rememberUpdatedState(onChange)
    val release by rememberUpdatedState(onRelease)
    val empty = colors.line
    val full = colors.mainText
    val middle = middleOfRight
    Canvas(
        Modifier
            .width(SpaceBeforeRight + TrackWidth + PageMargin)
            .height(sizes.oneRow)
            .pointerInput(Unit) {
                fun partAt(x: Float) =
                    ((x - SpaceBeforeRight.toPx()) / TrackWidth.toPx()).coerceIn(0f, 1f)

                awaitEachGesture {
                    val down = awaitFirstDown()
                    val start =
                        awaitHorizontalTouchSlopOrCancellation(down.id) { moved, _ ->
                            moved.consume()
                            change(partAt(moved.position.x))
                        }
                    if (start != null) {
                        horizontalDrag(start.id) { moved ->
                            moved.consume()
                            change(partAt(moved.position.x))
                        }
                        release?.invoke()
                        return@awaitEachGesture
                    }
                    // No drag began, so the finger lifted, slid off, or is scrolling the page.
                    val end = currentEvent.changes.firstOrNull { it.id == down.id }
                    if (end?.changedToUp() == true && end.position.y.toInt() in 0..<size.height) {
                        end.consume()
                        change(partAt(end.position.x))
                        release?.invoke()
                    }
                }
            }
    ) {
        drawBar(empty, middle, EmptyThickness, 1f)
        if (part > 0f) drawBar(full, middle, FullThickness, part)
    }
}

/** A bar with round ends, from the start of the track to [part] of its width. */
private fun DrawScope.drawBar(color: Color, middle: Dp, thickness: Dp, part: Float) = drawRoundRect(
    color,
    Offset(SpaceBeforeRight.toPx(), (middle - thickness / 2).toPx()),
    Size((TrackWidth * part).toPx(), thickness.toPx()),
    CornerRadius(thickness.toPx() / 2)
)

private val TrackWidth = 158.dp
private val EmptyThickness = 5.dp
private val FullThickness = 7.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SliderLinePreview() = PreviewPage(dark = false) {
    SliderLine("Calls", part = 0.7f, spoken = "70 percent", onChange = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SliderLineNightPreview() = PreviewPage(dark = true, larger = true) {
    SliderLine("Music", part = 0.35f, spoken = "35 percent", onChange = {})
}
