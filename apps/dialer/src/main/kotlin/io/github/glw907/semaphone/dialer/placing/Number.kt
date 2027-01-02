package io.github.glw907.semaphone.dialer.placing

import io.github.glw907.semaphone.dialer.dialable

/** The number in [text] with its pauses, or null when there is nothing to call. */
internal fun numberIn(text: String): String? = text
    // Letters become digits, so an internet address would turn into someone's number.
    .takeIf { '@' !in it }
    ?.let(::dialable)
    ?.takeIf { beforePause(it).isNotEmpty() }

/**
 * Whether the carrier or the phone could read [number] as a command, such as one that forwards
 * every call. Some carriers' commands end in no `#`, so either sign is enough.
 */
internal fun holdsCode(number: String): Boolean = beforePause(number).any { it in "*#" }

/**
 * Whether telephony could read [number] as a command because it is so short. It sends one or two
 * digits to the carrier as a code, and during a call "1" hangs up.
 */
internal fun isShortCode(number: String): Boolean = beforePause(number).trimStart('+').length <= 2

/** What is dialed first. An extension or a PIN follows a pause. */
internal fun beforePause(number: String): String = number.substringBefore(',').substringBefore(';')
