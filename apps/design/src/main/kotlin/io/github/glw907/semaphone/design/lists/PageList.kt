package io.github.glw907.semaphone.design.lists

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.snapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.getScrollViewportLength
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.Times
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.MoreArrow
import io.github.glw907.semaphone.design.movement
import kotlinx.coroutines.launch

/**
 * A list that fills the space it is given, with a thin line between its entries. A finger moves it
 * like any other list. When it stops, an entry's top is at the list's top, and an entry that
 * doesn't fit whole fades out and can't be tapped. A small arrow in the right margin marks each end
 * that has more past it.
 *
 * ```
 * PageList(state = rememberPageListState()) {
 *     entries(networks, key = { it.id }) { OneLine(it.name, onTap = { onOpen(it) }) }
 * }
 * ```
 *
 * On a page with a title, use [ListPage].
 */
@Composable
fun PageList(
    modifier: Modifier = Modifier,
    state: PageListState = rememberPageListState(),
    content: PageListScope.() -> Unit
) = PageList(state, hasLines = true, modifier, content)

/**
 * The same list for another group's entries, such as the weeks of a month.
 *
 * @param hasLines false leaves out the thin lines, for entries that are parts of one thing.
 */
@Composable
internal fun PageList(
    state: PageListState,
    hasLines: Boolean,
    modifier: Modifier = Modifier,
    content: PageListScope.() -> Unit
) {
    val moving by animateFloatAsState(if (state.isMoving) 1f else 0f, tween(Times.FADE))
    val room = with(LocalDensity.current) { state.roomAfterLast?.toDp() } ?: RoomUntilKnown
    LaunchedEffect(state) { state.keepFilled() }
    val decay = rememberSplineBasedDecay<Float>()
    val settling =
        remember(state, decay) {
            snapFlingBehavior(
                SnapLayoutInfoProvider(state.entries, SnapPosition.Start),
                decay,
                movement(part = 1f)
            )
        }
    Box(modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().readByPages(state),
            state.entries,
            contentPadding = PaddingValues(bottom = room),
            flingBehavior = settling
        ) {
            PageListScope(this) { index, entry ->
                Entry(index, state, hasLines, { moving }, entry)
            }.content()
        }
        if (state.hasMoreAbove) {
            MoreArrow(up = true, Modifier.align(Alignment.TopEnd).absoluteOffset(ArrowLeft, UpTop))
        }
        if (state.hasMoreBelow) {
            MoreArrow(
                up = false,
                Modifier
                    .align(Alignment.TopEnd)
                    .absoluteOffset(ArrowLeft, DownGap)
                    .absoluteOffset { IntOffset(0, state.wholeEntries().foot) }
            )
        }
    }
}

/**
 * Lets a screen reader scroll the list. The list's default counts the room after its last entry out
 * of the distance, which can turn it around, and stops with an entry cut off.
 */
@Composable
private fun Modifier.readByPages(state: PageListState): Modifier {
    val scope = rememberCoroutineScope()
    return semantics {
        getScrollViewportLength { state.listHeight().toFloat() }
        scrollBy { _, distance ->
            scope.launch { state.turnBy(distance) }
            true
        }
    }
}

/** Takes the entries of a [PageList]. Each one is a line from this group or from `lines`. */
class PageListScope internal constructor(
    private val list: LazyListScope,
    private val frame: @Composable (index: Int, entry: @Composable () -> Unit) -> Unit
) {
    private var count = 0

    /** Adds one entry. */
    fun entry(content: @Composable () -> Unit) {
        val index = count++
        list.item { frame(index, content) }
    }

    /**
     * Adds an entry for each of [items].
     *
     * @param key tells one item from the others, so that the list stays where it is when an item
     * above is added or removed. It is unique in the list, and a type that a `Bundle` can hold.
     */
    fun <T> entries(items: List<T>, key: ((T) -> Any)? = null, content: @Composable (T) -> Unit) {
        val start = count
        count += items.size
        list.items(items.size, key?.let { { at -> it(items[at]) } }) { at ->
            frame(start + at) { content(items[at]) }
        }
    }
}

/**
 * One entry, and the thin line over it unless it is the first one showing.
 *
 * @param moving goes from 0 in a list at rest to 1 in one that moves.
 */
@Composable
private fun Entry(
    index: Int,
    state: PageListState,
    hasLines: Boolean,
    moving: () -> Float,
    content: @Composable () -> Unit
) {
    val lineColor = colors.line
    Box(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val isWhole = index in state.wholeEntries()
                alpha = if (isWhole) 1f else moving()
                // Nothing outside a layer's shape can be tapped. An empty shape also hides the
                // entry, so it waits for the end of the fade.
                clip = !isWhole && !state.isMoving && moving() == 0f
                shape = NoShape
            }.drawBehind {
                if (!hasLines || index == 0) return@drawBehind
                val isFirstShown = index == state.wholeEntries().first
                val margin = PageMargin.toPx()
                drawRect(
                    lineColor,
                    Offset(margin, 0f),
                    Size(size.width - 2 * margin, LineThickness.toPx()),
                    alpha = if (isFirstShown) moving() else 1f
                )
            }
    ) { content() }
}

private object NoShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        Outline.Rectangle(Rect.Zero)
}

/**
 * As tall as any list, so that a list can open or come back with any entry at its top. Once the
 * last entry is laid out, the room shrinks to what the end needs, and [PageListState.keepFilled]
 * fills it.
 */
private val RoomUntilKnown = 914.dp
private val LineThickness = 1.dp

/** From the right edge of the page, for an arrow 14 wide whose right side is at 401. */
private val ArrowLeft = (-10).dp
private val UpTop = (-12).dp
private val DownGap = 1.dp

@Composable
private fun LongList() = PageList(state = rememberPageListState(firstEntry = 5)) {
    entries((1..30).toList()) { OneLine("Entry $it", onTap = {}) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PageListPreview() = PreviewPage(dark = false) { LongList() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PageListNightPreview() = PreviewPage(dark = true, larger = true) { LongList() }
