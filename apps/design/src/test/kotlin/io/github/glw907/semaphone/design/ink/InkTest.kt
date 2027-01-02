package io.github.glw907.semaphone.design.ink

import android.graphics.Typeface
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** An emoji has no outline to read, so each of these once counted it as blank space. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class InkTest {
    private val party = "\uD83C\uDF89"
    private val heart = "\u2764\uFE0F"

    private fun ink(text: String) = inkOf(text, Typeface.DEFAULT)

    @Test
    fun anEmojiAloneIsAllInk() {
        val ink = ink(party)
        assertEquals(0f, ink.left, 0f)
        assertEquals(0f, ink.right, 0f)
    }

    @Test
    fun anEmojiAtTheEndIsInk() {
        for (name in listOf("Mom $heart", "Al $party$party$party")) {
            val ink = ink(name)
            assertEquals(name, 0f, ink.right, 0f)
            assertEquals(name, ink(name.take(1)).left, ink.left, 0.001f)
        }
    }

    @Test
    fun anEmojiAtTheStartIsInk() {
        val ink = ink("$party Al")
        assertEquals(0f, ink.left, 0f)
        assertEquals(ink("l").right, ink.right, 0.001f)
    }

    @Test
    fun spacesAroundAnEmojiStayBlank() {
        val space = ink(" $party").width - ink(party).width
        assertEquals(space, ink(" $party").left, 0.001f)
        assertEquals(space, ink("$party ").right, 0.001f)
    }
}
