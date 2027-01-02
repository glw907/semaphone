package io.github.glw907.semaphone.catalog

import io.github.glw907.semaphone.catalog.calls.callsPages
import io.github.glw907.semaphone.catalog.choices.choicesPages
import io.github.glw907.semaphone.catalog.first.firstPages
import io.github.glw907.semaphone.catalog.frames.framesPages
import io.github.glw907.semaphone.catalog.ink.inkPages
import io.github.glw907.semaphone.catalog.keys.keysPages
import io.github.glw907.semaphone.catalog.lines.linesPages
import io.github.glw907.semaphone.catalog.lists.listsPages
import io.github.glw907.semaphone.catalog.month.monthPages
import io.github.glw907.semaphone.catalog.reading.readingPages
import io.github.glw907.semaphone.catalog.stack.stackPages
import io.github.glw907.semaphone.catalog.talk.talkPages
import io.github.glw907.semaphone.catalog.tokens.tokensPages
import io.github.glw907.semaphone.catalog.typing.typingPages

/**
 * The groups of parts, in the order the index lists them. Each group is a folder here and in
 * `design`, and its pages are in the folder's `Pages.kt`.
 */
enum class Group(val title: String, val pages: List<CatalogPage>) {
    Tokens("Tokens", tokensPages),
    Stack("Stack", stackPages),
    Ink("Ink", inkPages),
    Frames("Frames", framesPages),
    Lists("Lists", listsPages),
    Lines("Lines", linesPages),
    Choices("Choices", choicesPages),
    Keys("Keys", keysPages),
    Calls("Calls", callsPages),
    Month("Month", monthPages),
    Typing("Typing", typingPages),
    Talk("Talk", talkPages),
    Reading("Reading", readingPages),
    First("First", firstPages)
}
