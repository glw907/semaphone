package io.github.glw907.semaphone.design

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp

/**
 * A line that can be tapped across the whole width of the page. It acts when the finger lifts, and
 * a screen reader reads it as one button. The content sits between the page's margins.
 *
 * @param action what a tap does, such as "open", for a screen reader to say.
 */
@Composable
fun TapRow(
    height: Dp,
    action: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(height)
            .clickable(
                interactionSource = null,
                indication = PressTint(colors.pressTint),
                onClickLabel = action,
                role = Role.Button,
                onClick = onTap
            )
            .padding(horizontal = PageMargin),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
