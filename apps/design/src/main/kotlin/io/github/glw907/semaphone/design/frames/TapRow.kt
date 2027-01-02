package io.github.glw907.semaphone.design.frames

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.colors
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.pressTint
import io.github.glw907.semaphone.design.sizes

/**
 * A line that can be tapped across the whole width of the page. Its content sits between the
 * margins, and a screen reader reads it as one button.
 *
 * ```
 * TapRow(onTap = onOpen, action = "open") { InkText("Alarms", sizes.name) }
 * ```
 *
 * @param action what a tap does, for a screen reader to say. With none, it says only that the line
 * can be tapped.
 */
@Composable
internal fun TapRow(
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    action: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = LeastTapHeight)
            .tappable(colors.pressTint, onTap, action)
            .padding(horizontal = PageMargin),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/**
 * Makes a place one button. It is tinted while it is pressed, acts when the finger lifts, and does
 * nothing if the finger slides off first.
 *
 * @param enabled false keeps the place and its words, and takes no tap.
 */
internal fun Modifier.tappable(
    tint: Color,
    onTap: () -> Unit,
    action: String? = null,
    enabled: Boolean = true
) = clickable(
    interactionSource = null,
    indication = Tint(tint),
    enabled = enabled,
    onClickLabel = action,
    role = Role.Button,
    onClick = onTap
)

/** The least height that is easy to tap. */
private val LeastTapHeight = 48.dp

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TapRowPreview() = PreviewPage(dark = false) {
    TapRow(onTap = {}) { InkText("Alarms", sizes.name) }
}

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun TapRowNightPreview() = PreviewPage(dark = true, larger = true) {
    TapRow(onTap = {}) { InkText("Alarms", sizes.name) }
}
