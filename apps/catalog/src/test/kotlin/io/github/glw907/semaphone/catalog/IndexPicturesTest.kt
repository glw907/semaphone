package io.github.glw907.semaphone.catalog

import io.github.glw907.semaphone.design.PictureTest
import org.junit.Test

class IndexPicturesTest : PictureTest() {
    @Test
    fun indexInLight() = picture("index-light") { IndexPreview() }

    @Test
    fun indexInDarkAndLarger() = picture("index-dark-larger") { IndexNightPreview() }

    @Test
    fun lookInLight() = picture("look-light") { LookPreview() }

    @Test
    fun lookInDarkAndLarger() = picture("look-dark-larger") { LookNightPreview() }
}
