package io.github.glw907.semaphone.phone

import android.app.ActivityOptions
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import android.window.SplashScreen

/** The apps on the phone. */
interface Apps {
    /** Opens an app on a plain color, with no logo. Returns false when the phone lacks the app. */
    fun open(packageName: String): Boolean
}

class PhoneApps(context: Context) : Apps {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    override fun open(packageName: String): Boolean {
        val user = Process.myUserHandle()
        val app = launcherApps.getActivityList(packageName, user).firstOrNull() ?: return false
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
}
