package io.github.glw907.semaphone.design.lines

import org.junit.Assert.assertEquals
import org.junit.Test

class SmallWordsTest {
    /** The words with no more than [most] characters, the space between them included. */
    private fun short(first: String?, last: String?, most: Int): SmallWords =
        shortened(SmallWords(first, last)) {
            listOfNotNull(it.first, it.last).joinToString(" ").length <= most
        }

    @Test
    fun wordsThatFitStay() = assertEquals(
        SmallWords("Missed twice,", "last today at 2:10 PM"),
        short("Missed twice,", "last today at 2:10 PM", most = 35)
    )

    @Test
    fun lastLeavesFirst() = assertEquals(
        SmallWords("Missed twice,", "today at 2:10 PM"),
        short("Missed twice,", "last today at 2:10 PM", most = 30)
    )

    @Test
    fun theDayOfTheWeekLeavesADate() {
        assertEquals(
            SmallWords("January 20", "at 6:30 PM"),
            short("Wednesday, January 20", "at 6:30 PM", most = 29)
        )
        assertEquals(
            SmallWords("You called", "December 26"),
            short("You called", "Saturday, December 26", most = 29)
        )
    }

    @Test
    fun aDayWithNoDateStays() = assertEquals(
        SmallWords("On,", "Monday, Tuesday..."),
        short("On,", "Monday, Tuesday, Wednesday, Friday", most = 24)
    )

    @Test
    fun theEndIsCutWhenThatIsNotEnough() = assertEquals(
        SmallWords("Called you", "today at..."),
        short("Called you", "today at 2:10 PM", most = 22)
    )

    @Test
    fun wordsTooLongAloneAreCut() = assertEquals(
        SmallWords("The far side...", null),
        short("The far side of the lake", "today", most = 16)
    )

    @Test
    fun aTimeWithNoRoomLeaves() =
        assertEquals(SmallWords("The far side", null), short("The far side", "today", most = 13))

    @Test
    fun wordsLeftAloneLoseTheirComma() =
        assertEquals(SmallWords("The far side", null), short("The far side,", "today", most = 13))

    @Test
    fun aTimeAloneIsShortenedToo() =
        assertEquals(SmallWords(null, "December 26"), short(null, "Saturday, December 26", 12))
}
