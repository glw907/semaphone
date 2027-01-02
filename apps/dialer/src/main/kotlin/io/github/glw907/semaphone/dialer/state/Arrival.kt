package io.github.glw907.semaphone.dialer.state

import android.app.KeyguardManager
import android.content.Context
import android.os.PowerManager

/** How a call found the phone. */
internal data class Arrival(val screenOff: Boolean, val lockShown: Boolean)

/** The lock counts as shown under our own page too, so a second call is locked like the first. */
internal fun arrival(context: Context) = Arrival(
    screenOff = !context.getSystemService(PowerManager::class.java).isInteractive,
    lockShown = context.getSystemService(KeyguardManager::class.java).isKeyguardLocked
)
