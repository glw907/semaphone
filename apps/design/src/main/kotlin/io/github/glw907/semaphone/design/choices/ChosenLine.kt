package io.github.glw907.semaphone.design.choices

import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.frames.Tint
import io.github.glw907.semaphone.design.pressTint

/**
 * One answer of several. The one in use says "Chosen", and a tap on another takes effect at once.
 *
 * ```
 * ChosenLine("For an hour", chosen = quiet == Quiet.AnHour, onTap = { choose(Quiet.AnHour) })
 * ```
 */
@Composable
fun ChosenLine(
    name: String,
    chosen: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null
) {
    Line(
        name,
        modifier
            .semantics {
                onClick("choose", action = null)
                if (!chosen) stateDescription = "Not chosen"
            }.selectable(
                selected = chosen,
                interactionSource = null,
                indication = Tint(colors.pressTint),
                role = Role.RadioButton,
                onClick = onTap
            ),
        word = if (chosen) "Chosen" else null,
        isOn = chosen,
        note = note
    )
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ChosenLinePreview() = PreviewPage(dark = false) {
    ChosenLine("Until morning", chosen = true, onTap = {}, note = "Ends at 7:00 AM.")
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ChosenLineNightPreview() = PreviewPage(dark = true, larger = true) {
    ChosenLine("For an hour", chosen = false, onTap = {})
}
