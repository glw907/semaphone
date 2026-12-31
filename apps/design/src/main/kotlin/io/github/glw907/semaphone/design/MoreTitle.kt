package io.github.glw907.semaphone.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/**
 * The word "More", in a line of [MoreRowHeight]. It is a button on the first screen and the title
 * of the page it opens. It looks the same as both, and it draws less attention than the apps'
 * names.
 *
 * One line plays both parts, so a screen reader that has just pressed it stays on it.
 */
@Composable
fun MoreTitle(isHeading: Boolean, onTap: () -> Unit, modifier: Modifier = Modifier) {
    val part =
        if (isHeading) {
            Modifier.semantics(mergeDescendants = true) { heading() }
        } else {
            Modifier.tappable("open", colors.pressTint, onTap)
        }
    Box(
        modifier
            .fillMaxWidth()
            .height(MoreRowHeight)
            .then(part)
            .padding(horizontal = PageMargin),
        contentAlignment = Alignment.CenterStart
    ) {
        EdgeText("More", MoreStyle, colors.secondText)
    }
}
