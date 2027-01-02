package io.github.glw907.semaphone.design.ink

import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.resolveAsTypeface

/**
 * Where the ink of some text starts and ends in the space it takes. Each is a share of the text's
 * size, so that one reading serves every size.
 *
 * @property left is the blank space before the ink, and is below zero when the ink starts early.
 * @property right is the blank space after the ink.
 * @property width is the whole space, both blanks included.
 */
internal class Ink(val left: Float, val right: Float, val width: Float)

/** Reads the ink of [text] in [typeface], from the outlines of its letters. */
internal fun inkOf(text: String, typeface: Typeface): Ink {
    val paint = measuringPaint(typeface)
    val outlines = Path()
    // Paint.getTextBounds is no use here. It rounds a large letter to a 64th of the text's size,
    // which is 2 dp on the clock.
    paint.getTextPath(text, 0, text.length, 0f, 0f, outlines)
    val bounds = RectF()
    outlines.computeBounds(bounds, true)
    val width = paint.measureText(text)
    return Ink(
        bounds.left / MEASURED_SIZE,
        (width - bounds.right) / MEASURED_SIZE,
        width / MEASURED_SIZE
    )
}

/** How far the typeface reaches above its baseline, as a share of the text's size. */
internal fun ascentOf(typeface: Typeface): Float =
    -measuringPaint(typeface).ascent() / MEASURED_SIZE

private fun measuringPaint(typeface: Typeface) = Paint().apply {
    this.typeface = typeface
    textSize = MEASURED_SIZE
}

private const val MEASURED_SIZE = 1000f

/** The font file that [style] is drawn with. */
@Composable
internal fun typefaceOf(style: TextStyle): Typeface {
    val typeface by LocalFontFamilyResolver.current.resolveAsTypeface(
        style.fontFamily,
        style.fontWeight ?: FontWeight.Normal
    )
    return typeface
}
