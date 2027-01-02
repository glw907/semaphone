package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.design.PictureTest
import io.github.glw907.semaphone.phone.QuietChoice
import io.github.glw907.semaphone.phone.STARTING_MORNING
import org.junit.Test

class ScreenPicturesTest : PictureTest() {
    @Test
    fun firstScreenInLight() = picture("first-screen-light") { FirstScreenPreview() }

    @Test
    fun firstScreenInDark() = picture("first-screen-dark") { FirstScreenNightPreview() }

    @Test
    fun moreInLight() = picture("more-light") { MorePreview() }

    /** Enough apps that the rows close up to fit the page. */
    @Test
    fun moreInDark() = picture("more-dark") { MoreLongPreview() }

    @Test
    fun quietOff() = quiet("quiet-off", on = null)

    @Test
    fun quietOn() = quiet("quiet-on", ChosenQuiet(QuietChoice.MORNING, ends = "Ends 7:00"))

    @Test
    fun morning() = twoPictures("morning") { MorningScreen(STARTING_MORNING, onChoose = {}) }

    private fun quiet(name: String, on: ChosenQuiet?) = twoPictures(name) {
        QuietScreen(
            QuietScreenState(on, morningStarts = "7:00"),
            onChoose = {},
            onOpenMorning = {}
        )
    }
}
