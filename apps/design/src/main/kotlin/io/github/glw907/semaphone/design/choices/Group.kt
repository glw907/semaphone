package io.github.glw907.semaphone.design.choices

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Stack
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes

/**
 * Lines that belong together on a [ChoicesPage], with no space between them.
 *
 * ```
 * Group(heading = "Nearby") {
 *     BarsLine("Library", bars = 2, onTap = openLibrary)
 * }
 * ```
 *
 * @param heading a gray name over the group, only where it needs one.
 */
@Composable
fun Group(modifier: Modifier = Modifier, heading: String? = null, content: @Composable () -> Unit) {
    Stack(modifier) {
        if (heading != null) {
            InkText(
                heading,
                sizes.small,
                Modifier
                    .semantics { heading() }
                    .padding(start = PageMargin, end = PageMargin, bottom = SpaceUnderHeading),
                colors.secondText,
                maxLines = Int.MAX_VALUE
            )
        }
        content()
    }
}

private val SpaceUnderHeading = 2.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun GroupPreview() = PreviewPage(dark = false) {
    Group(heading = "Nearby") { BarsLine("Library", bars = 2, onTap = {}) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun GroupNightPreview() = PreviewPage(dark = true, larger = true) {
    Group { ActLine("Copy all of it", onTap = {}) }
}
