package io.github.glw907.semaphone.slauncher

import android.content.Context
import io.github.glw907.semaphone.phone.PhoneQuiet
import io.github.glw907.semaphone.phone.Quiet
import io.github.glw907.semaphone.phone.QuietParts
import io.github.glw907.semaphone.phone.QuietState
import java.time.InstantSource
import kotlinx.coroutines.flow.first

/** The parts of Slauncher that Quiet's rule and alarm name. */
val quietParts =
    QuietParts(page = QuietActivity::class.java, alarmReceiver = QuietAlarm::class.java)

/** It holds the application, because a receiver's own context can't listen for changes. */
fun phoneQuiet(context: Context): Quiet = PhoneQuiet(context.applicationContext, quietParts)

/**
 * Turns [quiet] off if its end has passed. Otherwise sets its alarm again, which a restart or a
 * force stop loses. It runs before the phone is first unlocked, so it can't read a file.
 */
suspend fun checkQuiet(quiet: Quiet, instants: InstantSource) {
    val on = quiet.state.first() as? QuietState.On ?: return
    if (quietIsOver(instants.instant(), on.until)) {
        quiet.turnOff()
    } else {
        quiet.turnOn(on.choice, on.until)
    }
}
