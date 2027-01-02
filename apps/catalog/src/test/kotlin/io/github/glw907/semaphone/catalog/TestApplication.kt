package io.github.glw907.semaphone.catalog

import android.app.Application
import android.os.Looper
import java.lang.reflect.Method
import org.robolectric.Shadows.shadowOf
import org.robolectric.TestLifecycleApplication

/**
 * Runs what Compose leaves waiting when a test's page closes. `robolectric.properties` gives it to
 * every test here. Robolectric throws waiting work away after each test, and Compose goes on
 * waiting for it, so no page that a later class opens would change after its first frame.
 */
class TestApplication :
    Application(),
    TestLifecycleApplication {
    override fun beforeTest(method: Method) = Unit

    override fun prepareTest(test: Any) = Unit

    override fun afterTest(method: Method) = shadowOf(Looper.getMainLooper()).idle()
}
