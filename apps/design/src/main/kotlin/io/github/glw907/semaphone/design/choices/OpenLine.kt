package io.github.glw907.semaphone.design.choices

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.pressTint

/**
 * A line that opens a page, with an arrow in the right margin.
 *
 * ```
 * OpenLine("Ringtone", onTap = openRingtone, value = "Chime")
 * OpenLine("Name", onTap = editName, note = "Semaphone")
 * ```
 *
 * @param value what is picked on that page. "On", "Connected", and "Chosen" are in wisteria.
 * @param note a value that somebody typed, or a fact about the line.
 */
@Composable
fun OpenLine(
    name: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    note: String? = null,
    status: LineStatus = LineStatus.None
) {
    Line(
        name,
        modifier.tappable(
            colors.pressTint,
            onTap,
            action = "open",
            enabled = status !is LineStatus.Waiting
        ),
        value,
        isOn = value in WordsForOn,
        note = note,
        status = status,
        opens = true
    )
}

/** The words that say something is on, in use, or the one chosen. */
private val WordsForOn = setOf("On", "Connected", "Chosen")

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun OpenLinePreview() = PreviewPage(dark = false) {
    OpenLine("Ringtone", onTap = {}, value = "Chime")
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun OpenLineNightPreview() = PreviewPage(dark = true, larger = true) {
    OpenLine(
        "Home",
        onTap = {},
        status = LineStatus.Failed("Couldn't join. Check the password.")
    )
}
