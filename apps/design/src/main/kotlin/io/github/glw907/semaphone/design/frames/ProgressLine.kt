package io.github.glw907.semaphone.design.frames

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors

/**
 * A thin line that fills from the left as something long gets done. It goes under the [Words] that
 * say what the phone is doing, and above the line that stops it.
 *
 * ```
 * ProgressLine(part = 0.4f, spoken = "40 percent")
 * ```
 *
 * @param part how much is done, from 0 to 1.
 * @param spoken what a screen reader says for the line.
 */
@Composable
fun ProgressLine(part: Float, spoken: String, modifier: Modifier = Modifier) {
    val track = colors.line
    val done = colors.mainText
    Canvas(
        modifier
            .clearAndSetSemantics { contentDescription = spoken }
            .padding(start = PageMargin, top = SpaceAbove, end = PageMargin, bottom = SpaceBelow)
            .fillMaxWidth()
            .height(Thickness)
    ) {
        drawRect(track)
        drawRect(done, size = size.copy(width = size.width * part.coerceIn(0f, 1f)))
    }
}

private val Thickness = 2.dp
private val SpaceAbove = 14.dp
private val SpaceBelow = 24.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ProgressLinePreview() = PreviewPage(dark = false) {
    ProgressLine(part = 0.4f, spoken = "40 percent")
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ProgressLineNightPreview() = PreviewPage(dark = true, larger = true) {
    ProgressLine(part = 1f, spoken = "Done")
}
