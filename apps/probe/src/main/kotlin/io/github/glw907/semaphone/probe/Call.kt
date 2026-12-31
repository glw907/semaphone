package io.github.glw907.semaphone.probe

/** What came of one call. Its [detail] goes to the phone's log, so it never names a person. */
sealed interface Outcome {
    val detail: String

    data class Ok(override val detail: String) : Outcome

    /** The phone said no. */
    data class Refused(override val detail: String) : Outcome

    /** Anything else went wrong. */
    data class Failed(override val detail: String) : Outcome

    /** The call wasn't made. The [detail] says why. */
    data class Skipped(override val detail: String) : Outcome
}

/** Takes one line of the run, as a name and what came of it. */
typealias Line = (name: String, outcome: Outcome) -> Unit

/** One step of the run. The [name] never changes, because the laptop tool's records use it. */
sealed interface Call {
    val name: String

    /**
     * Makes the call and gives [line] what came of it, by [attempt]. The first word of each line is
     * the [name], or starts with it.
     */
    fun make(phone: Phone, line: Line)
}

/** A call that only reads. */
class Read(override val name: String, private val read: (Phone) -> Outcome) : Call {
    override fun make(phone: Phone, line: Line) = line(name, attempt { read(phone) })
}

/** A call the run never makes, and [why]. */
class Skip(override val name: String, private val why: String) : Call {
    override fun make(phone: Phone, line: Line) = line(name, Outcome.Skipped(why))
}

/** For an answer the phone should have given and didn't. */
fun noAnswer() = Outcome.Failed("no-answer")

/** False also when the [check] throws, so that a value nobody could check is put back. */
fun holds(check: () -> Boolean) =
    attempt { if (check()) Outcome.Ok("same") else Outcome.Failed("differs") } is Outcome.Ok

/** The [answer] in a [word], or [noAnswer] when it is null. */
fun <T : Any> inWord(answer: T?, word: (T) -> String): Outcome =
    answer?.let { Outcome.Ok(word(it)) } ?: noAnswer()

fun onOrOff(on: Boolean) = if (on) "on" else "off"

fun autoOrManual(automatic: Boolean) = if (automatic) "auto" else "manual"
