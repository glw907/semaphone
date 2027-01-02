package io.github.glw907.semaphone.catalog.choices

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull

/**
 * What a screen reader says for each line: its words, its state, what kind of control it is, and
 * what a tap does.
 */
internal fun SemanticsNode.lines(): List<String> {
    val words = config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty()
    val tap = config.getOrNull(SemanticsActions.OnClick)
    val extras =
        listOfNotNull(
            config.getOrNull(SemanticsProperties.StateDescription)?.let { "state $it" },
            "heading".takeIf { SemanticsProperties.Heading in config },
            config.getOrNull(SemanticsProperties.Role)?.toString(),
            config.getOrNull(SemanticsProperties.ProgressBarRangeInfo)?.let { "${it.current}" },
            "disabled".takeIf { SemanticsProperties.Disabled in config },
            tap?.label?.let { "tap to $it" }
        )
    val own = listOf((words + extras).joinToString()).filter { it.isNotEmpty() }
    return own + children.flatMap { it.lines() }
}
