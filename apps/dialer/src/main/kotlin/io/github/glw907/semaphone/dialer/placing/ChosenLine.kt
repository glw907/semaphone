package io.github.glw907.semaphone.dialer.placing

import android.content.Context
import android.provider.Settings

/** The key's name, which the laptop tool also holds. */
private const val KEY = "semaphone_call_line"

/** The line that the setup file names, 1 or 2, or null when it names none. */
internal fun chosenLine(context: Context): Int? =
    Settings.Secure.getString(context.contentResolver, KEY)?.toIntOrNull()
