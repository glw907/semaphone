package io.github.glw907.semaphone.design.reading

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TitleLine
import io.github.glw907.semaphone.design.TitleTop
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.SpaceOverTitle
import io.github.glw907.semaphone.design.frames.SpaceUnderTitle
import io.github.glw907.semaphone.design.frames.Title
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.pressTint

/**
 * A page of pictures, three to a row, from one side of the display to the other. It stops with
 * whole rows showing. A small arrow in the right margin marks each end that has more past it.
 *
 * ```
 * PicturesPage("Photos", photos.map { it.picture }, onOpen = { onOpen(it) })
 * ```
 *
 * Each picture fills its square, so its longer sides are cut off. [PicturePage] shows all of it.
 *
 * @param onOpen takes the picture that was tapped.
 */
@Composable
fun PicturesPage(
    title: String,
    pictures: List<Picture>,
    onOpen: (Picture) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState()
) {
    val cell = with(LocalDensity.current) { CellHeight.roundToPx() }
    val gap = with(LocalDensity.current) { CellGap.roundToPx() }
    SettleWhenStopped(state) { toNearestRow(state.firstVisibleItemScrollOffset, cell + gap) }
    Column(modifier.fillMaxSize().padding(top = TitleTop - SpaceOverTitle)) {
        Title(title)
        Box(
            Modifier
                .padding(top = PictureTop - TitleEnd, bottom = SpaceUnderGrid)
                .wholeEntriesHigh(cell, gap)
        ) {
            LazyVerticalGrid(
                GridCells.Fixed(3),
                Modifier.fillMaxSize(),
                state,
                verticalArrangement = Arrangement.spacedBy(CellGap),
                horizontalArrangement = Arrangement.spacedBy(CellGap),
                flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Start)
            ) {
                items(pictures) { Cell(it, onTap = { onOpen(it) }) }
            }
            MoreArrows(state, under = 19.dp)
        }
    }
}

@Composable
private fun Cell(picture: Picture, onTap: () -> Unit) = Box(Modifier.height(CellHeight)) {
    Image(picture.image, null, Modifier.fillMaxSize(), Alignment.Center, ContentScale.Crop)
    // The tint is behind what it is on, so a place of its own puts it over the picture.
    Box(
        Modifier
            .fillMaxSize()
            .tappable(colors.pressTint, onTap, action = "open")
            .semantics { contentDescription = picture.spoken }
    )
}

/**
 * From a row cut off by [past] pixels to the nearest row's top, when rows are [pitch] apart. At the
 * very end a grid stops on a row too, because its height is a whole number of them.
 */
internal fun toNearestRow(past: Int, pitch: Int) = if (past * 2 < pitch) -past else pitch - past

/** The top of the pictures, on a page whose title has one line. */
internal val PictureTop = 142.dp

/** The foot of a title of one line. */
internal val TitleEnd = TitleTop + TitleLine + SpaceUnderTitle

private val CellHeight = 135.dp
private val CellGap = 3.dp

/** Room under the pictures for the small arrow, which starts 19 below them. */
private val SpaceUnderGrid = 27.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PicturesPagePreview() = PreviewPage(dark = false) {
    PicturesPage("Photos", List(30) { samplePicture(it) }, onOpen = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PicturesPageNightPreview() = PreviewPage(dark = true, larger = true) {
    PicturesPage("Photos", List(4) { samplePicture(it) }, onOpen = {})
}
