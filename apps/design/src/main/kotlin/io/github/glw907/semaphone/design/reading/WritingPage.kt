package io.github.glw907.semaphone.design.reading

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.PlainPage
import io.github.glw907.semaphone.design.frames.spaceOverWords
import io.github.glw907.semaphone.design.ink.inkOf
import io.github.glw907.semaphone.design.ink.typefaceOf
import io.github.glw907.semaphone.design.sizes
import kotlin.math.roundToInt

/**
 * A page to write something long on, such as a note. It opens ready to type, with the cursor after
 * the last word. The first line is where [TextPage] has it, and the words end above the corner word
 * and the keyboard. When there are more, they scroll.
 *
 * Two paragraphs are a whole blank line apart, where [TextPage] has them 20 apart. A field gives a
 * smaller gap only by drawing more empty lines, or a tiny cursor at the end of a paragraph.
 *
 * ```
 * var text by rememberSaveable { mutableStateOf(note.text) }
 * WritingPage("Porch paint", text, onType = { text = it }, yes = Corner("Save", onTap = onSave))
 * ```
 *
 * The caller keeps the words. Keep them with `rememberSaveable` or somewhere safer, so that Back or
 * a restart doesn't lose them.
 *
 * @param yes the word at the bottom right, such as "Save".
 */
@Composable
fun WritingPage(
    title: String,
    text: String,
    onType: (String) -> Unit,
    yes: Corner,
    modifier: Modifier = Modifier
) {
    PlainPage(title, modifier, yes = yes) { WritingPlace(text, onType) }
}

@Composable
private fun WritingPlace(text: String, onType: (String) -> Unit) {
    val style = sizes.reading.copy(color = colors.mainText)
    val line = rememberTextMeasurer().measure("", style).size.height
    val wisteria = colors.wisteria
    // A field can't place each line by its ink, so the space beside a usual letter comes off here.
    val typeface = typefaceOf(style)
    val share = remember(typeface) { inkOf(USUAL_LETTER, typeface).left }
    val beside = with(LocalDensity.current) { (style.fontSize * share).toDp() }
    val scroll = rememberScrollState()
    val focus = remember { FocusRequester() }
    val typed = rememberTextFieldState(text)
    KeepInStep(typed, text, onType)
    LaunchedEffect(Unit) { focus.requestFocus() }
    SettleWhenStopped(scroll) {
        val nearest = (scroll.value.toFloat() / line).roundToInt() * line
        nearest.coerceAtMost(scroll.maxValue) - scroll.value
    }
    Box(
        Modifier
            .fillMaxSize()
            .padding(top = spaceOverWords)
            .wholeEntriesHigh(line)
    ) {
        CompositionLocalProvider(
            LocalTextSelectionColors provides
                TextSelectionColors(wisteria, wisteria.copy(alpha = 0.4f))
        ) {
            BasicTextField(
                typed,
                Modifier.fillMaxSize().focusRequester(focus),
                textStyle = style,
                keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences),
                cursorBrush = SolidColor(wisteria),
                decorator = { words ->
                    Box(Modifier.padding(start = PageMargin - beside, end = PageMargin)) { words() }
                },
                scrollState = scroll
            )
        }
        MoreArrows(scroll)
    }
}

/**
 * Tells the caller what is typed, and takes in a [text] that the caller changes itself. The field
 * can be some letters ahead of [text], so a [text] that only repeats what was typed is left.
 */
@Composable
private fun KeepInStep(typed: TextFieldState, text: String, onType: (String) -> Unit) {
    val currentOnType by rememberUpdatedState(onType)
    val told = remember { ToldWords(text) }
    LaunchedEffect(text) {
        if (told.isNew(text)) typed.setTextAndPlaceCursorAtEnd(text)
    }
    LaunchedEffect(typed) {
        snapshotFlow { typed.text.toString() }.collect { words ->
            if (told.tell(words)) currentOnType(words)
        }
    }
}

/**
 * The words that a caller has, then those it was told since and hasn't given back, oldest first. A
 * caller that saves the words first gives them back late, when more has been typed.
 */
internal class ToldWords(text: String) {
    private val told = mutableListOf(text)

    /** Takes in the words now in the field. True when the caller must be told of them. */
    fun tell(words: String): Boolean {
        if (words == told.last()) return false
        told += words
        return true
    }

    /** Takes in the caller's [text]. True when it is the caller's change, and the field needs it. */
    fun isNew(text: String): Boolean {
        val back = told.indexOf(text)
        if (back >= 0) {
            told.subList(0, back).clear()
            return false
        }
        told.clear()
        told += text
        return true
    }
}

private const val USUAL_LETTER = "e"

private const val NOTE =
    "Two gallons, satin. The color is 4417.\n\nScrape the north rail first. It peeled last year"

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun WritingPagePreview() = PreviewPage(dark = false, keyboard = 314.dp) {
    WritingPage("Porch paint", NOTE, onType = {}, yes = Corner("Save", onTap = {}))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun WritingPageNightPreview() = PreviewPage(dark = true, larger = true, keyboard = 314.dp) {
    WritingPage("Porch paint", NOTE, onType = {}, yes = Corner("Save", onTap = {}))
}
