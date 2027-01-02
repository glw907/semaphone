package io.github.glw907.semaphone.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.TextUnit

/** What a [Page] gave the parts on it. Only `design` can read it, so a test asks for it here. */
class Given internal constructor(
    val nameSize: TextUnit,
    val oneRow: Dp,
    val mainText: Color,
    val wisteria: Color,
    val ochre: Color,
    val cameraHole: DpOffset?,
    val keyboardHeight: Dp
)

/** What the [Page] being drawn gave its parts. */
val given: Given
    @Composable get() = Given(
        sizes.name.fontSize,
        sizes.oneRow,
        colors.mainText,
        colors.wisteria,
        colors.ochre,
        cameraHole,
        keyboardHeight
    )
