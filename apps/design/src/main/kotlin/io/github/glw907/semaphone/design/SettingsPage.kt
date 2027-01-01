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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp

/**
 * A settings page inside a [Page]: its [title], and its [groups] from the top of the list down.
 * Each child of [groups] is one group, a single line included, and the page puts the gap between
 * them.
 */
@Composable
fun SettingsPage(
    title: String,
    modifier: Modifier = Modifier,
    groups: @Composable ColumnScope.() -> Unit
) {
    Box(modifier.fillMaxSize()) {
        EdgeText(
            title,
            titleStyle(titleWidth(title), TitleWidest),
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

/** How wide [title] is at a title's ordinary size. */
@Composable
private fun titleWidth(title: String): Dp {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val width =
        remember(title, measurer) {
            measurer.measure(title, TitleStyle, maxLines = 1).size.width
        }
    return with(LocalDensity.current) { width.toDp() }
}

/** The ordinary style for a title up to [widest], and the smaller one for a wider title. */
internal fun titleStyle(width: Dp, widest: Dp): TextStyle =
    if (width > widest) LongTitleStyle else TitleStyle
