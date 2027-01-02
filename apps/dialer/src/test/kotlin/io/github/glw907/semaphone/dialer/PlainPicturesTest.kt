package io.github.glw907.semaphone.dialer

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class PlainPicturesTest : PictureTest() {
    @Test
    fun aCallRings() = picture("plain-ringing-light") { PlainRingingPreview() }

    @Test
    fun aSecondCallRings() = picture("plain-two-calls-dark-larger") { PlainTwoCallsNightPreview() }
}
