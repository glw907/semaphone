package io.github.glw907.semaphone.design.choices

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage

/**
 * A line that can't be used now. It takes no tap, and its note says why.
 *
 * ```
 * DimLine("Hold", note = "This carrier can't hold calls.")
 * ```
 *
 * @param right a word at the right, such as the state it is stuck in.
 */
@Composable
fun DimLine(
    name: String,
    modifier: Modifier = Modifier,
    right: String? = null,
    note: String? = null
) {
    Line(
        name,
        modifier.semantics(mergeDescendants = true) { disabled() },
        word = right,
        note = note,
        isDim = true
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun DimLinePreview() = PreviewPage(dark = false) {
    DimLine("Hold", note = "This carrier can't hold calls.")
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun DimLineNightPreview() = PreviewPage(dark = true, larger = true) {
    DimLine("Mobile data", right = "Off")
}
