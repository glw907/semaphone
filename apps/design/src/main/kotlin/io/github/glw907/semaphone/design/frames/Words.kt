package io.github.glw907.semaphone.design.frames

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes

/**
 * Words to read, in one or more paragraphs.
 *
 * ```
 * Words(listOf("Downloading, 40 percent. You can keep using the phone."))
 * ```
 *
 * Its first line is as far from what is above it as a line that can be tapped, so either can come
 * first on a page.
 *
 * @param warning a last paragraph, in ochre, for a loss that can't be undone.
 */
@Composable
fun Words(paragraphs: List<String>, modifier: Modifier = Modifier, warning: String? = null) {
    val style = sizes.reading
    val space = (sizes.oneRow - style.lineHeight.value.dp) / 2
    Column(
        modifier.padding(horizontal = PageMargin, vertical = space),
        Arrangement.spacedBy(ParagraphGap)
    ) {
        for (paragraph in paragraphs) InkText(paragraph, style, maxLines = Int.MAX_VALUE)
        if (warning != null) {
            InkText(
                warning,
                style.copy(fontWeight = FontWeight.Medium),
                color = colors.ochre,
                maxLines = Int.MAX_VALUE
            )
        }
    }
}

private val ParagraphGap = 20.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun WordsPreview() = PreviewPage(dark = false) {
    Words(listOf("The call didn't go through. The phone has no signal."))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun WordsNightPreview() = PreviewPage(dark = true, larger = true) {
    Words(listOf("All calls leave Phone's history."), warning = "It can't be undone.")
}
