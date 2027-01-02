package io.github.glw907.semaphone.design.lines

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import io.github.glw907.semaphone.design.colors

/** The color of the words under a name, for what state the entry is in. */
enum class Tone {
    /** Nothing to notice. */
    Plain,

    /** Something is on. */
    Wisteria,

    /** Something was missed, or is new. */
    Ochre
}

@Composable
@ReadOnlyComposable
internal fun Tone.color(): Color = when (this) {
    Tone.Plain -> colors.secondText
    Tone.Wisteria -> colors.wisteria
    Tone.Ochre -> colors.ochre
}

/** Words in a color are heavier, so that color isn't the only sign. */
internal fun Tone.style(plain: TextStyle): TextStyle =
    if (this == Tone.Plain) plain else plain.copy(fontWeight = FontWeight.Medium)
