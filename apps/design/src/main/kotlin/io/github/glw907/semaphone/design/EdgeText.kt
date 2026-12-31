package io.github.glw907.semaphone.design

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.resolveAsTypeface
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.offset

/**
 * One line of text whose first letter's visible edge sits at the left of its place. A typeface
 * leaves a different space before a "W" than before a "B", so names set plainly don't line up.
 * Text too long for the width ends in an ellipsis.
 */
@Composable
fun EdgeText(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    BasicText(
        text,
        modifier.trimStart(spaceBefore(text, style)),
        style = style.copy(color = color),
        overflow = TextOverflow.Ellipsis,
        maxLines = 1
    )
}

/** The empty space the typeface leaves before the first letter of [text]. */
@Composable
internal fun spaceBefore(text: String, style: TextStyle): Dp {
    val typeface by LocalFontFamilyResolver.current.resolveAsTypeface(
        style.fontFamily,
        style.fontWeight ?: FontWeight.Normal
    )
    val share = remember(text, typeface) { spaceBefore(text, typeface) }
    return with(LocalDensity.current) { (style.fontSize * share).toDp() }
}

/** Cuts empty [space] off the start, so that what follows the text sits closer by as much. */
internal fun Modifier.trimStart(space: Dp) = layout { measurable, constraints ->
    val trimmed = space.roundToPx()
    val content = measurable.measure(constraints.offset(horizontal = trimmed))
    layout(content.width - trimmed, content.height) { content.place(-trimmed, 0) }
}

/** The same space as a share of the text's size, so that one reading serves every size. */
private fun spaceBefore(text: String, typeface: Typeface): Float {
    if (text.isEmpty()) return 0f
    val paint = Paint()
    paint.typeface = typeface
    paint.textSize = MEASURED_SIZE
    val bounds = Rect()
    paint.getTextBounds(text, 0, Character.charCount(text.codePointAt(0)), bounds)
    return bounds.left / MEASURED_SIZE
}

/** Large, because Android rounds the edge of a letter to a whole pixel. */
private const val MEASURED_SIZE = 1000f
