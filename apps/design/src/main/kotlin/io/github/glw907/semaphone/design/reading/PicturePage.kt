package io.github.glw907.semaphone.design.reading

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TitleTop
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Corners
import io.github.glw907.semaphone.design.frames.SpaceOverTitle
import io.github.glw907.semaphone.design.frames.Stack
import io.github.glw907.semaphone.design.frames.Title
import io.github.glw907.semaphone.design.frames.Words
import io.github.glw907.semaphone.design.frames.cornersHeight

/**
 * A page with one picture, from one side of the display to the other, and what can be done with it
 * underneath. All of the picture shows. A wide one is in the middle of the same place, so what is
 * under it never moves.
 *
 * ```
 * PicturePage("Sunday", photo.picture, yes = Corner("Send", onTap = onSend)) {
 *     Words(listOf("From Anna."))
 * }
 * ```
 *
 * @param yes the word at the bottom right, such as "Send".
 * @param content what is under the picture, which gives up height when there isn't room for both.
 */
@Composable
fun PicturePage(
    title: String,
    picture: Picture,
    modifier: Modifier = Modifier,
    yes: Corner? = null,
    content: @Composable () -> Unit = {}
) {
    Box(modifier.fillMaxSize()) {
        Column(
            Modifier.padding(
                top = TitleTop - SpaceOverTitle,
                bottom = if (yes == null) 0.dp else cornersHeight
            )
        ) {
            Title(title)
            Image(
                picture.image,
                picture.spoken,
                Modifier
                    .padding(top = PictureTop - TitleEnd)
                    .weight(1f, fill = false)
                    .height(PictureHeight)
                    .fillMaxSize()
            )
            Stack(Modifier.padding(top = SpaceUnderPicture), content)
        }
        Corners(yes, no = null, Modifier.align(Alignment.BottomCenter))
    }
}

private val PictureHeight = 548.dp
private val SpaceUnderPicture = 13.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PicturePagePreview() = PreviewPage(dark = false) {
    PicturePage("Sunday", samplePicture(0), yes = Corner("Send", onTap = {})) {
        Words(listOf("From Anna."))
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun PicturePageNightPreview() = PreviewPage(dark = true, larger = true) {
    PicturePage("Sunday", samplePicture(0))
}
