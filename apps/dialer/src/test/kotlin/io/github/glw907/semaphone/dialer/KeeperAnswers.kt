package io.github.glw907.semaphone.dialer

import android.app.Application
import android.content.ComponentName
import android.os.Binder
import org.robolectric.Shadows.shadowOf

/** A phone always connects to a service it starts, and a test says with what. */
internal fun theKeeperAnswers(app: Application) =
    shadowOf(app).setComponentNameAndServiceForBindService(
        ComponentName(app, PageKeeper::class.java),
        Binder()
    )
