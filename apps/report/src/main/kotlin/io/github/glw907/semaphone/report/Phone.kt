package io.github.glw907.semaphone.report

/** What the app reads from the phone. */
interface Phone {
    /** The token the laptop left, or null when there is none that could work. */
    fun token(): String?

    fun versions(): Versions
}
