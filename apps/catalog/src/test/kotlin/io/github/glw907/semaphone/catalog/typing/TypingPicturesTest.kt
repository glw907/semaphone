package io.github.glw907.semaphone.catalog.typing

import androidx.compose.ui.unit.dp
import io.github.glw907.semaphone.design.PictureTest
import io.github.glw907.semaphone.design.typing.LeaveQuestionPage
import org.junit.Test

class TypingPicturesTest : PictureTest() {
    @Test
    fun lines() = twoPictures("typing-lines") { Lines() }

    @Test
    fun nothingTyped() = twoPictures("typing-empty", keyboard = 314.dp) { CityTyping() }

    @Test
    fun aName() = twoPictures("typing-name", keyboard = 314.dp) {
        NameTyping("Elizabeth Montgomery")
    }

    @Test
    fun waiting() = twoPictures("typing-waiting", keyboard = 314.dp) { ReportTyping() }

    @Test
    fun theWholeList() = twoPictures("typing-find-all") { Finding("") }

    @Test
    fun aFewFound() = twoPictures("typing-find-few", keyboard = 314.dp) { Finding("el") }

    @Test
    fun nobodyFound() = twoPictures("typing-find-none", keyboard = 314.dp) { Finding("quent") }

    @Test
    fun theQuestion() = twoPictures("typing-leave") {
        LeaveQuestionPage(onLeave = {}, onCancel = {})
    }
}
