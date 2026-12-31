package io.github.glw907.semaphone.slauncher

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.glw907.semaphone.design.ChoiceGroup
import io.github.glw907.semaphone.design.ChoiceLine
import io.github.glw907.semaphone.design.OpeningLine
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.SettingsPage
import io.github.glw907.semaphone.phone.QuietChoice

/** Quiet's page, where the owner turns Quiet on until a time, or off before it. */
@Composable
fun QuietScreen(
    viewModel: QuietViewModel,
    onOpenMorning: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    state?.let { QuietScreen(it, viewModel::choose, onOpenMorning, modifier) }
}

/** @param onChoose is given null for "Off". */
@Composable
internal fun QuietScreen(
    state: QuietScreenState,
    onChoose: (QuietChoice?) -> Unit,
    onOpenMorning: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsPage("Quiet", modifier) {
        ChoiceGroup {
            ChoiceLine("Off", chosen = state.on == null, onChoose = { onChoose(null) })
            QuietLine("For an hour", QuietChoice.HOUR, state.on, onChoose)
            QuietLine(
                "Until morning",
                QuietChoice.MORNING,
                state.on,
                onChoose,
                note = "Favorites, alarms, and repeat calls ring."
            )
        }
        OpeningLine("Morning starts", state.morningStarts, onOpenMorning)
    }
}

@Composable
private fun QuietLine(
    name: String,
    choice: QuietChoice,
    on: ChosenQuiet?,
    onChoose: (QuietChoice?) -> Unit,
    note: String? = null
) {
    val chosen = on?.takeIf { it.choice == choice }
    ChoiceLine(
        name,
        chosen = chosen != null,
        onChoose = { onChoose(choice) },
        detail = chosen?.let { "Ends ${it.ends}" },
        note = note
    )
}

private val previewOn =
    QuietScreenState(ChosenQuiet(QuietChoice.MORNING, ends = "7:00"), morningStarts = "7:00")

@Composable
private fun QuietPreviewPage(dark: Boolean, state: QuietScreenState) =
    PreviewPage(dark) { QuietScreen(state, onChoose = {}, onOpenMorning = {}) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun QuietOffPreview() = QuietPreviewPage(dark = false, previewOn.copy(on = null))

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun QuietOnPreview() = QuietPreviewPage(dark = false, previewOn)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun QuietNightPreview() = QuietPreviewPage(dark = true, previewOn)
