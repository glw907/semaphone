package io.github.glw907.semaphone.dialer.history

/**
 * Puts each person's calls together, and each unknown number's. A hidden call stays alone, because
 * nothing says who made it.
 *
 * @param personOf who a number belongs to in Contacts, or null. It is asked once for each number.
 * @param isSame whether two different ways of writing a number reach one phone. It is asked only
 *   about two that end in the same four digits.
 */
internal fun entriesOf(
    calls: List<LoggedCall>,
    personOf: (String) -> Person?,
    isSame: (String, String) -> Boolean
): List<Entry> {
    val latestFirst =
        calls.sortedWith(compareByDescending(LoggedCall::at).thenByDescending(LoggedCall::id))

    // Comparing each number with every other is slow, so only those that end the same are.
    val unknown = mutableMapOf<String, MutableList<String>>()

    fun callerOf(number: String): Caller {
        personOf(number)?.let { return Caller.Saved(it) }
        val alike = unknown.getOrPut(number.filter(Char::isDigit).takeLast(4)) { mutableListOf() }
        val known = alike.find { isSame(it, number) }
        return Caller.Unknown(known ?: number.also(alike::add))
    }

    val callers = latestFirst.mapNotNull(LoggedCall::number).distinct().associateWith(::callerOf)
    return latestFirst
        .groupBy { call -> call.number?.let(callers::getValue) ?: Caller.Hidden(call.id) }
        .map { (caller, theirs) -> Entry((caller as? Caller.Saved)?.person, theirs) }
}

private sealed interface Caller {
    data class Saved(val person: Person) : Caller

    data class Unknown(val number: String) : Caller

    data class Hidden(val call: Long) : Caller
}
