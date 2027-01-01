package io.github.glw907.semaphone.report

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class ScreenPicturesTest : PictureTest() {
    @Test
    fun reportInLight() = picture("report-light") { ReportPreview() }

    @Test
    fun reportInDark() = picture("report-dark") { ReportNightPreview() }
}
