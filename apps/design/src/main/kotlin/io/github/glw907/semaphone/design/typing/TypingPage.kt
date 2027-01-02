package io.github.glw907.semaphone.design.typing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.DrawnKeyboard
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.PlainPage

/**
 * A page to type one thing on, such as a name or a password. It opens ready to type. What is typed
 * takes effect only at the corner word, which stands just above the keyboard. The word shows while
 * there is something typed, and while it is waiting.
 *
 * ```
 * var name by rememberSaveable { mutableStateOf(alarm.name) }
 * BackAsks(changed = name != alarm.name, onAsk = ::askToLeave)
 * TypingPage("Name", name, onType = { name = it }, yes = Corner("Save", onTap = ::save))
 * ```
 *
 * The caller keeps the words, as with a [TypedLine]. A space counts as something typed, so an app
 * that needs a name checks at the tap that there is more than spaces.
 *
 * @param yes the word at the bottom right, such as "Save". After a tap, give it as a gray waiting
 * one, such as "Sending…". When that fails, give the first word back with a [note] of the mistake.
 * @param ghost gray words that say what to type. They are gone at the first letter.
 * @param note a small gray sentence under the line.
 * @param mistake sets [note] in ochre, for something that went wrong and that the person can mend.
 * @param secret shows a dot for each letter, and a screen reader speaks none of them.
 */
@Composable
fun TypingPage(
    title: String,
    text: String,
    onType: (String) -> Unit,
    yes: Corner,
    modifier: Modifier = Modifier,
    ghost: String? = null,
    note: String? = null,
    mistake: Boolean = false,
    secret: Boolean = false
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    PlainPage(title, modifier, yes = yes.takeIf { it.waiting || text.isNotEmpty() }) {
        FieldAndNote(note, mistake) {
            TypedField(title, text, onType, ghost, secret, Modifier.focusRequester(focus))
        }
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TypingPagePreview() = PreviewPage(dark = false, keyboard = DrawnKeyboard) {
    TypingPage("Name", "Elizabeth Montgomery", onType = {}, yes = Corner("Save", onTap = {}))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TypingPageNightPreview() =
    PreviewPage(dark = true, larger = true, keyboard = DrawnKeyboard) {
        TypingPage(
            "Birch Street Cafe",
            "blueberry7",
            onType = {},
            yes = Corner("Join", onTap = {}),
            note = "Couldn't join. Check the password.",
            mistake = true
        )
    }
