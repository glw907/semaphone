package io.github.glw907.semaphone.design

import androidx.compose.runtime.Composable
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
        captureRoboImage("src/test/snapshots/$name.png", content = preview)
}
