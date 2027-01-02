package io.github.glw907.semaphone.design.choices

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.pressTint

/**
 * A line that does something once, at the tap. Its name says what, so it has no arrow.
 *
 * ```
 * ActLine("Copy the code", onTap = copy, note = "482 913", status = LineStatus.Done("Copied"))
 * ```
 */
@Composable
fun ActLine(
    name: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
    status: LineStatus = LineStatus.None
) {
    Line(
        name,
        modifier.tappable(colors.pressTint, onTap, enabled = status !is LineStatus.Waiting),
        note = note,
        status = status
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ActLinePreview() = PreviewPage(dark = false) {
    ActLine("Copy the code", onTap = {}, note = "482 913", status = LineStatus.Done("Copied"))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ActLineNightPreview() = PreviewPage(dark = true, larger = true) {
    ActLine("Look for updates", onTap = {}, status = LineStatus.Waiting("Looking…"))
}
