package io.github.glw907.semaphone.report

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import io.github.glw907.semaphone.design.ActionLine
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.SettingsPage
import io.github.glw907.semaphone.design.TypingLine

/** Files a public issue on GitHub with what is typed here. The keyboard is up from the start. */
@Composable
fun ReportScreen(viewModel: ReportViewModel, modifier: Modifier = Modifier) {
    val typing = remember { FocusRequester() }
    LaunchedEffect(typing) { typing.requestFocus() }
    ReportScreen(
        viewModel.state,
        viewModel::type,
        viewModel::send,
        modifier,
        Modifier.focusRequester(typing)
    )
}

@Composable
internal fun ReportScreen(
    state: ReportState,
    onType: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    typingModifier: Modifier = Modifier
) {
    SettingsPage("Report a problem", modifier) {
        Column {
            TypingLine(
                state.typed,
                onType,
                typingModifier,
                note = "This is public. Leave out names."
            )
            ActionLine(
                "Send",
                "send",
                onSend,
                word = "Sending".takeIf { state.sending },
                note = state.note
            )
        }
    }
}

@Composable
private fun ReportPreviewPage(dark: Boolean, modifier: Modifier = Modifier, note: String? = null) =
    PreviewPage(dark, modifier) {
        ReportScreen(ReportState("The alarm was very quiet", note = note), onType = {}, onSend = {})
    }

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun ReportPreview() = ReportPreviewPage(dark = false)

@Preview(widthDp = 411, heightDp = 914)
@Composable
internal fun ReportNightPreview() = ReportPreviewPage(dark = true)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ReportNotSentPreview() =
    ReportPreviewPage(dark = false, note = Outcome.NeedsLaptop.said)
