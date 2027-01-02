package io.github.glw907.semaphone.catalog.lists

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class ListsPicturesTest : PictureTest() {
    @Test
    fun aShortList() = twoPictures("lists-short") { ShortList() }

    @Test
    fun aLongListAtItsTop() = twoPictures("lists-long") { LongList(firstEntry = 0) }

    @Test
    fun aLongListInItsMiddle() = twoPictures("lists-long-middle") { LongList(firstEntry = 9) }

    /** It is asked to start at its last entry, as a list of choices does when that is chosen. */
    @Test
    fun aLongListAtItsEnd() = twoPictures("lists-long-end") { LongList(firstEntry = 23) }

    @Test
    fun aListOverACornerWord() = twoPictures("lists-corner-word") { WithCornerWord() }

    @Test
    fun anEmptyList() = twoPictures("lists-empty") { EmptyList() }
}
