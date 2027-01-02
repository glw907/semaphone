package io.github.glw907.semaphone.design.reading

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.snapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.Times
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.ParagraphGap
import io.github.glw907.semaphone.design.frames.Stack
import io.github.glw907.semaphone.design.frames.spaceOverWords
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.movement
import io.github.glw907.semaphone.design.sizes
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Words to read that scroll when they are longer than their place, with [under] after them. They
 * stop with a line's top at the top of the place, and a line that doesn't fit whole fades out. The
 * first line is where `Words` puts it.
 *
 * ```
 * LongWords(note.paragraphs) { Sentence("Changed Sunday") }
 * ```
 */
@Composable
internal fun LongWords(paragraphs: List<String>, under: @Composable () -> Unit) {
    val style = sizes.reading
    val space = spaceOverWords
    val scroll = rememberScrollState()
    val places = remember(scroll) { LinePlaces(scroll) }
    val hiding by animateFloatAsState(if (scroll.isScrollInProgress) 0f else 1f, tween(Times.FADE))
    val background = colors.background
    SettleWhenStopped(scroll) { places.toNearest() }
    Box(Modifier.fillMaxSize().padding(top = space)) {
        WordsInLines(
            paragraphs,
            style,
            space,
            places,
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val foot = Offset(0f, places.wholeFoot().toFloat())
                    drawRect(background, foot, Size(size.width, size.height - foot.y), hiding)
                }.verticalScroll(scroll, flingBehavior = settling(places))
        ) {
            Stack(
                Modifier.graphicsLayer {
                    // Nothing outside a layer's shape can be tapped.
                    clip = hiding == 1f && !places.isEndWhole()
                    shape = NoShape
                },
                under
            )
        }
        MoreArrows(scroll)
    }
}

/**
 * Lays out the paragraphs with [under] after them, [space] lower, and tells [places] where each
 * line is. An empty [under] takes no space, so that text that fits has nowhere to scroll.
 */
@Composable
private fun WordsInLines(
    paragraphs: List<String>,
    style: TextStyle,
    space: Dp,
    places: LinePlaces,
    modifier: Modifier = Modifier,
    under: @Composable () -> Unit
) {
    Layout(
        contents =
            listOf(
                {
                    for (paragraph in paragraphs) {
                        InkText(
                            paragraph,
                            style,
                            Modifier.padding(horizontal = PageMargin),
                            maxLines = Int.MAX_VALUE
                        )
                    }
                },
                under
            ),
        modifier = modifier
    ) { (words, after), limits ->
        val free = limits.copy(minHeight = 0)
        val line = style.lineHeight.toPx()
        val lines = mutableListOf<LinePlace>()
        val placed =
            words.map { it.measure(free) }.associateWith { paragraph ->
                val top = lines.lastOrNull()?.let { it.foot + ParagraphGap.roundToPx() } ?: 0
                lines += linesOf(top, paragraph.height, (paragraph.height / line).roundToInt())
                top
            }
        val end = after.map { it.measure(free) }
        val endHeight = end.sumOf { it.height }
        val foot = lines.lastOrNull()?.foot ?: 0
        val endTop = foot + space.roundToPx()
        if (endHeight > 0) lines += LinePlace(foot, endTop + endHeight)
        places.update(lines, limits.minHeight)
        layout(limits.maxWidth, places.lastStop() + limits.minHeight) {
            for ((paragraph, top) in placed) paragraph.place(0, top)
            end.forEach { it.place(0, endTop) }
        }
    }
}

/** A fling that runs as far as any other, then goes on to the next line's top. */
@Composable
private fun settling(places: LinePlaces) = with(LocalDensity.current) {
    val decay = rememberSplineBasedDecay<Float>()
    val flick = Times.Flick.toPx()
    remember(places, decay, flick) {
        snapFlingBehavior(
            object : SnapLayoutInfoProvider {
                override fun calculateSnapOffset(velocity: Float) = when {
                    velocity > flick -> places.toNext()
                    velocity < -flick -> places.toLast()
                    else -> places.toNearest()
                }.toFloat()
            },
            decay,
            movement(part = 1f)
        )
    }
}

private object NoShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        Outline.Rectangle(Rect.Zero)
}

/** One line, in pixels from the top of the first one. */
internal data class LinePlace(val top: Int, val foot: Int)

private fun linesOf(top: Int, height: Int, count: Int) =
    List(count) { LinePlace(top + height * it / count, top + height * (it + 1) / count) }

/** Where the lines of a [LongWords] are, and where it can stop. */
@Stable
internal class LinePlaces(private val scroll: ScrollState) {
    private var lines by mutableStateOf(emptyList<LinePlace>())
    private var height by mutableIntStateOf(0)

    // Not a state, because whoever reads it has just brought it up to date.
    private var footAtRest = 0

    private val stops get() = stops(lines, height)

    /** Takes in the lines, with anything after the text as the last, and the place's [height]. */
    fun update(lines: List<LinePlace>, height: Int) {
        this.lines = lines
        this.height = height
    }

    fun toNearest(): Int {
        // Text that comes back where it was has a place before it has lines.
        if (lines.isEmpty()) return 0
        return stops.map { it - scroll.value }.minBy(::abs)
    }

    fun toNext() = (stops.firstOrNull { it >= scroll.value } ?: lastStop()) - scroll.value

    fun toLast() = stops.last { it <= scroll.value } - scroll.value

    fun lastStop() = stops.last()

    fun isEndWhole() = lines.isEmpty() || lines.last().foot <= scroll.value + height

    /**
     * Where the last line that shows whole ends, from the top of the place. While the text moves,
     * it is where that was when the move began.
     */
    fun wholeFoot(): Int {
        if (!scroll.isScrollInProgress) {
            val foot = lines.lastOrNull { it.foot <= scroll.value + height }?.foot ?: height
            footAtRest = foot - scroll.value
        }
        return footAtRest
    }
}

/**
 * Where text with these [lines] can stop in a place this [height]: with a line at the top, down to
 * the first stop that shows the end.
 */
internal fun stops(lines: List<LinePlace>, height: Int): List<Int> {
    val end = (lines.lastOrNull()?.foot ?: 0) - height
    if (end <= 0) return listOf(0)
    val tops = lines.map { it.top }
    return tops.filter { it < end } + (tops.firstOrNull { it >= end } ?: end)
}

private val Lines = List(12) { "A paragraph that wraps onto a second line, number ${it + 1}." }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LongWordsPreview() = PreviewPage(dark = false) { LongWords(Lines) {} }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun LongWordsNightPreview() = PreviewPage(dark = true, larger = true) {
    LongWords(Lines) {}
}
