package io.github.glw907.semaphone.slauncher

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.MoreTitle
import io.github.glw907.semaphone.design.PageMargin

/** The page "More" opens. The list of apps isn't here yet. */
@Composable
fun MoreScreen(modifier: Modifier = Modifier) {
    MoreTitle(modifier.padding(start = PageMargin, top = 54.dp, end = PageMargin))
}
