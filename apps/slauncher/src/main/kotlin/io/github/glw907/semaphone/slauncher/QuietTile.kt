package io.github.glw907.semaphone.slauncher

import android.app.PendingIntent
import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import io.github.glw907.semaphone.phone.QuietState
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Quiet's switch in the pull-down panel. It says whether Quiet is on, and a tap opens Quiet's page
 * and changes nothing. A long press opens the page too, because the page answers
 * `ACTION_QS_TILE_PREFERENCES`.
 */
class QuietTile : TileService() {
    /** Lives while the panel is open. */
    private var listening: CoroutineScope? = null

    override fun onStartListening() {
        listening?.cancel()
        listening =
            MainScope().also { scope ->
                scope.launch { phoneQuiet(this@QuietTile).state.collect(::show) }
            }
    }

    override fun onStopListening() {
        listening?.cancel()
        listening = null
    }

    override fun onClick() {
        val page = Intent(this, QuietActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivityAndCollapse(
            PendingIntent.getActivity(this, 0, page, PendingIntent.FLAG_IMMUTABLE)
        )
    }

    private fun show(quiet: QuietState) {
        // Android has none for a moment after the switch is taken out of the panel.
        val tile = qsTile ?: return
        tile.state = if (quiet is QuietState.On) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.subtitle = tileWord(quiet, ZoneId.systemDefault())
        tile.updateTile()
    }
}

/** What the switch says under its name. Without it, Android would say "On" with no end. */
internal fun tileWord(quiet: QuietState, zone: ZoneId): String = when (quiet) {
    QuietState.Off -> "Off"
    is QuietState.On -> "Until ${quietEndText(quiet.until, zone)}"
}
