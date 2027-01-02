package io.github.glw907.semaphone.design

import android.os.Looper
import android.view.View
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RoborazziComposeCaptureOption
import com.github.takahirom.roborazzi.RoborazziComposeOptions
import com.github.takahirom.roborazzi.captureRoboImage
import java.time.Duration
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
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
    /**
     * @param touch touches the page before it is saved, for a state that only a finger makes.
     * @param preview sets light or dark itself, through [PreviewPage].
     */
    protected fun picture(
        name: String,
        touch: (View.() -> Unit)? = null,
        preview: @Composable () -> Unit
    ) {
        if (touch == null) {
            captureRoboImage("$name.png", content = preview)
            return
        }
        lateinit var view: View
        captureRoboImage(
            "$name.png",
            roborazziComposeOptions =
                RoborazziComposeOptions { addOption(BeforeCapture { touchPage(view, touch) }) }
        ) {
            val current = LocalView.current
            SideEffect { view = current }
            preview()
        }
    }

    /**
     * Two pictures of one page, `name-light` at the normal size and `name-dark-larger` at the
     * larger one. Between them they show both sets of colors and both of sizes.
     *
     * @param name the group and the page, such as `lines-alarms`.
     * @param keyboard the height to leave empty for the keyboard, on a page that is typed on.
     * @param touch touches the page before it is saved, for a state that only a finger makes.
     */
    protected fun twoPictures(
        name: String,
        keyboard: Dp = 0.dp,
        touch: (View.() -> Unit)? = null,
        page: @Composable BoxScope.() -> Unit
    ) {
        picture("$name-light", touch) {
            PreviewPage(dark = false, keyboard = keyboard, content = page)
        }
        picture("$name-dark-larger", touch) {
            PreviewPage(dark = true, larger = true, keyboard = keyboard, content = page)
        }
    }

    /** Roborazzi saves a page before its first frame, when a touch would find nothing. */
    private fun touchPage(view: View, touch: View.() -> Unit) {
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(ToLayOut)
        view.touch()
        looper.idleFor(ToSettle)
        // A coroutine's delay, such as the tint's, waits on the real clock and not on this one.
        Thread.sleep(ToSettle.toMillis())
        looper.idleFor(ToSettle)
    }

    private class BeforeCapture(private val act: () -> Unit) : RoborazziComposeCaptureOption {
        override fun beforeCapture() = act()

        override fun afterCapture() = Unit
    }

    private companion object {
        val ToLayOut: Duration = Duration.ofMillis(100)

        /** Longer than any change the parts make, which [Times] holds. */
        val ToSettle: Duration = Duration.ofMillis(400)
    }
}
