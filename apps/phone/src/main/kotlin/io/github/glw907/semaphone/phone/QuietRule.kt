package io.github.glw907.semaphone.phone

import java.time.Instant

/** The rule's name, which the laptop tool's `check` also looks for. */
internal const val QUIET_NAME = "Quiet"

/** The two ways to turn Quiet on. [word] stands for the choice in the rule's address. */
enum class QuietChoice(internal val word: String) {
    HOUR("hour"),
    MORNING("morning")
}

sealed interface QuietState {
    data object Off : QuietState

    /** [until] can be in the past, when nothing has ended Quiet yet. */
    data class On(val choice: QuietChoice, val until: Instant) : QuietState
}

/** The kinds of sound that Quiet decides about. */
enum class Sound { STARRED_CALLERS, REPEAT_CALLERS, ALARMS, MEDIA, TEXTS }

/** What Quiet tells Android: the name of the class of its page, its address, and its sounds. */
data class QuietRule(val page: String, val address: String, val letsThrough: Set<Sound>)

/** The address keeps the choice, because at 6:00 both choices can end at 7:00. */
fun quietRule(choice: QuietChoice, until: Instant, parts: QuietParts) = QuietRule(
    page = parts.page.name,
    address = "$ADDRESS${choice.word}/${until.epochSecond}",
    letsThrough =
        setOf(Sound.STARRED_CALLERS, Sound.REPEAT_CALLERS, Sound.ALARMS, Sound.MEDIA)
)

/** The choice and the end in a rule's [address], or null when the rule isn't Quiet's. */
fun quietIn(address: String): QuietState.On? {
    if (!address.startsWith(ADDRESS)) return null
    val words = address.removePrefix(ADDRESS).split('/')
    val choice = QuietChoice.entries.firstOrNull { it.word == words.first() } ?: return null
    val seconds = words.drop(1).singleOrNull()?.toLongOrNull() ?: return null
    return QuietState.On(choice, Instant.ofEpochSecond(seconds))
}

private const val ADDRESS = "semaphone://quiet/"
