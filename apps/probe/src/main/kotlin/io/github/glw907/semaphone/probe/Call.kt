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

/** One line of the run. The [name] never changes, because the laptop tool's records use it. */
sealed interface Call {
    val name: String

    fun make(phone: Phone): Outcome
}

/** A call that only reads. */
class Read(override val name: String, private val read: (Phone) -> Outcome) : Call {
    override fun make(phone: Phone) = read(phone)
}

/** A call the run never makes, and [why]. */
class Skip(override val name: String, private val why: String) : Call {
    override fun make(phone: Phone) = Outcome.Skipped(why)
}
