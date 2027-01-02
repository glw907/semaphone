package io.github.glw907.semaphone.catalog.frames

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull

/**
 * What a screen reader says for each item: its words, then what it is, whether it is off, and what
 * a tap does.
 */
internal fun SemanticsNode.spoken(): List<String> {
    val words =
        config.getOrNull(SemanticsProperties.ContentDescription)
            ?: config.getOrNull(SemanticsProperties.Text)?.map { it.text }
    val extras =
        listOfNotNull(
            "heading".takeIf { SemanticsProperties.Heading in config },
            "button".takeIf { config.getOrNull(SemanticsProperties.Role) == Role.Button },
            "disabled".takeIf { SemanticsProperties.Disabled in config },
            config.getOrNull(SemanticsActions.OnClick)?.label?.let { "tap to $it" }
        )
    val own = words?.let { listOf((it + extras).joinToString()) }.orEmpty()
    return own + children.flatMap { it.spoken() }
}
