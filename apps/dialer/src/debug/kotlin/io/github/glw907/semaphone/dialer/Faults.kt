package io.github.glw907.semaphone.dialer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Process
import java.io.File

/**
 * Breaks a process on purpose, for `scripts/call_proof.py`. Only a debug build has any of this, and
 * only the cable can ask for it.
 */
abstract class FaultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (val fault = intent.getStringExtra("fault")) {
            "end" -> Process.killProcess(Process.myPid())
            "hang" -> hang()
            "none" -> Faults(context).clear()
            BY_NOTICE, FAIL_START, HANG_BIND, HANG_ADDED -> Faults(context).arm(fault)
        }
    }

    internal companion object {
        /** The page is opened by a notice until "none" comes. The others happen once. */
        const val BY_NOTICE = "by-notice"
        const val FAIL_START = "fail-start"
        const val HANG_BIND = "hang-bind"
        const val HANG_ADDED = "hang-added"
    }
}

/** Breaks the process of the calls. */
class CallFaultReceiver : FaultReceiver()

/** Breaks the process of the lists. */
class ListsFaultReceiver : FaultReceiver()

/** The faults still to come. Each is an empty file, so that it outlives the process. */
internal class Faults(context: Context) {
    private val folder = File(context.noBackupFilesDir, "faults")

    fun arm(fault: String) {
        folder.mkdirs()
        File(folder, fault).createNewFile()
    }

    fun isArmed(fault: String) = File(folder, fault).exists()

    /** Whether it was armed. It isn't any more. */
    fun take(fault: String) = File(folder, fault).delete()

    fun clear() = folder.deleteRecursively()
}

internal fun hang(): Nothing {
    while (true) Thread.sleep(Long.MAX_VALUE)
}
