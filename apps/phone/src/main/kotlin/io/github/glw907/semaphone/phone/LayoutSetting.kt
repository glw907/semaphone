package io.github.glw907.semaphone.phone

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/** The key's name, which the laptop tool also holds. `docs/decisions/0002` has the reason. */
private const val KEY = "semaphone_layout"

/** The text that says which apps are on the first screen, what each is called, and what hides. */
interface LayoutSetting {
    /** Sends the text at once, then each change. It is null when none was ever sent. */
    val text: Flow<String?>
}

class PhoneLayoutSetting(private val context: Context) : LayoutSetting {
    override val text: Flow<String?> =
        callbackFlow {
            val resolver = context.contentResolver
            // On the main thread, where readers collect, so an old value is never sent last.
            val observer =
                object : ContentObserver(Handler(Looper.getMainLooper())) {
                    override fun onChange(selfChange: Boolean) {
                        trySend(Settings.Secure.getString(resolver, KEY))
                    }
                }
            resolver.registerContentObserver(Settings.Secure.getUriFor(KEY), false, observer)
            trySend(Settings.Secure.getString(resolver, KEY))
            awaitClose { resolver.unregisterContentObserver(observer) }
        }.conflate().distinctUntilChanged()
}
