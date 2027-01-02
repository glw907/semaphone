package io.github.glw907.semaphone.design.calls

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.Times
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.CornerHeight
import io.github.glw907.semaphone.design.frames.CornerWord
import io.github.glw907.semaphone.design.frames.Corners
import io.github.glw907.semaphone.design.frames.lineDp
import io.github.glw907.semaphone.design.ink.InkEdge
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.movement
import io.github.glw907.semaphone.design.sizes
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * One end of a [DiamondSlider].
 *
 * ```
 * SlideWord("Answer", again = "Tap again to answer", onChoose = ::answer)
 * ```
 *
 * @property again shows over the word after one tap on it.
 * @property onChoose is called by a slide to this end, or by a second tap on the word.
 */
data class SlideWord(val word: String, val again: String, val onChoose: () -> Unit)

/**
 * Two words with a diamond on a line under them, for a choice that a pocket mustn't make. Sliding
 * the diamond to a word chooses it, and so do two taps on the word. A slide let go too soon goes
 * back, and one that starts off the diamond does nothing. It goes at the foot of a page.
 *
 * ```
 * DiamondSlider(
 *     left = SlideWord("Decline", "Tap again to decline", ::decline),
 *     right = SlideWord("Answer", "Tap again to answer", ::answer),
 *     Modifier.align(Alignment.BottomCenter)
 * )
 * ```
 *
 * A screen reader takes the slide for itself, and a pocket can't use one. So with one on, the two
 * words are plain corner words, and one tap on a word chooses it.
 */
@Composable
fun DiamondSlider(left: SlideWord, right: SlideWord, modifier: Modifier = Modifier) {
    if (isScreenReaderOn()) {
        Corners(
            yes = Corner(right.word, right.onChoose),
            no = Corner(left.word, left.onChoose),
            modifier
        )
    } else {
        SlidingWords(left, right, modifier)
    }
}

@Composable
private fun SlidingWords(left: SlideWord, right: SlideWord, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val diamond = remember(scope) { Diamond(scope) }
    val shownLeft by rememberUpdatedState(left)
    val shownRight by rememberUpdatedState(right)
    var tapped by remember { mutableStateOf<InkEdge?>(null) }
    LaunchedEffect(tapped) {
        if (tapped != null) {
            delay(TAP_AGAIN)
            tapped = null
        }
    }

    fun wordAt(edge: InkEdge) = if (edge == InkEdge.Left) shownLeft else shownRight

    fun tap(edge: InkEdge) {
        if (tapped == edge) {
            tapped = null
            wordAt(edge).onChoose()
        } else {
            tapped = edge
        }
    }

    Box(
        modifier
            .fillMaxWidth()
            .height(SliderHeight)
            .pointerInput(diamond) {
                slides(diamond, onTouch = { tapped = null }) { wordAt(it).onChoose() }
            }
            // A layer, so that a slide draws only the slider again and not the page around it.
            .graphicsLayer {}
            .drawsSlider(diamond, colors.arrow, colors.background, colors.ochre),
        Alignment.BottomCenter
    ) {
        Crossfade(
            tapped,
            Modifier
                .padding(bottom = NoteMiddle - sizes.small.lineDp / 2)
                .fillMaxWidth()
                .height(sizes.small.lineDp)
                .padding(horizontal = PageMargin),
            tween(Times.FADE),
            label = "again"
        ) { edge -> if (edge != null) TapAgain(wordAt(edge), edge) }
        Row(Modifier.padding(bottom = WordsFoot).height(CornerHeight)) {
            for (edge in listOf(InkEdge.Left, InkEdge.Right)) {
                val fade by animateFloatAsState(
                    if (tapped == null || tapped == edge) 1f else FADED,
                    tween(Times.FADE),
                    label = "other word"
                )
                CornerWord(
                    Corner(wordAt(edge).word, onTap = { tap(edge) }),
                    edge,
                    Modifier.weight(1f).graphicsLayer {
                        alpha = minOf(fade, diamond.opacityOf(edge))
                    }
                )
            }
        }
    }
}

@Composable
private fun TapAgain(word: SlideWord, edge: InkEdge) = Box(
    Modifier.fillMaxWidth(),
    if (edge == InkEdge.Left) Alignment.CenterStart else Alignment.CenterEnd
) { InkText(word.again, sizes.small, edge = edge) }

/** Where the diamond is on its line, from -1 at the left word to 1 at the right one. */
private class Diamond(private val scope: CoroutineScope) {
    var place by mutableFloatStateOf(0f)

    private var settling: Job? = null

    fun hold() = settling?.cancel()

    fun settle(at: Float) {
        hold()
        settling =
            scope.launch {
                animate(place, at, animationSpec = movement(abs(at - place))) { value, _ ->
                    place = value
                }
            }
    }

    /** The word that the diamond moves away from is at its faintest from halfway. */
    fun opacityOf(edge: InkEdge): Float {
        val away = if (edge == InkEdge.Left) place else -place
        return 1 - (1 - FADED) * (away * 2).coerceIn(0f, 1f)
    }
}

/**
 * Moves the [diamond] with a finger that came down on it. It looks at a touch before the words do,
 * because the diamond's place to touch reaches a little way over them.
 */
private suspend fun PointerInputScope.slides(
    diamond: Diamond,
    onTouch: () -> Unit,
    onChoose: (InkEdge) -> Unit
) = awaitEachGesture {
    val down = awaitFirstDown(pass = PointerEventPass.Initial)
    val travel = travel(size.width.toFloat())
    val middle = middle(size.width.toFloat(), size.height.toFloat(), diamond.place)
    val off = down.position - middle
    if (maxOf(abs(off.x), abs(off.y)) > TouchSize.toPx() / 2) return@awaitEachGesture

    down.consume()
    diamond.hold()
    onTouch()
    val start = diamond.place
    var isLetGo = false
    try {
        do {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val finger = event.changes.firstOrNull { it.id == down.id } ?: break
            // A gesture that Android takes away ends in a lift that is already used up.
            if (finger.isConsumed) break
            event.changes.forEach { it.consume() }
            val moved = (finger.position.x - down.position.x) / travel
            diamond.place = (start + moved).coerceIn(-1f, 1f)
            isLetGo = !finger.pressed
        } while (!isLetGo)
    } finally {
        val end = endNear(diamond.place)
        // A slide that chose leaves the diamond at its end, and a touch there is no second choice.
        val isChosen = isLetGo && end != 0f && end != endNear(start)
        diamond.settle(if (isChosen) end else 0f)
        if (isChosen) onChoose(if (end > 0) InkEdge.Right else InkEdge.Left)
    }
}

/** The end that a diamond let go at [place] goes on to, or 0 when it is too far from both. */
private fun endNear(place: Float) = if (abs(place) > ACTS_PAST) sign(place) else 0f

private fun Density.travel(width: Float) = width / 2 - (PageMargin + DiamondSize / 2).toPx()

/** The diamond's middle, in a slider of this [width] and [height]. */
private fun Density.middle(width: Float, height: Float, place: Float) =
    Offset(width / 2 + place * travel(width), height - LineMiddle.toPx())

private fun Modifier.drawsSlider(diamond: Diamond, line: Color, behind: Color, color: Color) =
    drawBehind {
        val middle = middle(size.width, size.height, diamond.place)
        val lineWidth = size.width - (PageMargin * 2).toPx()
        drawAt(Offset(size.width / 2, middle.y), lineWidth / LINE_WIDTH) {
            drawPath(LinePath, line)
        }
        drawAt(middle, density) {
            drawPath(GapPath, behind)
            drawPath(DiamondPath, color)
        }
    }

/** Draws what is set out around 0, 0, in dp, around [middle]. */
private fun DrawScope.drawAt(middle: Offset, scaleX: Float, draw: DrawScope.() -> Unit) =
    translate(middle.x, middle.y) { scale(scaleX, density, Offset.Zero, draw) }

private fun path(data: String) = PathParser().parsePathString(data).toPath()

/** The line as it is in the drawings, 2.2 thick in the middle and 0.8 at its ends. */
private val LinePath =
    path(
        "M-173.5 -.4C-83.5 -.5 -43.5 -1.1 0 -1.1S83.5 -.5 173.5 -.4" +
            "V.4C83.5 .5 43.5 1.1 0 1.1S-83.5 .5 -173.5 .4Z"
    )
private const val LINE_WIDTH = 347f

/** Hides the line for 10 each side of the diamond, and moves with it. */
private val GapPath = path("M-22 0L0 -22L22 0L0 22Z")

/** Its sides curve in by 0.4, and its points are eased by 1.2. */
private val DiamondPath =
    path(
        "M.77 -10.57Q5.26 -5.26 10.57 -.77Q11.5 0 10.57 .77Q5.26 5.26 .77 10.57Q0 11.5 -.77 10.57" +
            "Q-5.26 5.26 -10.57 .77Q-11.5 0 -10.57 -.77Q-5.26 -5.26 -.77 -10.57Q0 -11.5 .77 -10.57Z"
    )
private val DiamondSize = 23.dp
private val TouchSize = 72.dp

/** How far along its line a diamond that is let go chooses the word. */
private const val ACTS_PAST = 0.93f

/** How faint the word that isn't being chosen is. */
private const val FADED = 0.3f

/** How long the first tap on a word waits for the second, in milliseconds. */
private const val TAP_AGAIN = 4000L

// Each of these is measured up from the foot of the page.
private val SliderHeight = 180.dp
private val NoteMiddle = 163.dp
private val WordsFoot = 86.dp
private val LineMiddle = 54.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun DiamondSliderPreview() = PreviewPage(dark = false) {
    DiamondSlider(
        SlideWord("Decline", "Tap again to decline", onChoose = {}),
        SlideWord("Answer", "Tap again to answer", onChoose = {}),
        Modifier.align(Alignment.BottomCenter)
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun DiamondSliderNightPreview() = PreviewPage(dark = true, larger = true) {
    DiamondSlider(
        SlideWord("Decline", "Tap again to decline", onChoose = {}),
        SlideWord("Answer", "Tap again to answer", onChoose = {}),
        Modifier.align(Alignment.BottomCenter)
    )
}
