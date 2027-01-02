package io.github.glw907.semaphone.design.typing

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.Times
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.OchreText
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes

/**
 * A line to type a name or a password on, with a thin line under it that shows before anyone types.
 * It goes under a page's title, and a list can follow it.
 *
 * ```
 * var name by rememberSaveable { mutableStateOf("") }
 * TypedLine(name, onType = { name = it }, ghost = "Find a name")
 * ```
 *
 * The caller keeps the words. Keep them with `rememberSaveable`, so that they outlive the app
 * being ended. Keep a secret one in a ViewModel, because LineageOS holds what `rememberSaveable`
 * keeps, outside the app. Keep each letter as it comes, because the line goes on showing one that
 * the caller leaves out.
 *
 * @param ghost gray words that say what to type. They are gone at the first letter, and a screen
 * reader goes on calling the line by them. Without them it has no name.
 * @param note a small gray sentence under the line.
 * @param mistake sets [note] in ochre, for something that went wrong and that the person can mend.
 * @param secret shows a dot for each letter, and a screen reader speaks none of them.
 */
@Composable
fun TypedLine(
    text: String,
    onType: (String) -> Unit,
    modifier: Modifier = Modifier,
    ghost: String? = null,
    note: String? = null,
    mistake: Boolean = false,
    secret: Boolean = false
) {
    FieldAndNote(note, mistake, modifier) {
        TypedField(ghost, text, onType, ghost, secret)
    }
}

/** A [TypedField] in its place under a title, and the [note] under it. */
@Composable
internal fun FieldAndNote(
    note: String?,
    mistake: Boolean,
    modifier: Modifier = Modifier,
    field: @Composable () -> Unit
) {
    Column(modifier.padding(top = (sizes.oneRow - FieldHeight) / 2)) {
        field()
        Crossfade(note?.let { Note(it, mistake) }, animationSpec = tween(Times.FADE)) { shown ->
            if (shown != null) ShownNote(shown)
        }
    }
}

private data class Note(val text: String, val isMistake: Boolean)

/** A mistake is also spoken as soon as it shows. */
@Composable
private fun ShownNote(note: Note) {
    val atMargins = Modifier.padding(start = PageMargin, top = SpaceOverNote, end = PageMargin)
    if (note.isMistake) {
        val spoken = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        OchreText(note.text, sizes.note, atMargins.then(spoken))
    } else {
        InkText(note.text, sizes.note, atMargins, colors.secondText, maxLines = Int.MAX_VALUE)
    }
}

private val SpaceOverNote = 10.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TypedLinePreview() = PreviewPage(dark = false) {
    PlainPage("Write") { TypedLine("", onType = {}, ghost = "Find a name") }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TypedLineNightPreview() = PreviewPage(dark = true, larger = true) {
    PlainPage("Mail") {
        TypedLine("blueberry7", onType = {}, note = "That's not it.", mistake = true, secret = true)
    }
}
