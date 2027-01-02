package io.github.glw907.semaphone.report

import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class ScreenPicturesTest : PictureTest() {
    private fun twoPictures(name: String, state: ReportState) =
        twoPictures(name, keyboard = 314.dp) { ReportScreen(state, onType = {}, onSend = {}) }

    @Test
    fun nothingTyped() = twoPictures("report-empty", ReportState())

    @Test
    fun typed() = twoPictures("report-typed", ReportState(WORDS))

    @Test
    fun sending() = twoPictures("report-sending", ReportState(WORDS, sending = true))

    @Test
    fun notSent() = twoPictures(
        "report-not-sent",
        ReportState(WORDS, note = Outcome.NeedsLaptop.said, failed = true)
    )

    @Test
    fun sent() = twoPictures("report-sent", ReportState(note = Outcome.Sent.said))
}

private const val WORDS = "The alarm was quiet"
