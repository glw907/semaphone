package io.github.glw907.semaphone.catalog.choices

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class ChoicesPicturesTest : PictureTest() {
    @Test
    fun slidersAndValues() = twoPictures("choices-sound") { Sound() }

    @Test
    fun signalBars() = twoPictures("choices-wifi") { WiFi() }

    @Test
    fun linesThatCantBeUsed() = twoPictures("choices-call") { DuringACall() }

    @Test
    fun doneWaitingAndFailed() = twoPictures("choices-text") { ThisText() }

    @Test
    fun oneOfSeveral() = twoPictures("choices-quiet") { Quiet() }

    @Test
    fun aFormThatScrolls() = twoPictures("choices-event") { NewEvent() }
}
