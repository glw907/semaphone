package io.github.glw907.semaphone.dialer.placing

/**
 * A code that the keypad must run itself, because LineageOS runs it inside its Phone app. Every
 * other code, call forwarding included, is placed like a number.
 */
internal sealed interface KeypadCode {
    /** Changes or unlocks the SIM's PIN. */
    data class SimPin(val text: String) : KeypadCode

    /** Opens a hidden page of whichever app listens for [digits]. */
    data class Secret(val digits: String) : KeypadCode

    data object Regulatory : KeypadCode

    /** Asks for the phone's own identifier, which the dialer role may not read. */
    data object Identifier : KeypadCode
}

private val simPin = Regex("""\*\*0[45].*#""")
private val secret = Regex("""\*#\*#(.+)#\*#\*""")

/** The code in a number that [numberIn] read, or null when it is for the carrier. */
internal fun codeIn(number: String): KeypadCode? = when {
    number == "*#06#" -> KeypadCode.Identifier
    number == "*#07#" -> KeypadCode.Regulatory
    simPin.matches(number) -> KeypadCode.SimPin(number)
    else -> secret.matchEntire(number)?.let { KeypadCode.Secret(it.groupValues[1]) }
}
