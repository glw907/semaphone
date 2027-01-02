package io.github.glw907.semaphone.dialer.state

import kotlinx.coroutines.flow.StateFlow

/**
 * One call, as Telecom reports it.
 *
 * @param who a name, a number, or a word such as "Hidden number". It is never empty.
 * @param known whether [who] is a name or a number, and no such word.
 * @param silenced whether Quiet asked for no ringing.
 * @param hidden whether the caller withheld their number.
 * @param number what "Call" dials again. A caller who can't be called back has none.
 * @param kind the saved number's word, such as "Mobile".
 * @param since when the two were connected, in milliseconds of the phone's clock.
 * @param locked whether the phone was dark or locked when the call came. It stays so until the call
 * ends, because someone who unlocks the phone for one page shouldn't meet another.
 * @param mayBeBlack whether a covered ear sensor still means a pocket.
 * @param canText whether the caller can be declined with a text.
 * @param canHold whether the call can be put on hold now.
 * @param endsLive whether Telecom says that answering ends the call that is going on.
 * @param failure a sentence on why the call failed. Only an ended call has one.
 */
internal data class OneCall(
    val id: Int,
    val who: String,
    val stage: Stage,
    val known: Boolean = true,
    val silenced: Boolean = false,
    val hidden: Boolean = false,
    val number: String? = null,
    val kind: String? = null,
    val since: Long? = null,
    val locked: Boolean = false,
    val mayBeBlack: Boolean = false,
    val canText: Boolean = false,
    val canHold: Boolean = false,
    val endsLive: Boolean = false,
    val failure: String? = null
) {
    val isRinging get() = stage == Stage.RINGING

    /**
     * Whether someone is left stranded without a page for this call. Quiet keeps the phone dark for
     * a call it silenced, until that call is answered. One that something else on the phone
     * ends can be [Stage.ENDING] before it is gone, and it stays dark too.
     */
    val needsPage get() = when (stage) {
        Stage.ENDED -> false
        Stage.RINGING -> !silenced
        Stage.ENDING -> !silenced || since != null
        else -> true
    }
}

/** [ENDING] lasts from a request to end the call until Telecom says that it has. */
internal enum class Stage { RINGING, CALLING, LIVE, HELD, ENDING, ENDED }

/**
 * The calls of this phone, for the pages that show them. Each request can be refused without a
 * word, so a page shows what [all] and [sound] say, and never what was asked for.
 */
internal interface Calls {
    /** From the oldest to the newest. One that failed stays until [end], or until a newer call. */
    val all: StateFlow<List<OneCall>>

    val sound: CallSound

    /** Picks up, with the sound only. Telecom puts a call that is going on on hold. */
    fun answer(id: Int)

    /** Declines a ringing call, ends any other, and lets go of one that failed. */
    fun end(id: Int)

    /** Does nothing unless the call is ringing and can take a text. */
    fun declineWithText(id: Int, text: String)

    fun hold(id: Int)

    /** Talks to someone on hold. Telecom puts the other call on hold, if there is one. */
    fun unhold(id: Int)

    /** The other side hears [key] until [stopTone]. A call on hold carries no tone. */
    fun startTone(id: Int, key: Char)

    fun stopTone(id: Int)

    /** The ear sensor is clear, so the phone isn't in a pocket, or it has just left one. */
    fun uncovered(id: Int)
}
