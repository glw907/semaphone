package io.github.glw907.semaphone.design.frames

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes

/**
 * The small gray sentence under a page's title.
 *
 * ```
 * Sentence("Mobile, 4:12")
 * Sentence("That's before it starts.", mistake = true)
 * ```
 *
 * [PlainPage] places its own gray one.
 *
 * @param mistake sets it in ochre, for something that went wrong and that the person can mend.
 */
@Composable
fun Sentence(text: String, modifier: Modifier = Modifier, mistake: Boolean = false) = InkText(
    text,
    if (mistake) sizes.small.copy(fontWeight = FontWeight.Medium) else sizes.small,
    modifier.padding(horizontal = PageMargin),
    if (mistake) colors.ochre else colors.secondText,
    maxLines = Int.MAX_VALUE
)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SentencePreview() = PreviewPage(dark = false) { Sentence("Mobile, 4:12") }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun SentenceNightPreview() = PreviewPage(dark = true, larger = true) {
    Sentence("That's before it starts.", mistake = true)
}
