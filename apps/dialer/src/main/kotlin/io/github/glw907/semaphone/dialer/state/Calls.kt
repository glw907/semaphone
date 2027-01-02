package io.github.glw907.semaphone.dialer.state

import kotlinx.coroutines.flow.StateFlow

/**
 * One call, as Telecom reports it.
 *
 * @param who a name, a number, or a word such as "Hidden number". It is never empty.
 * @param silenced whether Quiet asked for no ringing.
 * @param hidden whether the caller withheld their number.
 */
internal data class OneCall(
    val id: Int,
    val who: String,
    val stage: Stage,
    val silenced: Boolean = false,
    val hidden: Boolean = false
) {
    val isRinging get() = stage == Stage.RINGING

    /**
     * Whether someone is left stranded without a page for this call. Quiet keeps the phone dark for
     * a call it silenced, until that call is answered.
     */
    val needsPage get() = stage != Stage.ENDED && !(silenced && isRinging)
}

internal enum class Stage { RINGING, CALLING, LIVE, HELD, ENDED }

/** The calls of this phone, for the pages that show them. */
internal interface Calls {
    val all: StateFlow<List<OneCall>>

    fun answer(id: Int)

    /** Declines a ringing call, and ends any other. */
    fun end(id: Int)
}
