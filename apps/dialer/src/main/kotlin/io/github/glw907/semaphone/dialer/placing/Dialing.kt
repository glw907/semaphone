package io.github.glw907.semaphone.dialer.placing

/**
 * What LineageOS does with a number or a code. Each function that acts returns false when
 * LineageOS refused. True means that it was asked, and only the call itself shows that it took the
 * number: when Telecom isn't running, LineageOS drops the request and says nothing. A null line
 * leaves the choice to LineageOS.
 */
internal interface Dialing {
    /** Whether the number is an emergency number here, or null when telephony can't say. */
    fun isEmergency(number: String): Boolean?

    fun place(number: String, line: Line?): Boolean

    fun placeToMailbox(line: Line?): Boolean

    fun runSimPin(code: String, line: Line?): Boolean

    fun runSecret(digits: String): Boolean

    fun showRegulatory(): Boolean
}
