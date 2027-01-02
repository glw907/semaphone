package io.github.glw907.semaphone.design.choices

import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Tint
import io.github.glw907.semaphone.design.pressTint

/**
 * A line that a tap turns on or off. It says which in words, because there are no switches.
 *
 * ```
 * OnOffLine("Mute", on = isMuted, onTap = { setMuted(!isMuted) })
 * ```
 *
 * When it can't change, leave [on] as it was and pass [LineStatus.Failed] with the reason.
 */
@Composable
fun OnOffLine(
    name: String,
    on: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
    status: LineStatus = LineStatus.None
) {
    Line(
        name,
        modifier
            .semantics { onClick(if (on) "turn off" else "turn on", action = null) }
            .toggleable(
                value = on,
                interactionSource = null,
                indication = Tint(colors.pressTint),
                enabled = status !is LineStatus.Waiting,
                role = Role.Switch,
                onValueChange = { onTap() }
            ),
        word = if (on) "On" else "Off",
        isOn = on,
        note = note,
        status = status
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun OnOffLinePreview() = PreviewPage(dark = false) {
    OnOffLine("Hotspot", on = true, onTap = {}, note = "Turns off when nothing is connected.")
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun OnOffLineNightPreview() = PreviewPage(dark = true, larger = true) {
    OnOffLine("Mute", on = false, onTap = {})
}
