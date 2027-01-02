package io.github.glw907.semaphone.dialer.state

import android.telecom.DisconnectCause

/** What the page says when nothing better is known. */
internal const val NO_REASON = "The call didn't go through."

/**
 * Why a call failed, in a sentence, or null when it ended as calls do.
 *
 * @param dialed whether this phone placed the call.
 * @param connected whether the two ever spoke.
 */
internal fun failureOf(cause: DisconnectCause?, dialed: Boolean, connected: Boolean): String? {
    val code = cause?.code ?: DisconnectCause.UNKNOWN
    return when {
        // A call that was answered fails only when the line drops. Everyone else hung up.
        connected -> "The call was cut off.".takeIf { code == DisconnectCause.ERROR }

        !dialed -> null

        // Something else on this phone ended it, such as the button of a headset.
        code == DisconnectCause.LOCAL -> null

        // Telephony took a code such as *#21# for itself, and shows the answer in its own window.
        cause?.reason.orEmpty().contains("MMI") -> null

        code == DisconnectCause.BUSY -> "The line is busy."

        else -> sentenceOf(cause?.description) ?: NO_REASON
    }
}

/**
 * LineageOS explains some failures in a few paragraphs, and may head them with a title. The first
 * that is a sentence is the reason. Its shorter label isn't used, because it can be an error code.
 */
private fun sentenceOf(description: CharSequence?) = description?.lines()
    ?.map { it.trim().replace(SPACES, " ") }
    ?.firstOrNull { it.endsWith(".") }

private val SPACES = Regex("\\s+")
