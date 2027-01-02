package io.github.glw907.semaphone.slauncher

import android.os.Looper
import org.junit.rules.ExternalResource
import org.robolectric.Shadows.shadowOf

/**
 * Runs what a test left on the main thread. A test that holds Compose's clock can leave a frame
 * waiting there, and then no later test's page draws past its first frame. It goes outside the
 * Compose rule, so that it runs once that rule is done.
 */
class LeavesNothingWaiting : ExternalResource() {
    override fun after() = shadowOf(Looper.getMainLooper()).idle()
}
