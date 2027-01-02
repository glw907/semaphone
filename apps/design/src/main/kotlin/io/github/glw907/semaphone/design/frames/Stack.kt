package io.github.glw907.semaphone.design.frames

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PreviewPage

/**
 * Parts one under another, each against the last. Put a [Gap] between two groups of them.
 *
 * ```
 * Stack {
 *     Words(listOf("The phone will restart."))
 *     Gap()
 *     Words(listOf("Your alarms stay."))
 * }
 * ```
 */
@Composable
fun Stack(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth()) { content() }
}

/** The one space between two groups in a [Stack]. It is the same with Larger text. */
// It has no modifier, because there is only one space and nothing to change about it.
@Suppress("ktlint:compose:modifier-missing-check")
@Composable
fun Gap() {
    Spacer(Modifier.height(SpaceBetweenGroups))
}

private val SpaceBetweenGroups = 46.dp

@Composable
private fun TwoGroups() = Stack {
    Words(listOf("The phone will restart."))
    Gap()
    Words(listOf("Your alarms stay."))
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun StackPreview() = PreviewPage(dark = false) { TwoGroups() }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun StackNightPreview() = PreviewPage(dark = true, larger = true) { TwoGroups() }
