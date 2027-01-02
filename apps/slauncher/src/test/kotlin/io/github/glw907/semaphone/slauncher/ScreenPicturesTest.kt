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
    fun quietOff() = quiet("quiet-off", previewOn.copy(on = null))

    @Test
    fun quietOn() = quiet("quiet-on", previewOn)

    @Test
    fun morning() = twoPictures("morning") { MorningScreen(STARTING_MORNING, onChoose = {}) }

    private fun quiet(name: String, state: QuietScreenState) = twoPictures(name) {
        QuietScreen(state, onChoose = {}, onOpenMorning = {})
    }
}
