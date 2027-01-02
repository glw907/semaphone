package io.github.glw907.semaphone.catalog.month

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class MonthPicturesTest : PictureTest() {
    @Test
    fun today() = twoPictures("month-today") { TodayOnly() }

    @Test
    fun chosen() = twoPictures("month-chosen") { ChosenDay() }

    @Test
    fun next() = twoPictures("month-next") { NextMonth() }

    @Test
    fun todayChosen() = twoPictures("month-today-chosen") { TodayChosen() }
}
