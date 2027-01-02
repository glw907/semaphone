package io.github.glw907.semaphone.dialer.placing

import android.app.Application
import android.provider.Settings
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ChosenLineTest {
    private val context: Application = RuntimeEnvironment.getApplication()

    @Test
    fun theSetupFilesLineIsRead() {
        assertEquals(null, chosenLine(context))
        for ((text, line) in listOf("2" to 2, "1" to 1, "" to null, "two" to null)) {
            Settings.Secure.putString(context.contentResolver, "semaphone_call_line", text)
            assertEquals(text, line, chosenLine(context))
        }
    }
}
