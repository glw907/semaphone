package io.github.glw907.semaphone.design.keys

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Title
import io.github.glw907.semaphone.design.frames.serif
import io.github.glw907.semaphone.design.ink.InkText

/**
 * The page for typing a phone number. The number takes the place of the title "Keypad" from its
 * first digit.
 *
 * ```
 * KeypadPage(number, onKey = ::add, yes = Corner("Call", ::call), no = Corner("Undo", ::undo))
 * ```
 *
 * @param number as it is shown, such as "(907) 555-01", or empty.
 * @param onKey gets a digit, "*", or "#".
 * @param yes the word at the bottom right. It shows only when there is a number.
 * @param no the word at the bottom left. "Undo" has nothing to take back from an empty number, so
 * pass null for it then.
 */
@Composable
fun KeypadPage(
    number: String,
    onKey: (Char) -> Unit,
    yes: Corner,
    modifier: Modifier = Modifier,
    no: Corner? = null
) {
    KeysPage(
        KeysTop,
        keys = { KeyGrid(PhoneKeys, KEYPAD_COLUMNS, onKey = { onKey(it.face.single()) }) },
        modifier,
        yes.takeIf { number.isNotEmpty() },
        no
    ) {
        if (number.isEmpty()) Title("Keypad") else DialedNumber(number)
    }
}

@Composable
private fun DialedNumber(number: String) {
    InkText(
        number,
        DialedStyle,
        Modifier
            .semantics { heading() }
            .padding(start = PageMargin, top = SpaceOverNumber, end = PageMargin),
        maxLines = 3
    )
}

private val PhoneKeys =
    ('1'..'9').map { Key("$it") } + Key("*", "star") + Key("0") + Key("#", "pound")

/** Leaves room for a number of three lines, so that the keys never move under a finger. */
private val KeysTop = 230.dp

/** The size and place of a title that is too long for its line, whatever the number's length. */
private val DialedStyle = serif(40.sp, 50.sp)
private val SpaceOverNumber = 11.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun KeypadPagePreview() = PreviewPage(dark = false) {
    KeypadPage("", onKey = {}, yes = Corner("Call", onTap = {}))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun KeypadPageNightPreview() = PreviewPage(dark = true, larger = true) {
    KeypadPage(
        "(907) 555-01",
        onKey = {},
        yes = Corner("Call", onTap = {}),
        no = Corner("Undo", onTap = {})
    )
}
