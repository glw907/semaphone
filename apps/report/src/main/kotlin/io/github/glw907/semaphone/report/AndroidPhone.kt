package io.github.glw907.semaphone.report

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.time.Instant
import java.time.ZoneOffset

/** The phone the app runs on. */
class AndroidPhone(private val context: Context) : Phone {
    override fun token(): String? = readToken(tokenFile(context))

    override fun versions() = Versions(lineage(), slauncher())

    /**
     * LineageOS keeps its own version text from ordinary apps (`custom_version_prop` in its
     * `android_device_lineage_sepolicy`). The day it was built names the same nightly.
     */
    private fun lineage(): String {
        val built = Instant.ofEpochMilli(Build.TIME).atZone(ZoneOffset.UTC).toLocalDate()
        return "built $built, Android ${Build.VERSION.RELEASE}"
    }

    private fun slauncher(): String = try {
        val found = context.packageManager.getPackageInfo(SLAUNCHER, 0)
        "${found.versionName} (${found.longVersionCode})"
    } catch (_: PackageManager.NameNotFoundException) {
        "not installed"
    }

    private companion object {
        const val SLAUNCHER = "io.github.glw907.semaphone.slauncher"
    }
}
