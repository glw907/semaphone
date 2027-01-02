package io.github.glw907.semaphone.design.keys

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.TitleTop
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.frames.Corners
import io.github.glw907.semaphone.design.frames.Sentence
import io.github.glw907.semaphone.design.frames.SpaceOverTitle
import io.github.glw907.semaphone.design.frames.Title

/**
 * The frame of a page of keys. Its [head] is a column that starts where a title does. Unlike
 * `PlainPage`, it has [keys] that stay where they are whatever the head holds. Only a head too tall
 * for its space moves them down. Every page of keys has them at the same height.
 */
@Composable
internal fun KeysPage(
    keys: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    yes: Corner? = null,
    no: Corner? = null,
    head: @Composable ColumnScope.() -> Unit
) {
    Box(modifier.fillMaxSize()) {
        Column(Modifier.padding(top = HeadTop)) {
            // One height for the whole head. Each part's own would round, and the keys would drift.
            Column(Modifier.heightIn(min = KeysTop - HeadTop), content = head)
            keys()
        }
        Corners(yes, no, Modifier.align(Alignment.BottomCenter))
    }
}

private val HeadTop = TitleTop - SpaceOverTitle

/**
 * From the top of the display to the keys. Here each key's middle is where a thumb reaches without
 * a new grip, with 9 mm to spare at the hardest one. At 230 the 1 had 2 mm. The head still has room
 * for a number of three lines. "Where a thumb reaches" in `docs/design-rules.md` has the numbers.
 */
private val KeysTop = 292.dp

/**
 * The sentence between what is typed and the keys. Nothing is drawn for an empty one.
 *
 * @param mistake also has a screen reader say the sentence as soon as it shows.
 */
@Composable
internal fun SentenceOverKeys(
    text: String,
    modifier: Modifier = Modifier,
    mistake: Boolean = false
) {
    if (text.isEmpty()) return
    val said = if (mistake) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier
    Sentence(text, modifier.then(said), mistake)
}

/** The twelve keys of a phone. [onKey] gets a digit, "*", or "#". */
@Composable
internal fun PhoneGrid(
    onKey: (Char) -> Unit,
    modifier: Modifier = Modifier,
    onLift: (() -> Unit)? = null
) {
    KeyGrid(PhoneKeys, KEYPAD_COLUMNS, onKey = { onKey(it.face.single()) }, modifier, onLift)
}

private val PhoneKeys =
    ('1'..'9').map { Key("$it") } + Key("*", "star") + Key("0") + Key("#", "pound")

/** 1 to 9, then 0 and Undo. A digit not in [next] is lighter, and so is Undo without [canErase]. */
internal fun digitsAndUndo(next: Set<Char>, canErase: Boolean): List<Key> {
    fun key(digit: Char) = Key("$digit", isOn = digit in next)
    return ('1'..'9').map(::key) + Key.Blank + key('0') + Key(UNDO, isOn = canErase)
}

/** The keys of [digitsAndUndo], in their grid. */
@Composable
internal fun DigitGrid(
    next: Set<Char>,
    onKey: (Char) -> Unit,
    onErase: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    KeyGrid(
        digitsAndUndo(next, canErase = onErase != null),
        KEYPAD_COLUMNS,
        onKey = { if (it.face == UNDO) onErase?.invoke() else onKey(it.face.single()) },
        modifier
    )
}

private const val UNDO = "Undo"
private const val KEYPAD_COLUMNS = 3
internal val AllDigits = ('0'..'9').toSet()

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun KeysPagePreview() = PreviewPage(dark = false) {
    KeysPage(
        keys = { DigitGrid(AllDigits, onKey = {}, onErase = {}) },
        yes = Corner("Save", onTap = {})
    ) { Title("Time") }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun KeysPageNightPreview() = PreviewPage(dark = true, larger = true) {
    KeysPage(keys = { DigitGrid(AllDigits, onKey = {}, onErase = null) }) {
        Title("PIN")
        SentenceOverKeys("That's not it. Try again.", mistake = true)
    }
}
