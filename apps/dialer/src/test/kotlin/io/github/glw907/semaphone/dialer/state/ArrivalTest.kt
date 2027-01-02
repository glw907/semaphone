package io.github.glw907.semaphone.dialer.state

import android.app.KeyguardManager
import android.os.PowerManager
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ArrivalTest {
    private val app = RuntimeEnvironment.getApplication()

    private fun found(screenOn: Boolean, lock: Boolean): Arrival {
        shadowOf(app.getSystemService(PowerManager::class.java)).turnScreenOn(screenOn)
        shadowOf(app.getSystemService(KeyguardManager::class.java)).setKeyguardLocked(lock)
        return arrival(app)
    }

    @Test
    fun itReadsTheScreenAndTheLock() {
        for (screenOn in listOf(true, false)) {
            for (lock in listOf(true, false)) {
                assertEquals(Arrival(!screenOn, lock), found(screenOn, lock))
            }
        }
    }
}
