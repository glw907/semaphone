package io.github.glw907.semaphone.design.keys

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Tint
import io.github.glw907.semaphone.design.frames.saidAs
import io.github.glw907.semaphone.design.frames.serif
import io.github.glw907.semaphone.design.frames.tappable
import io.github.glw907.semaphone.design.pressTint

/**
 * One key of a [KeyGrid].
 *
 * @property face what is drawn: one character, or a word such as "Undo", which is set smaller.
 * @property spoken what a screen reader says for it, such as "star" for "*".
 * @property isOn false draws it lighter, and it then does nothing.
 */
data class Key(val face: String, val spoken: String = face, val isOn: Boolean = true) {
    companion object {
        /** A place with no key in it. */
        val Blank = Key("")
    }
}

/**
 * Keys in rows across the page, with no boxes around them. It fills its width.
 *
 * ```
 * KeyGrid(listOf(Key("7"), Key("8"), Key("9"), Key("÷", "divided by")), columns = 4, onKey = ::add)
 * ```
 *
 * A key acts when the finger lifts, and does nothing if the finger slides off first. With [onLift],
 * it acts at the touch instead, for a tone that sounds while it is held.
 *
 * @param keys the keys, row by row from the top left.
 * @param onLift is called once when the last key held is let go. A finger that slides off its key,
 * a gesture that LineageOS takes over, and a grid that leaves the page all let go too.
 * Don't change it to null while a key is held.
 */
@Composable
fun KeyGrid(
    keys: List<Key>,
    columns: Int,
    onKey: (Key) -> Unit,
    modifier: Modifier = Modifier,
    onLift: (() -> Unit)? = null
) {
    val latestOnLift by rememberUpdatedState(onLift)
    val held = remember { HeldKeys(onLastLift = { latestOnLift?.invoke() }) }
    Column(modifier.fillMaxWidth().padding(horizontal = GridMargin)) {
        for (row in keys.chunked(columns)) {
            Row(Modifier.height(RowHeight)) {
                for (key in row) {
                    val place = Modifier.weight(1f)
                    when {
                        key == Key.Blank -> Spacer(place)
                        onLift == null -> LiftKey(key, onKey, place)
                        else -> TouchKey(key, onKey, held, place)
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Counts the keys under fingers, so that a key let go doesn't end the tone of the next one. */
private class HeldKeys(private val onLastLift: () -> Unit) {
    private var count = 0

    fun press() {
        count++
    }

    fun lift() {
        count--
        if (count == 0) onLastLift()
    }
}

@Composable
private fun LiftKey(key: Key, onKey: (Key) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.tappable(colors.pressTint, onTap = { onKey(key) }, enabled = key.isOn)) {
        Face(key)
    }
}

@Composable
private fun TouchKey(
    key: Key,
    onKey: (Key) -> Unit,
    held: HeldKeys,
    modifier: Modifier = Modifier
) {
    val press by rememberUpdatedState {
        held.press()
        onKey(key)
    }
    val interactions = remember { MutableInteractionSource() }
    val touch =
        Modifier.pointerInput(held) {
            awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
                val pressed = PressInteraction.Press(down.position)
                interactions.tryEmit(pressed)
                press()
                // A grid that leaves the page cancels this wait, and nothing else would let go.
                try {
                    waitForUpOrCancellation()?.consume()
                } finally {
                    interactions.tryEmit(PressInteraction.Release(pressed))
                    held.lift()
                }
            }
        }
    Box(
        modifier
            .indication(interactions, Tint(colors.pressTint))
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (key.isOn) {
                    onClick {
                        press()
                        held.lift()
                        true
                    }
                } else {
                    disabled()
                }
            }.then(if (key.isOn) touch else Modifier)
    ) {
        Face(key)
    }
}

@Composable
private fun Face(key: Key) {
    BasicText(
        key.face,
        Modifier.saidAs(key.spoken).fillMaxWidth(),
        style = (if (key.face.length == 1) CharacterStyle else WordStyle).copy(
            color = if (key.isOn) colors.mainText else colors.faintText,
            textAlign = TextAlign.Center
        ),
        maxLines = 1
    )
}

private val GridMargin = 20.dp
private val RowHeight = 104.dp

// Neither size grows with Larger text.
private val CharacterStyle = serif(44.sp, 104.sp)
private val WordStyle = serif(28.sp, 104.sp)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun KeyGridPreview() = PreviewPage(dark = false) {
    KeyGrid("123456789".map { Key("$it") }, columns = 3, onKey = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun KeyGridNightPreview() = PreviewPage(dark = true, larger = true) {
    KeyGrid(listOf("+", "Clear", "(", ")").map { Key(it) }, columns = 4, onKey = {})
}
