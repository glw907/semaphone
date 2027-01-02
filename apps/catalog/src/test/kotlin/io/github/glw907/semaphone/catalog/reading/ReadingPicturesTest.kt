package io.github.glw907.semaphone.catalog.reading

import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class ReadingPicturesTest : PictureTest() {
    @Test
    fun shortText() = twoPictures("reading-text-short") { ShortText() }

    @Test
    fun longText() = twoPictures("reading-text-long") { LongText() }

    @Test
    fun writing() = twoPictures("reading-writing", keyboard = 314.dp) { Writing() }

    @Test
    fun manyPictures() = twoPictures("reading-pictures-many") { Pictures(count = 30) }

    @Test
    fun aFewPictures() = twoPictures("reading-pictures-few") { Pictures(count = 4) }

    @Test
    fun onePicture() = twoPictures("reading-picture") { OnePicture() }
}
