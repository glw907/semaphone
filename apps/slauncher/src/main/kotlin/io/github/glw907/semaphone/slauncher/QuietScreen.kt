package io.github.glw907.semaphone.slauncher

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.choices.ChoicesPage
import io.github.glw907.semaphone.design.choices.ChosenLine
import io.github.glw907.semaphone.design.choices.Group
import io.github.glw907.semaphone.design.choices.OpenLine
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
    ChoicesPage("Quiet", modifier) {
        Group {
            ChosenLine("Off", chosen = state.on == null, onTap = { onChoose(null) })
            QuietLine("For an hour", QuietChoice.HOUR, state.on, onChoose)
            QuietLine(
                "Until morning",
                QuietChoice.MORNING,
                state.on,
                onChoose,
                note = "Favorites, alarms, and repeat calls ring."
            )
        }
        Group {
            OpenLine("Morning starts", onTap = onOpenMorning, value = state.morningStarts)
        }
    }
}

/** While the line is chosen, its note starts with the end. */
@Composable
private fun QuietLine(
    name: String,
    choice: QuietChoice,
    on: ChosenQuiet?,
    onChoose: (QuietChoice?) -> Unit,
    note: String? = null
) {
    val ends = on?.takeIf { it.choice == choice }?.let { "${it.ends}." }
    ChosenLine(
        name,
        chosen = ends != null,
        onTap = { onChoose(choice) },
        note = listOfNotNull(ends, note).joinToString(" ").ifEmpty { null }
    )
}

/** A sample for the previews and the saved pictures. */
internal val previewOn =
    QuietScreenState(ChosenQuiet(QuietChoice.MORNING, "Ends at 7:00 AM"), morningStarts = "7:00 AM")

@Composable
private fun QuietPreviewPage(state: QuietScreenState, dark: Boolean = false) =
    PreviewPage(dark, larger = dark) { QuietScreen(state, onChoose = {}, onOpenMorning = {}) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun QuietOffPreview() = QuietPreviewPage(previewOn.copy(on = null))

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun QuietOnPreview() = QuietPreviewPage(previewOn)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun QuietNightPreview() = QuietPreviewPage(previewOn, dark = true)
