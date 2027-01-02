package io.github.glw907.semaphone.design.first

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import io.github.glw907.semaphone.design.colors

/**
 * The ochre dot for something new, after words on a baseline.
 *
 * @param gap the space between the words and the dot.
 * @param rise how far the dot's center is above the baseline.
 */
@Composable
internal fun RowScope.Dot(size: Dp, gap: Dp, rise: Dp) {
    val baseline = with(LocalDensity.current) { (rise + size / 2).roundToPx() }
    Spacer(
        Modifier
            .alignBy { baseline }
            .padding(start = gap)
            .size(size)
            .background(colors.ochre, CircleShape)
    )
}
