package io.github.glw907.semaphone.dialer.history

/**
 * One call that is over.
 *
 * @param number as LineageOS wrote it down, or null when the caller's number wasn't given.
 * @param shown the number as a page writes it, such as "(907) 555-0199".
 * @param at when it began, in milliseconds since 1970.
 * @param seconds how long the two talked, which is 0 when nobody answered.
 * @param isNew whether it was missed and Phone hasn't been opened and left since.
 */
internal data class LoggedCall(
    val id: Long,
    val number: String?,
    val outcome: Outcome,
    val at: Long,
    val seconds: Long = 0,
    val isNew: Boolean = false,
    val shown: String? = number
)

/** @param words what the line of a call says. The time goes after it. */
internal enum class Outcome(val words: String) {
    CALLED_YOU("Called you"),
    YOU_CALLED("You called"),
    MISSED("Missed"),
    DECLINED("You declined")
}

/**
 * Someone in Contacts.
 *
 * @param lookupKey tells two people with one name apart.
 * @param name for a contact saved without one, Contacts gives its company, number, or email.
 */
internal data class Person(val lookupKey: String, val name: String?)

/**
 * One line of the list, with every call behind it.
 *
 * @param person null for a number that nobody saved, and for a hidden call.
 * @param calls the latest first. There is always one.
 */
internal data class Entry(val person: Person?, val calls: List<LoggedCall>) {
    val latest get() = calls.first()

    /** What a page's key holds to find this entry again, with [withId]. */
    val id get() = idOf(latest)

    /** Whether the line is ochre. A later call either way settles a missed one. */
    val isNew get() = latest.isNew

    /** What happened last, such as "You called" or "Missed twice". The time goes after it. */
    val words: String
        get() {
            val missed = calls.takeWhile { it.outcome == Outcome.MISSED }.size
            return when (missed) {
                0, 1 -> latest.outcome.words
                2 -> "Missed twice"
                else -> "Missed $missed times"
            }
        }
}

/**
 * The entry that had this [Entry.id]. It is found even after a newer call, and after its number was
 * saved or its contact deleted. It is null once LineageOS has dropped the call.
 */
internal fun List<Entry>.withId(id: String): Entry? =
    find { entry -> entry.calls.any { idOf(it) == id } }

private fun idOf(call: LoggedCall) = call.number?.let { "number $it" } ?: "hidden ${call.id}"
