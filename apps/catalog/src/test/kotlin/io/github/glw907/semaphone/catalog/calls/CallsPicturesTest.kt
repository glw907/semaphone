package io.github.glw907.semaphone.catalog.calls

import android.view.MotionEvent
import android.view.View
import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class CallsPicturesTest : PictureTest() {
    @Test
    fun ringing() = twoPictures("calls-ringing") { Ringing() }

    @Test
    fun aLongNameRings() =
        twoPictures("calls-ringing-long") { Ringing(LONG_NAME, "Calling from Work") }

    @Test
    fun aNumberRings() = twoPictures("calls-ringing-number") { RingingNumber() }

    @Test
    fun aSecondCallRings() = twoPictures("calls-ringing-second") { RingingSecond() }

    @Test
    fun ringingWithTwoChoices() = twoPictures("calls-ringing-plain") { Ringing(canText = false) }

    @Test
    fun ringingLocked() = twoPictures("calls-ringing-locked") { Ringing(locked = true) }

    @Test
    fun ringingBlack() = twoPictures("calls-ringing-black") { Ringing(black = true) }

    @Test
    fun alarm() = twoPictures("calls-alarm") { Alarm() }

    @Test
    fun anAlarmThatCannotSnooze() = twoPictures("calls-alarm-plain") { Alarm(canSnooze = false) }

    @Test
    fun talking() = twoPictures("calls-talking") { Talking() }

    @Test
    fun calling() = twoPictures("calls-talking-calling") { Talking(line = "Calling Mobile") }

    @Test
    fun linesThatCannotBeUsed() = twoPictures("calls-talking-dim") { TalkingWithoutHold() }

    @Test
    fun talkingToALongName() = twoPictures("calls-talking-long") {
        Talking(LONG_NAME, "Work, 4:12", muted = true)
    }

    @Test
    fun twoCalls() = twoPictures("calls-talking-two") { TwoCalls() }

    @Test
    fun leftOnHold() = twoPictures("calls-talking-held") { LeftOnHold() }

    @Test
    fun talkingInHeadphones() = twoPictures("calls-talking-sound") { Talking(hasHeadphones = true) }

    @Test
    fun noTones() = twoPictures("calls-tones-empty") { Tones("") }

    @Test
    fun tones() = twoPictures("calls-tones-typed") { Tones("1#") }

    @Test
    fun partwayToAnswer() = twoPictures(
        "calls-slider-partway",
        touch = {
            finger(MotionEvent.ACTION_DOWN, 205.5f, 812f)
            finger(MotionEvent.ACTION_MOVE, 205.5f + 162 * 0.55f, 812f)
        }
    ) { Slider() }

    @Test
    fun tappedOnce() = twoPictures(
        "calls-slider-tapped",
        touch = {
            finger(MotionEvent.ACTION_DOWN, 340f, 750f)
            finger(MotionEvent.ACTION_UP, 340f, 750f)
        }
    ) { Slider() }

    /** @param x and [y] are in dp from the top left of the display. */
    private fun View.finger(action: Int, x: Float, y: Float) {
        val dp = resources.displayMetrics.density
        dispatchTouchEvent(MotionEvent.obtain(0, 0, action, x * dp, y * dp, 0))
    }
}
