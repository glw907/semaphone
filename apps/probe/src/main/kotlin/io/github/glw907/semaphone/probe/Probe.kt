package io.github.glw907.semaphone.probe

import io.github.glw907.semaphone.probe.Outcome.Failed
import io.github.glw907.semaphone.probe.Outcome.Ok
import io.github.glw907.semaphone.probe.Outcome.Refused
import io.github.glw907.semaphone.probe.Outcome.Skipped

/**
 * Makes each of the [calls] in order and gives [write] one line for each, as `NAME RESULT DETAIL`.
 *
 * The first lines say whether the phone granted each permission. The last is `done N`, where N is the
 * count of lines before it, so the laptop tool can tell a whole run from one that stopped.
 */
fun probe(phone: Phone, calls: List<Call>, write: (String) -> Unit) {
    var lines = 0

    fun line(name: String, outcome: Outcome) {
        write("$name ${wordFor(outcome)} ${outcome.detail}")
        lines++
    }

    val grants = mutableMapOf<String, Boolean>()
    val asked = outcomeOf {
        grants += phone.grants()
        Ok("asked")
    }
    if (asked !is Ok) line("permissions", asked)
    for ((permission, granted) in grants) {
        val name = "permission.${permission.substringAfterLast('.')}"
        line(name, if (granted) Ok("granted") else Refused("not-granted"))
    }
    for (call in calls) line(call.name, outcomeOf { call.make(phone) })
    write("done $lines")
}

private fun wordFor(outcome: Outcome) = when (outcome) {
    is Ok -> "ok"
    is Refused -> "refused"
    is Failed -> "failed"
    is Skipped -> "skipped"
}

/**
 * What came of [work], where an exception counts as an outcome.
 *
 * This is the one place that catches every exception. How a call fails is what the run is for, and one
 * failure must not hide the calls after it. A `LinkageError` counts because a call left out of the
 * public SDK may be missing from the phone.
 *
 * The outcome holds the exception's class and never its message, which may name a person or a network.
 */
private fun outcomeOf(work: () -> Outcome): Outcome = try {
    work()
} catch (refusal: SecurityException) {
    Refused(refusal.javaClass.name)
} catch (failure: Exception) {
    Failed(failure.javaClass.name)
} catch (missing: LinkageError) {
    Failed(missing.javaClass.name)
}
