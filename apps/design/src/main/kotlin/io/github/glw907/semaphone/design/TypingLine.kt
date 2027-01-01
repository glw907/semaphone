package io.github.glw907.semaphone.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

private val TypedTop = 6.dp
private val LineDrop = 7.dp
private val LineThickness = 1.dp
private val TypingNoteTop = 12.dp
private val TypingNoteBottom = 6.dp

/** As many as leave the line under it, such as "Send", above the keyboard. */
private const val MOST_LINES = 6

/**
 * A line to type on, with a [note] under it. It grows to six lines of text, then scrolls. The note
 * is part of the line, so a screen reader reads it with the words and a tap on it starts typing.
 */
@Composable
fun TypingLine(
    typed: String,
    onType: (String) -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null
) {
    val wisteria = colors.wisteria
    CompositionLocalProvider(
        LocalTextSelectionColors provides TextSelectionColors(wisteria, wisteria.copy(alpha = 0.4f))
    ) {
        BasicTextField(
            typed,
            onType,
            modifier.fillMaxWidth(),
            textStyle = TypedStyle.copy(colors.mainText),
            keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences),
            maxLines = MOST_LINES,
            cursorBrush = SolidColor(wisteria)
        ) { words ->
            Column(Modifier.padding(horizontal = PageMargin)) {
                Box(Modifier.padding(top = TypedTop, bottom = LineDrop)) { words() }
                Box(Modifier.fillMaxWidth().height(LineThickness).background(wisteria))
                if (note != null) {
                    EdgeText(
                        note,
                        NoteStyle,
                        colors.secondText,
                        Modifier.padding(top = TypingNoteTop, bottom = TypingNoteBottom)
                    )
                }
            }
        }
    }
}
