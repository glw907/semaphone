package io.github.glw907.semaphone.catalog.tokens

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class TokensPicturesTest : PictureTest() {
    @Test
    fun textColors() = twoPictures("tokens-text-colors") { TextColors() }

    @Test
    fun textSizes() = twoPictures("tokens-text-sizes") { TextSizes() }
}
