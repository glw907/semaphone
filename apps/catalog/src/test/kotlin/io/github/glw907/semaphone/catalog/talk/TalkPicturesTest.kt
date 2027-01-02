package io.github.glw907.semaphone.catalog.talk

import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class TalkPicturesTest : PictureTest() {
    @Test
    fun twoPeople() = twoPictures("talk-two-people") { TwoPeople() }

    @Test
    fun aGroup() = twoPictures("talk-group") { Group() }

    @Test
    fun aPictureAndATextNotSent() = twoPictures("talk-not-sent") { PictureAndNotSent() }

    @Test
    fun aMessage() = twoPictures("talk-typing", keyboard = 314.dp) { Typing() }

    @Test
    fun aLongerMessage() = twoPictures("talk-long-message", keyboard = 314.dp) { LongMessage() }

    @Test
    fun aShortTalk() = twoPictures("talk-short") { ShortTalk() }
}
