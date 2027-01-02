package io.github.glw907.semaphone.report

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.DrawnKeyboard
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.frames.Corner
import io.github.glw907.semaphone.design.typing.TypingPage

/** Files a public issue on GitHub with what is typed here. */
@Composable
fun ReportScreen(viewModel: ReportViewModel, modifier: Modifier = Modifier) =
    ReportScreen(viewModel.state, viewModel::type, viewModel::send, modifier)

@Composable
internal fun ReportScreen(
    state: ReportState,
    onType: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) = TypingPage(
    "Report a problem",
    state.typed,
    onType,
    yes = Corner(if (state.sending) "Sending…" else "Send", onSend, waiting = state.sending),
    modifier,
    note = state.outcome?.said ?: "This is public. Leave out names.",
    mistake = state.outcome != null && state.outcome != Outcome.Sent
)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ReportPreview() = PreviewPage(dark = false, keyboard = DrawnKeyboard) {
    ReportScreen(ReportState("The alarm was quiet"), onType = {}, onSend = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ReportNightPreview() =
    PreviewPage(dark = true, larger = true, keyboard = DrawnKeyboard) {
        ReportScreen(
            ReportState("The alarm was quiet", outcome = Outcome.NeedsLaptop),
            onType = {},
            onSend = {}
        )
    }
