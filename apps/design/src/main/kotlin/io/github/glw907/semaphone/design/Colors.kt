package io.github.glw907.semaphone.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * One version of the look, light or dark. [thinLine] is for arrows too, [wisteria] for what is on
 * or chosen, and [ochre] for what needs attention.
 */
class Colors(
    val background: Color,
    val mainText: Color,
    val secondText: Color,
    val thinLine: Color,
    val wisteria: Color,
    val ochre: Color
)

/** [Colors.background] is also in `res/values/colors.xml`, which Android reads at launch. */
internal val LightColors =
    Colors(
        background = Color(0xFFDFD9D1),
        mainText = Color(0xFF1F1C19),
        secondText = Color(0xFF47423C),
        thinLine = Color(0xFF7E7870),
        wisteria = Color(0xFF614B73),
        ochre = Color(0xFF6A4F13)
    )

/** [Colors.background] is also in `res/values-night/colors.xml`. */
internal val DarkColors =
    Colors(
        background = Color(0xFF151310),
        mainText = Color(0xFFD0CDCA),
        secondText = Color(0xFFAEABA6),
        thinLine = Color(0xFF6B6660),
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
