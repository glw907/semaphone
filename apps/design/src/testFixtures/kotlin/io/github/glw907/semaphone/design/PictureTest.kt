package io.github.glw907.semaphone.design

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A test that compares screens with saved pictures, at the size and sharpness of a Pixel 8a. Each
 * app's pictures are in its `src/test/snapshots`. It compares them only under
 * `verifyRoborazziDebug`. `recordRoborazziDebug` saves them again, and a plain test run does
 * neither.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [37], qualifiers = "w411dp-h914dp-420dpi")
abstract class PictureTest {
    /** @param preview sets light or dark itself, through [PreviewPage]. */
    protected fun picture(name: String, preview: @Composable () -> Unit) =
        captureRoboImage("$name.png", content = preview)

    /**
     * Two pictures of one page, `name-light` at the normal size and `name-dark-larger` at the
     * larger one. Between them they show both sets of colors and both of sizes.
     *
     * @param name the group and the page, such as `lines-alarms`.
     * @param keyboard the height to leave empty for the keyboard, on a page that is typed on.
     */
    protected fun twoPictures(
        name: String,
        keyboard: Dp = 0.dp,
        page: @Composable BoxScope.() -> Unit
    ) {
        picture("$name-light") { PreviewPage(dark = false, keyboard = keyboard, content = page) }
        picture("$name-dark-larger") {
            PreviewPage(dark = true, larger = true, keyboard = keyboard, content = page)
        }
    }
}
