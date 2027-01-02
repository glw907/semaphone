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
import java.text.BreakIterator

/**
 * Where the ink of some text starts and ends in the space it takes. Each is a share of the text's
 * size, so that one reading serves every size.
 *
 * @property left is the blank space before the ink, and is below zero when the ink starts early.
 * @property right is the blank space after the ink.
 * @property width is the whole space, both blanks included.
 * @property foot is how far the lowest letter reaches below the baseline.
 */
internal class Ink(val left: Float, val right: Float, val width: Float, val foot: Float)

/**
 * Reads the ink of [text] in [typeface], from the outlines of its letters. An emoji is a picture
 * and has no outline, so at either end of the text its whole space counts as ink.
 */
internal fun inkOf(text: String, typeface: Typeface): Ink {
    val paint = measuringPaint(typeface)
    val bounds = paint.outlineOf(text)
    val width = paint.measureText(text)
    val before = text.takeWhile { it.isWhitespace() }
    val after = text.takeLastWhile { it.isWhitespace() }
    val words = text.trim()
    val startsWithPicture = words.isNotEmpty() && paint.outlineOf(firstCharacter(words)).isEmpty
    val endsWithPicture = words.isNotEmpty() && paint.outlineOf(lastCharacter(words)).isEmpty
    val left = if (startsWithPicture) paint.measureText(before) else bounds.left
    val right = if (endsWithPicture) paint.measureText(after) else width - bounds.right
    return Ink(
        left = left / MEASURED_SIZE,
        right = right / MEASURED_SIZE,
        width = width / MEASURED_SIZE,
        foot = bounds.bottom / MEASURED_SIZE
    )
}

/** The box around the letters of [text], or an empty one when none of it has an outline. */
private fun Paint.outlineOf(text: String): RectF {
    val outlines = Path()
    // Paint.getTextBounds is no use here. It rounds a large letter to a 64th of the text's size,
    // which is 2 dp on the clock.
    getTextPath(text, 0, text.length, 0f, 0f, outlines)
    return RectF().also { outlines.computeBounds(it, true) }
}

// What a person sees as one character can be several in the text, as a red heart is.
private fun firstCharacter(words: String): String {
    val characters = BreakIterator.getCharacterInstance().apply { setText(words) }
    return words.substring(0, characters.next())
}

private fun lastCharacter(words: String): String {
    val characters = BreakIterator.getCharacterInstance().apply { setText(words) }
    characters.last()
    return words.substring(characters.previous())
}

/** How far the typeface reaches above its baseline, as a share of the text's size. */
internal fun ascentOf(typeface: Typeface): Float =
    -measuringPaint(typeface).ascent() / MEASURED_SIZE

/** How high [character] stands above its baseline, as a share of the text's size. */
internal fun heightOf(character: Char, typeface: Typeface): Float =
    -measuringPaint(typeface).outlineOf(character.toString()).top / MEASURED_SIZE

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
