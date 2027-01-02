package io.github.glw907.semaphone.catalog.ink

import io.github.glw907.semaphone.design.PictureTest
import io.github.glw907.semaphone.design.ink.PlacedInk
import org.junit.Test

class InkPicturesTest : PictureTest() {
    @Test
    fun clock() = twoPictures("ink-clock") { Clocks() }

    @Test
    fun changingDigits() = twoPictures("ink-changing-digits") { ChangingDigits() }

    @Test
    fun edges() = twoPictures("ink-edges") { Edges() }

    @Test
    fun placed() = twoPictures("ink-placed") { PlacedInk() }
}
