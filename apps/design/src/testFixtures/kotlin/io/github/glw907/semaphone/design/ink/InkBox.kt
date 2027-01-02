package io.github.glw907.semaphone.design.ink

import android.graphics.BitmapFactory
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/** The sharpness that `PictureTest` draws at, in pixels to a dp. */
const val PICTURE_DENSITY = 420f / 160

/** A picture's [pixels], row by row, each as an ARGB color. The top left one is background. */
class Picture(val pixels: IntArray, val columns: Int) {
    val width: Dp get() = (columns / PICTURE_DENSITY).dp
}

/** Reads a picture that `PictureTest` saved. Only a test under Robolectric can call it. */
fun savedPicture(name: String): Picture {
    val file = File("src/test/snapshots/$name.png")
    val bitmap =
        checkNotNull(BitmapFactory.decodeFile(file.path)) { "No picture at ${file.absolutePath}" }
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    return Picture(pixels, bitmap.width)
}

/**
 * The edges of the ink in some [rows] of a picture, from its top left corner. They are right to one
 * pixel, which is 0.38 dp.
 *
 * @param columns the part of each row to read, such as the place of one digit.
 */
fun inkBox(
    picture: Picture,
    rows: ClosedRange<Dp>,
    columns: ClosedRange<Dp> = 0.dp..picture.width
): DpRect {
    val background = picture.pixels[0]
    val across = pixels(columns, picture.columns)
    val down = pixels(rows, picture.pixels.size / picture.columns)
    val strengths =
        down.associateWith { y ->
            across.associateWith { x ->
                difference(picture.pixels[y * picture.columns + x], background)
            }
        }
    val strongest = strengths.values.maxOf { it.values.max() }
    check(strongest > 0) { "No ink in rows $rows and columns $columns" }
    // A letter's edge fades over a pixel. What is half as strong as the letter itself is ink.
    val ink = strengths.mapValues { (_, row) -> row.filterValues { it * 2 >= strongest }.keys }
    val inked = ink.filterValues { it.isNotEmpty() }
    return DpRect(
        left = (inked.values.minOf { it.min() } / PICTURE_DENSITY).dp,
        top = (inked.keys.min() / PICTURE_DENSITY).dp,
        right = ((inked.values.maxOf { it.max() } + 1) / PICTURE_DENSITY).dp,
        bottom = ((inked.keys.max() + 1) / PICTURE_DENSITY).dp
    )
}

/** The whole pixels of [range], of the [count] there are. */
private fun pixels(range: ClosedRange<Dp>, count: Int): IntRange {
    val first = (range.start.value * PICTURE_DENSITY).roundToInt()
    val end = floor(range.endInclusive.value * PICTURE_DENSITY).toInt()
    return first.coerceAtLeast(0) until end.coerceAtMost(count)
}

/** How far apart two colors are, summed over red, green, and blue. */
private fun difference(one: Int, other: Int): Int = listOf(16, 8, 0).sumOf { shift ->
    abs((one shr shift and 0xFF) - (other shr shift and 0xFF))
}
