package io.github.glw907.semaphone.catalog.first

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class FirstPicturesTest : PictureTest() {
    @Test
    fun theFirstScreen() = twoPictures("first-screen") { First() }

    @Test
    fun aReminder() = twoPictures("first-reminder") { Reminder() }

    @Test
    fun aReminderThatIsTooLong() = twoPictures("first-long-reminder") { LongReminder() }

    @Test
    fun awayFromACall() = twoPictures("first-call") { AwayFromACall() }

    @Test
    fun aTimer() = twoPictures("first-timer") { Timer() }

    @Test
    fun quiet() = twoPictures("first-quiet") { Quiet() }

    @Test
    fun theTimeInAnotherCity() = twoPictures("first-city") { CityTime() }

    @Test
    fun aLowBattery() = twoPictures("first-low-battery") { LowBattery() }

    @Test
    fun more() = twoPictures("first-more") { More(tenApps) }

    @Test
    fun moreWithTwelveApps() = twoPictures("first-more-twelve") { More(twelveApps) }

    @Test
    fun moreWithALongerList() = twoPictures("first-more-longer") { More(fifteenApps) }
}
