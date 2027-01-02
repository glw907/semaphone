package io.github.glw907.semaphone.design.calls

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Title
import io.github.glw907.semaphone.design.keys.DialedNumber
import io.github.glw907.semaphone.design.keys.KeysPage
import io.github.glw907.semaphone.design.keys.PhoneGrid

/**
 * The keypad during a call, for answering a recorded menu. A key acts at the touch, so that its
 * tone lasts as long as the finger is down.
 *
 * ```
 * TonesPage(typed, onKey = ::startTone, onLift = ::stopTone, end = Corner("End", ::hangUp))
 * ```
 *
 * @param typed every key so far. The title "Keypad" shows while there is none.
 * @param onKey gets a digit, "*", or "#", as soon as a finger touches it.
 * @param onLift is called once for each [onKey], at the lift, and also when the touch is cancelled
 * or the page closes under the finger, so that no tone is left on.
 */
@Composable
fun TonesPage(
    typed: String,
    onKey: (Char) -> Unit,
    onLift: () -> Unit,
    end: Corner,
    modifier: Modifier = Modifier
) {
    KeysPage(keys = { PhoneGrid(onKey, onLift = onLift) }, modifier, yes = end) {
        if (typed.isEmpty()) Title("Keypad") else DialedNumber(typed)
    }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TonesPagePreview() = PreviewPage(dark = false) {
    TonesPage("", onKey = {}, onLift = {}, end = Corner("End", onTap = {}))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TonesPageNightPreview() = PreviewPage(dark = true, larger = true) {
    TonesPage("1#", onKey = {}, onLift = {}, end = Corner("End", onTap = {}))
}
