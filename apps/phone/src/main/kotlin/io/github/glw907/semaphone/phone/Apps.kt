package io.github.glw907.semaphone.phone

import android.app.ActivityOptions
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.window.SplashScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/** An app that can be opened, with the name it gives itself. */
data class InstalledApp(val packageName: String, val name: String)

/** The apps on the phone. */
interface Apps {
    /** Sends every app that can be opened, in no order, then the list again when it changes. */
    val installed: Flow<List<InstalledApp>>

    /** Opens an app on a plain color, with no logo. Returns false when the phone lacks the app. */
    fun open(packageName: String): Boolean
}

class PhoneApps(context: Context) : Apps {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val user = Process.myUserHandle()

    override val installed: Flow<List<InstalledApp>> =
        callbackFlow {
            val callback = AppsChanged { trySend(Unit) }
            launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
            trySend(Unit)
            awaitClose { launcherApps.unregisterCallback(callback) }
        }.conflate()
            .map { readInstalled() }
            // Reading each app's name opens its file, which is too slow for the main thread.
            .flowOn(Dispatchers.IO)
            .distinctUntilChanged()

    override fun open(packageName: String): Boolean {
        val app =
            launcherApps.getActivityList(packageName, user).firstOrNull {
                it.componentName.className != APP_DETAILS
            } ?: return false
        val plain =
            ActivityOptions
                .makeBasic()
                .setSplashScreenStyle(SplashScreen.SPLASH_SCREEN_STYLE_SOLID_COLOR)
        return try {
            launcherApps.startMainActivity(app.componentName, user, null, plain.toBundle())
            true
        } catch (_: SecurityException) {
            // Android refuses this way when the app was removed just after it was found above.
            false
        }
    }

    private fun readInstalled() = installedApps(
        launcherApps.getActivityList(null, user).map {
            AppIcon(
                it.componentName.packageName,
                it.componentName.className,
                it.label.toString()
            )
        }
    )
}

/** One icon that Android has for a launcher to show. */
internal data class AppIcon(val packageName: String, val className: String, val name: String)

/** The apps behind [icons]. A package with two is listed once, by the one [Apps.open] opens. */
internal fun installedApps(icons: List<AppIcon>): List<InstalledApp> = icons
    .filter { it.className != APP_DETAILS }
    .distinctBy(AppIcon::packageName)
    .map { InstalledApp(it.packageName, it.name) }

/**
 * What Android gives as the way into an app that has turned its own icon off. It opens Android's
 * stock Settings, where Semaphone never sends anyone. Android's name for it is hidden from apps:
 * `PackageManager.APP_DETAILS_ACTIVITY_CLASS_NAME`.
 */
private const val APP_DETAILS = "android.app.AppDetailsActivity"

/** Calls [onChange] whenever an app comes, goes, or is replaced. */
private class AppsChanged(private val onChange: () -> Unit) : LauncherApps.Callback() {
    override fun onPackageAdded(packageName: String, user: UserHandle) = onChange()

    override fun onPackageChanged(packageName: String, user: UserHandle) = onChange()

    override fun onPackageRemoved(packageName: String, user: UserHandle) = onChange()

    override fun onPackagesAvailable(
        packageNames: Array<out String>,
        user: UserHandle,
        replacing: Boolean
    ) = onChange()

    /** An app that is being replaced is back in a moment, and keeps its place until then. */
    override fun onPackagesUnavailable(
        packageNames: Array<out String>,
        user: UserHandle,
        replacing: Boolean
    ) {
        if (!replacing) onChange()
    }
}
