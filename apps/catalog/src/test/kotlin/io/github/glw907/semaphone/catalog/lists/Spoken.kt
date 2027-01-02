package io.github.glw907.semaphone.catalog.lists

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull

/** What a screen reader says for each line: its words, its state, and what a tap does. */
internal fun SemanticsNode.spokenLines(): List<String> {
    val tap = config.getOrNull(SemanticsActions.OnClick)?.label
    val own =
        listOfNotNull(
            config.getOrNull(SemanticsProperties.StateDescription),
            tap?.let { "tap to $it" }
        )
    val words =
        config.getOrNull(SemanticsProperties.ContentDescription)
            ?: config.getOrNull(SemanticsProperties.Text)?.map { it.text }
    val line = if (tap == null) emptyList() else listOf((words.orEmpty() + own).joinToString())
    return line + children.flatMap { it.spokenLines() }
}
