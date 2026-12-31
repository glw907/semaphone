package io.github.glw907.semaphone.slauncher

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.glw907.semaphone.design.MoreTitle
import io.github.glw907.semaphone.design.PageMargin
import io.github.glw907.semaphone.design.TitleTop

/** The page "More" opens. The list of apps isn't here yet. */
@Composable
fun MoreScreen(modifier: Modifier = Modifier) {
    MoreTitle(modifier.padding(start = PageMargin, top = TitleTop, end = PageMargin))
}
