package io.github.glw907.semaphone.design.reading

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint

/**
 * A picture to show, already read from wherever it is kept.
 *
 * ```
 * Picture(image, spoken = "Photo, Sunday at 2:10 PM")
 * ```
 *
 * @property spoken what a screen reader says for it. A photo is read by its date.
 */
@Immutable
data class Picture(val image: ImageBitmap, val spoken: String)

/**
 * A made-up picture for the catalog, a preview, or a test. It is one plain color, three wide to
 * four high.
 *
 * ```
 * PicturesPage("Photos", List(30) { samplePicture(it) }, onOpen = {})
 * ```
 *
 * @param shade picks the color, and the minute it was taken. The twelve colors repeat.
 */
fun samplePicture(shade: Int): Picture {
    val image = ImageBitmap(width = 3, height = 4)
    val paint = Paint().apply { color = Shades[shade.mod(Shades.size)] }
    Canvas(image).drawRect(0f, 0f, image.width.toFloat(), image.height.toFloat(), paint)
    val minute = (10 + shade).mod(60).toString().padStart(2, '0')
    return Picture(image, "Photo, Sunday at 2:$minute PM")
}

/** The colors that stand for photos in the drawings. */
private val Shades =
    listOf(
        Color(0xFF8B9AA0),
        Color(0xFFB49A7C),
        Color(0xFF6F7F6A),
        Color(0xFFA98F8A),
        Color(0xFF5F6B78),
        Color(0xFFC0AB8B),
        Color(0xFF7D8A72),
        Color(0xFF94858F),
        Color(0xFFA7A08F),
        Color(0xFF6D7480),
        Color(0xFFB08E78),
        Color(0xFF88938C)
    )
