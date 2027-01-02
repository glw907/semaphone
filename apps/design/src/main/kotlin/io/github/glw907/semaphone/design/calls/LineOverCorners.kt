package io.github.glw907.semaphone.design.calls

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.frames.TapRow
import io.github.glw907.semaphone.design.ink.InkText
import io.github.glw907.semaphone.design.sizes

/** The third choice of a page that rings, over its two corner words. */
@Composable
internal fun BoxScope.LineOverCorners(
    words: String,
    style: TextStyle,
    onTap: () -> Unit,
    foot: Dp = footOverCorners
) = TapRow(
    onTap,
    Modifier.align(Alignment.BottomCenter).padding(bottom = foot).height(sizes.oneRow)
) { InkText(words, style) }

/** From the foot of the page to that line. Its top stays in place at both sizes of text. */
internal val footOverCorners: Dp
    @Composable get() = 206.dp - sizes.oneRow
