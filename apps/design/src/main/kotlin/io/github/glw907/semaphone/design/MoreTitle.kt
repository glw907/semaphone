package io.github.glw907.semaphone.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The word "More". It looks the same on the first screen and as the title of the page it opens,
 * and it draws less attention than the apps' names.
 */
@Composable
fun MoreTitle(modifier: Modifier = Modifier) {
    EdgeText("More", MoreStyle, colors.secondText, modifier)
}
