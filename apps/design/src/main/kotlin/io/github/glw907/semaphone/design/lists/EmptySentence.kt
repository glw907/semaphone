package io.github.glw907.semaphone.design.lists

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.frames.Words

/**
 * The sentence that stands where a list would be, when there is nothing to list.
 *
 * ```
 * PlainPage("Blocked") { EmptySentence("Nobody is blocked.") }
 * ```
 */
@Composable
fun EmptySentence(text: String, modifier: Modifier = Modifier) = Words(listOf(text), modifier)

@Composable
private fun Nobody() = PlainPage("Blocked") { EmptySentence("Nobody is blocked.") }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun EmptySentencePreview() = PreviewPage(dark = false) { Nobody() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun EmptySentenceNightPreview() = PreviewPage(dark = true, larger = true) { Nobody() }
