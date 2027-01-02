package io.github.glw907.semaphone.design.lines

import io.github.glw907.semaphone.design.frames.cutAtWord

/** The words on the last line of an entry, in the order they are read. */
internal data class SmallWords(val first: String?, val last: String?)

/**
 * These words, or as many of them as [fits] says yes to. By "Larger text" in the design rules, the
 * words that are needed least leave first: "last" from "last today at 2:10 PM", then the day of the
 * week from "Wednesday, January 20". When that isn't enough, the end is cut at a whole word.
 */
internal fun shortened(words: SmallWords, fits: (SmallWords) -> Boolean): SmallWords {
    if (fits(words)) return words
    val noLast = words.copy(last = words.last?.removePrefix("last "))
    val noDay = SmallWords(noLast.first?.withoutDay(), noLast.last?.withoutDay())
    return listOf(noLast, noDay).firstOrNull(fits) ?: cutShort(noDay, fits)
}

/** The [words] cut at the end, where those that are needed least stand. */
private fun cutShort(words: SmallWords, fits: (SmallWords) -> Boolean): SmallWords {
    val (first, last) = words
    // With nothing after it, a comma would hang.
    val alone = SmallWords(first?.removeSuffix(","), null)
    return when {
        last != null && fits(words.copy(last = "...")) ->
            words.copy(last = cutAtWord(last, last.length) { fits(words.copy(last = it)) })

        first == null || fits(alone) -> alone

        else -> SmallWords(cutAtWord(first, first.length) { fits(SmallWords(it, null)) }, null)
    }
}

private fun String.withoutDay() = replace(DayBeforeDate, "")

private val DayBeforeDate =
    Regex(
        "\\b(Sun|Mon|Tues|Wednes|Thurs|Fri|Satur)day, " +
            "(?=(January|February|March|April|May|June|July|August|September|October|November|" +
            "December) \\d)"
    )
