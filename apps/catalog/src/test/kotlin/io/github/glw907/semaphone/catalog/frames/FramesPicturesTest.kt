package io.github.glw907.semaphone.catalog.frames

import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class FramesPicturesTest : PictureTest() {
    @Test
    fun wordsToRead() = twoPictures("frames-words") { Reading() }

    @Test
    fun aTitleThatOpens() = twoPictures("frames-title-that-opens") { TitleThatOpens() }

    @Test
    fun progress() = twoPictures("frames-progress") { Progress() }

    @Test
    fun aShortQuestion() = twoPictures("frames-short-question") { ShortQuestion() }

    @Test
    fun aQuestionWithWords() = twoPictures("frames-question-with-words") { QuestionWithWords() }

    @Test
    fun aTitleOfTwoLines() = twoPictures("frames-two-line-title") { TwoLineTitle() }

    @Test
    fun aTitleCutShort() = twoPictures("frames-title-cut-short") { TitleCutShort() }

    /** The drawings have the keyboard's top at 600. */
    @Test
    fun cornerWordsAboveTheKeyboard() = twoPictures("frames-keyboard", keyboard = 314.dp) {
        ShortQuestion()
    }
}
