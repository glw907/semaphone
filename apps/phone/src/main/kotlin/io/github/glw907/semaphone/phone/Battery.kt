package io.github.glw907.semaphone.phone

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** How full the battery is. Android decides what counts as [low]. */
data class Charge(val percent: Int, val low: Boolean)

/** The phone's battery. */
interface Battery {
    /** Sends the charge at once, then each change. It is null while Android doesn't know it. */
    val charge: Flow<Charge?>
}

class PhoneBattery(context: Context) : Battery {
    override val charge: Flow<Charge?> =
        context
            .broadcasts(IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            .map { it?.let(::chargeIn) }
            .distinctUntilChanged()

    private fun chargeIn(intent: Intent): Charge? {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) return null
        return Charge(
            percent = level * 100 / scale,
            low = intent.getBooleanExtra(BatteryManager.EXTRA_BATTERY_LOW, false)
        )
    }
}
