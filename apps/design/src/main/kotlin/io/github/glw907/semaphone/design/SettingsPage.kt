package io.github.glw907.semaphone.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/**
 * A settings page inside a [Page]: its [title], and its [groups] from the top of the list down.
 * Each child of [groups] is one group, a single line included, and the page puts the gap between
 * them.
 *
 * @param longTitle sets the title smaller. The approved drawings do it for "Morning starts" and
 * anything wider.
 */
@Composable
fun SettingsPage(
    title: String,
    modifier: Modifier = Modifier,
    longTitle: Boolean = false,
    groups: @Composable ColumnScope.() -> Unit
) {
    Box(modifier.fillMaxSize()) {
        EdgeText(
            title,
            if (longTitle) LongTitleStyle else TitleStyle,
            colors.mainText,
            Modifier
                .padding(start = PageMargin, top = TitleTop, end = PageMargin)
                .semantics { heading() }
                .height(TitleLine)
                // The typeface's natural line is taller than ours, so it spills over evenly.
                .wrapContentHeight(unbounded = true)
        )
        Column(
            Modifier.fillMaxWidth().padding(top = ListTop),
            verticalArrangement = Arrangement.spacedBy(GroupGap),
            content = groups
        )
    }
}
