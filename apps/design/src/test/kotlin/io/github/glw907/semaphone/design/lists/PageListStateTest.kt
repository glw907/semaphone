package io.github.glw907.semaphone.design.lists

import org.junit.Assert.assertEquals
import org.junit.Test

class PageListStateTest {
    private fun places(firstTop: Int, vararg heights: Int): List<EntryPlace> {
        var top = firstTop
        return heights.mapIndexed { index, height ->
            EntryPlace(index, top, height).also { top += height }
        }
    }

    @Test
    fun anEntryCutAtTheFootIsNotWhole() = assertEquals(
        WholeEntries(first = 0, last = 1, foot = 120),
        wholeEntries(places(0, 60, 60, 60), height = 170)
    )

    @Test
    fun anEntryThatEndsAtTheFootIsWhole() = assertEquals(
        WholeEntries(first = 0, last = 2, foot = 180),
        wholeEntries(places(0, 60, 60, 60), height = 180)
    )

    @Test
    fun anEntryCutAtTheTopIsNotWhole() = assertEquals(
        WholeEntries(first = 1, last = 1, foot = 100),
        wholeEntries(places(-20, 60, 60, 60), height = 150)
    )

    @Test
    fun anEmptyListHasNoWholeEntry() {
        assertEquals(WholeEntries.None, wholeEntries(emptyList(), height = 150))
        assertEquals(false, 0 in WholeEntries.None)
    }

    private fun room(height: Int, vararg heights: Int): Int? =
        EntryHeights().apply { learn(places(0, *heights), heights.size) }.roomAfterLast(height)

    @Test
    fun theRoomAfterTheLastEntryIsWhatItsLastWholeEntriesLeave() {
        assertEquals(20, room(height = 140, 60, 60, 60))
        assertEquals(44, room(height = 200, 60, 96, 60))
        assertEquals(0, room(height = 120, 60, 60, 60))
    }

    @Test
    fun anEntryTallerThanTheListLeavesNoRoom() = assertEquals(0, room(height = 200, 60, 300))

    @Test
    fun theRoomIsUnknownUntilTheLastEntriesAreLaidOut() {
        val heights = EntryHeights()
        assertEquals("before the list is laid out", null, heights.roomAfterLast(height = 150))
        heights.learn(places(0, 60, 60), total = 4)
        assertEquals(null, heights.roomAfterLast(height = 150))
        heights.learn(listOf(EntryPlace(3, 0, 96)), total = 4)
        assertEquals(null, heights.roomAfterLast(height = 150))
        heights.learn(listOf(EntryPlace(2, 0, 60)), total = 4)
        assertEquals(54, heights.roomAfterLast(height = 150))
    }

    @Test
    fun heightsAreForgottenWhenTheEntriesChange() {
        val heights = EntryHeights()
        heights.learn(places(0, 60, 60, 60), total = 3)
        heights.learn(listOf(EntryPlace(1, 0, 60)), total = 2)
        assertEquals("one was taken away", null, heights.roomAfterLast(height = 110))
        heights.learn(places(0, 60, 60), total = 2)
        heights.learn(listOf(EntryPlace(1, 0, 72)), total = 2)
        assertEquals("the text is larger", null, heights.roomAfterLast(height = 110))
    }
}
