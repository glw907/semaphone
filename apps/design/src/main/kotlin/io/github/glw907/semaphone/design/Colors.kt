package io.github.glw907.semaphone.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * One version of the look, light or dark. Each color is a use in the design rules' "Color".
 *
 * @property panel goes behind another person's message and nowhere else.
 * @property faintText is for times and ghost words.
 * @property arrow is also the line under typed words.
 * @property wisteria is for what is on or chosen.
 * @property ochre is for what needs attention.
 */
class Colors(
    val background: Color,
    val panel: Color,
    val mainText: Color,
    val secondText: Color,
    val faintText: Color,
    val arrow: Color,
    val wisteria: Color,
    val ochre: Color
) {
    /** The line between two entries of a list, and a slider's track. */
    val line = arrow.copy(alpha = 0.45f)

    /** The old name of [arrow], for the parts that still draw their lines in it. */
    val thinLine get() = arrow
}

/** [Colors.background] is also in `res/values/colors.xml`, which Android reads at launch. */
internal val LightColors =
    Colors(
        background = Color(0xFFDFD9D1),
        panel = Color(0xFFEAE4DD),
        mainText = Color(0xFF1F1C19),
        secondText = Color(0xFF47423C),
        faintText = Color(0xFF625C55),
        arrow = Color(0xFF7E7870),
        wisteria = Color(0xFF614B73),
        ochre = Color(0xFF6A4F13)
    )

/** [Colors.background] is also in `res/values-night/colors.xml`. */
internal val DarkColors =
    Colors(
        background = Color(0xFF151310),
        panel = Color(0xFF221F1C),
        mainText = Color(0xFFD0CDCA),
        secondText = Color(0xFFAEABA6),
        faintText = Color(0xFF918D87),
        arrow = Color(0xFF6B6660),
        wisteria = Color(0xFFC3AED4),
        ochre = Color(0xFFD3B178)
    )

internal val LocalColors = staticCompositionLocalOf<Colors> { error("A screen draws inside Page") }

/** Laid behind a row's words while it is pressed. */
internal val Colors.pressTint: Color
    get() = mainText.copy(alpha = 0.08f)

/** The colors of the [Page] being drawn. */
val colors: Colors
    @Composable @ReadOnlyComposable
    get() = LocalColors.current
