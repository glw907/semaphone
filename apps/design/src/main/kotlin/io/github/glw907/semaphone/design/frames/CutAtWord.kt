package io.github.glw907.semaphone.design.frames

/**
 * As many of the first whole words of [text] as [fits] says yes to, with three dots after them.
 * When not even one word fits, it cuts that word, and when nothing does, only the dots are left.
 *
 * @param last the last place to try cutting at. It can be past the end of the text.
 */
internal fun cutAtWord(text: String, last: Int, fits: (String) -> Boolean): String {
    // An emoji is two characters, and is never cut between them.
    val ends = (0..last.coerceAtMost(text.lastIndex)).filterNot { text[it].isLowSurrogate() }
    val longestFirst = ends.reversed()
    return (longestFirst.filter { text[it].isWhitespace() } + longestFirst)
        .asSequence()
        .map { end -> text.take(end).trimEnd { it.isWhitespace() || it in ",.;:" } + "..." }
        .firstOrNull(fits) ?: "..."
}
