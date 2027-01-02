package io.github.glw907.semaphone.catalog.lines

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class LinesPicturesTest : PictureTest() {
    @Test
    fun callsWithATimeInTwoTones() = twoPictures("lines-calls") { Calls() }

    @Test
    fun alarmsInWisteria() = twoPictures("lines-alarms") { Alarms() }

    @Test
    fun messagesNewAndRead() = twoPictures("lines-messages") { Messages() }

    @Test
    fun oneFactAndTwo() = twoPictures("lines-facts") { Facts() }

    @Test
    fun namesThatWrapAndBreak() = twoPictures("lines-long-names") { LongNames() }

    @Test
    fun wordsAndTimesThatShorten() = twoPictures("lines-long-words") { LongWords() }
}
