package io.github.glw907.semaphone.example

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.glw907.semaphone.design.PreviewPage

@Composable
internal fun ClearHistoryPage(
    key: ClearHistory,
    people: People,
    onClose: () -> Unit,
    viewModel: ClearHistoryViewModel = viewModel { ClearHistoryViewModel(key.id, people) }
) {
    val work by viewModel.state.collectAsStateWithLifecycle()
    WhenDone(work, onClose)
    ClearHistoryScreen(key.name, work, onClear = viewModel::clearHistory, onCancel = onClose)
}

@Composable
internal fun ClearHistoryScreen(
    name: String,
    work: Work,
    onClear: () -> Unit,
    onCancel: () -> Unit
) = WorkQuestion(
    "Clear history?",
    words = "All texts and calls with $name leave this phone. $name stays in Contacts.",
    yes = "Clear",
    going = "Clearing…",
    failure = "Couldn't clear the history. Try again.",
    work = work,
    onYes = onClear,
    onCancel = onCancel,
    warning = "It can't be undone."
)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ClearHistoryPreview() = PreviewPage(dark = false) {
    ClearHistoryScreen("Sam", Work.None, onClear = {}, onCancel = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun ClearHistoryNightPreview() = PreviewPage(dark = true, larger = true) {
    ClearHistoryScreen("Sam", Work.Failed, onClear = {}, onCancel = {})
}
