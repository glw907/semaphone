package io.github.glw907.semaphone.design

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.getOrNull
import org.junit.Assert.assertEquals
import org.junit.Test

/** What a screen reader says for a line on a settings page. */
class SpokenLineTest {
    @Test
    fun aChosenLineSaysSoAndOffersNoTap() = assertEquals(
        Spoken("Off", state = "Chosen", tap = null),
        spoken { speakChoice("Off", chosen = true, detail = null, note = null) }
    )

    @Test
    fun aChosenLineSaysItsDetailToo() = assertEquals(
        Spoken("For an hour", state = "Chosen, Ends 7:00", tap = null),
        spoken { speakChoice("For an hour", chosen = true, detail = "Ends 7:00", note = null) }
    )

    @Test
    fun aLineThatIsNotChosenOffersToChooseIt() = assertEquals(
        Spoken("Until morning. Alarms ring.", state = "Not chosen", tap = "choose"),
        spoken {
            speakChoice("Until morning", chosen = false, detail = null, note = "Alarms ring.")
        }
    )

    @Test
    fun aLineWithAValueSaysItAsItsState() = assertEquals(
        Spoken("Morning starts", state = "7:00", tap = null),
        spoken { speakValue("Morning starts", "7:00") }
    )

    @Test
    fun aLineThatActsSaysHowItWent() = assertEquals(
        Spoken("Send. No connection.", state = null, tap = null),
        spoken { speakAction("Send", word = null, note = "No connection.") }
    )

    @Test
    fun aLineThatActsSaysWhatItIsDoing() = assertEquals(
        Spoken("Send", state = "Sending", tap = null),
        spoken { speakAction("Send", word = "Sending", note = null) }
    )

    private data class Spoken(val text: String, val state: String?, val tap: String?)

    private fun spoken(speak: SemanticsPropertyReceiver.() -> Unit): Spoken {
        val said = SemanticsConfiguration().apply(speak)
        return Spoken(
            said[SemanticsProperties.Text].joinToString(),
            said.getOrNull(SemanticsProperties.StateDescription),
            said.getOrNull(SemanticsActions.OnClick)?.label
        )
    }
}
