package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class ScreenPicturesTest : PictureTest() {
    @Test
    fun firstScreenInLight() = picture("first-screen-light") { FirstScreenPreview() }

    @Test
    fun firstScreenInDark() = picture("first-screen-dark") { FirstScreenNightPreview() }

    @Test
    fun moreInLight() = picture("more-light") { MorePreview() }

    /** Enough apps that the rows close up to fit the page. */
    @Test
    fun moreInDark() = picture("more-dark") { MoreLongPreview() }

    @Test
    fun quietInLight() = picture("quiet-light") { QuietOnPreview() }

    @Test
    fun quietInDark() = picture("quiet-dark") { QuietNightPreview() }

    @Test
    fun morningInLight() = picture("morning-light") { MorningPreview() }

    @Test
    fun morningInDark() = picture("morning-dark") { MorningNightPreview() }
}
