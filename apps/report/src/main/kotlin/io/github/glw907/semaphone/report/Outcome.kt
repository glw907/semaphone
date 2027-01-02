package io.github.glw907.semaphone.report

import java.io.IOException

/** How a tap on "Send" ended, and what the page says about it. */
enum class Outcome(val said: String) {
    Sent("Sent."),
    NothingTyped("Nothing to send. Type a few words."),
    NeedsLaptop("Not sent. The phone needs the laptop."),
    NoConnection("No connection. Try again later."),
    Refused("GitHub didn't take it. Try later.")
}

/**
 * Files one issue with what was [typed]. It makes one request at most, and it waits for the
 * answer, so it never runs on the main thread.
 */
internal fun send(typed: String, phone: Phone, gitHub: GitHub): Outcome {
    val token = phone.token() ?: return Outcome.NeedsLaptop
    val status =
        try {
            gitHub.post(token, issue(typed, phone.versions()))
        } catch (_: IOException) {
            return Outcome.NoConnection
        }
    return when (status) {
        201 -> Outcome.Sent

        // An expired or revoked token gets 401. One that can't file issues here gets 403 or 404.
        401, 403, 404 -> Outcome.NeedsLaptop

        else -> Outcome.Refused
    }
}
