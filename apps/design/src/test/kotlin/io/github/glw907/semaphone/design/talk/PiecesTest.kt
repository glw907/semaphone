package io.github.glw907.semaphone.design.talk

import org.junit.Assert.assertEquals
import org.junit.Test

class PiecesTest {
    private val lines = Lines(over = 8, under = 12, line = 10)

    @Test
    fun aTurnThatFitsIsOnePiece() =
        assertEquals(listOf(Piece(5, 55)), piecesOf(foot = 5, height = 50, place = 50, lines))

    @Test
    fun aTallerTurnIsItsLines() = assertEquals(
        listOf(Piece(-5, 17), Piece(17, 27), Piece(27, 45)),
        piecesOf(foot = -5, height = 50, place = 40, lines)
    )

    @Test
    fun aTallerPictureIsOnePiece() =
        assertEquals(listOf(Piece(0, 50)), piecesOf(foot = 0, height = 50, place = 40, null))
}
