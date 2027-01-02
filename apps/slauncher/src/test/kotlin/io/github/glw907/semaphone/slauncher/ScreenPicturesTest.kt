package io.github.glw907.semaphone.slauncher

import androidx.compose.runtime.Composable
import io.github.glw907.semaphone.design.PictureTest
import io.github.glw907.semaphone.design.first.FirstLook
import io.github.glw907.semaphone.design.first.HomePages
import io.github.glw907.semaphone.phone.QuietChoice
import io.github.glw907.semaphone.phone.STARTING_MORNING
import org.junit.Test

class ScreenPicturesTest : PictureTest() {
    @Test
    fun firstScreen() = twoPictures("first-screen") { Home(previewLook) }

    @Test
    fun firstScreenInQuiet() = twoPictures("first-screen-quiet") { Home(previewQuietLook) }

    /** LineageOS doesn't always know how full the battery is. */
    @Test
    fun firstScreenWithNoBattery() =
        twoPictures("first-screen-no-battery") { Home(previewLook.copy(battery = null)) }

    @Test
    fun more() = twoPictures("more") { OpenMore(previewApps) }

    @Test
    fun moreWithMoreThanFit() = twoPictures("more-longer") { OpenMore(previewLongApps) }

    @Test
    fun quietOff() = quiet("quiet-off", previewOn.copy(on = null))

    @Test
    fun quietOn() = quiet("quiet-on", previewOn)

    @Test
    fun morning() = twoPictures("morning") { MorningScreen(STARTING_MORNING, onChoose = {}) }

    private fun quiet(name: String, state: QuietScreenState) = twoPictures(name) {
        QuietScreen(state, onChoose = {}, onOpenMorning = {})
    }

    @Composable
    private fun Home(look: FirstLook) = HomePages(look, previewApps, onOpen = {})
}
