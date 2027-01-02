package io.github.glw907.semaphone.catalog.first

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onRoot
import io.github.glw907.semaphone.design.ink.Picture

/** The page as it is now, to compare or to measure. The test needs Robolectric's own graphics. */
internal fun ComposeTestRule.drawn(): Picture {
    val view = (onRoot().fetchSemanticsNode().root as ViewRootForTest).view
    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    runOnUiThread { view.draw(Canvas(bitmap)) }
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    return Picture(pixels, bitmap.width)
}
