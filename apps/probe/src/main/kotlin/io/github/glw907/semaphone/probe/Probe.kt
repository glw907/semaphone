package io.github.glw907.semaphone.probe

import io.github.glw907.semaphone.probe.Outcome.Failed
import io.github.glw907.semaphone.probe.Outcome.Ok
import io.github.glw907.semaphone.probe.Outcome.Refused
import io.github.glw907.semaphone.probe.Outcome.Skipped

/**
 * Makes each of the [calls] in order and gives [write] their lines, each as `NAME RESULT DETAIL`.
 *
 * The first lines say whether the phone granted each permission. The last is `done N`, where N is
 * the count of lines before it, so the laptop tool can tell a whole run from one that stopped.
 */
fun probe(phone: Phone, calls: List<Call>, write: (String) -> Unit) = writeLines(write) { line ->
    val grants = attempt({ phone.grants().map(::grantLine) }) { listOf("permissions" to it) }
    for ((name, outcome) in grants) line(name, outcome)
    for (call in calls) call.make(phone, line)
}

/** Makes the one call of [BY_HAND] with this [name] and nothing else. It refuses any other name. */
fun probeByHand(phone: Phone, name: String, write: (String) -> Unit) = writeLines(write) { line ->
    val call = BY_HAND.find { it.name == name }
    if (call == null) line("call", Refused("unknown-name")) else call.make(phone, line)
}

private fun writeLines(write: (String) -> Unit, run: (Line) -> Unit) {
    var lines = 0
    run { name, outcome ->
        write("$name ${wordFor(outcome)} ${outcome.detail}")
        lines++
    }
    write("done $lines")
}

private fun wordFor(outcome: Outcome) = when (outcome) {
    is Ok -> "ok"
    is Refused -> "refused"
    is Failed -> "failed"
    is Skipped -> "skipped"
}

private fun grantLine(grant: Map.Entry<String, Boolean>): Pair<String, Outcome> {
    val name = "permission.${grant.key.substringAfterLast('.')}"
    return name to if (grant.value) Ok("granted") else Refused("not-granted")
}

/**
 * The answer of [work], or what [otherwise] makes of the exception it threw.
 *
 * This is the one place that catches every exception. How a call fails is what the run is for, and
 * one failure must not hide the calls after it. A `LinkageError` counts because a call left out of
 * the public SDK may be missing from the phone.
 *
 * The outcome holds the exception's class and never its message, which may name a person or a
 * network.
 */
private fun <T> attempt(work: () -> T, otherwise: (Outcome) -> T): T = try {
    work()
} catch (refusal: SecurityException) {
    otherwise(Refused(refusal.javaClass.name))
} catch (failure: Exception) {
    otherwise(Failed(failure.javaClass.name))
} catch (missing: LinkageError) {
    otherwise(Failed(missing.javaClass.name))
}

/** What came of [work], or of the exception it threw. */
fun attempt(work: () -> Outcome): Outcome = attempt(work) { it }
