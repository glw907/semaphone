package io.github.glw907.semaphone.example

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.glw907.semaphone.design.PreviewPage

@Composable
internal fun DeletePersonPage(
    key: DeletePerson,
    people: People,
    onClose: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: DeletePersonViewModel = viewModel { DeletePersonViewModel(key.id, people) }
) {
    val work by viewModel.state.collectAsStateWithLifecycle()
    WhenDone(work, onDeleted)
    DeletePersonScreen(key.name, work, onDelete = viewModel::delete, onCancel = onClose)
}

@Composable
internal fun DeletePersonScreen(
    name: String,
    work: Work,
    onDelete: () -> Unit,
    onCancel: () -> Unit
) = WorkQuestion(
    "Delete $name?",
    words = "Their number leaves Contacts. Your texts and calls with them stay.",
    yes = "Delete",
    going = "Deleting…",
    failure = "Couldn't delete $name. Try again.",
    work = work,
    onYes = onDelete,
    onCancel = onCancel
)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun DeletePersonPreview() = PreviewPage(dark = false) {
    DeletePersonScreen("Sam", Work.None, onDelete = {}, onCancel = {})
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun DeletePersonNightPreview() = PreviewPage(dark = true, larger = true) {
    DeletePersonScreen("Sam", Work.Going, onDelete = {}, onCancel = {})
}
