package io.github.glw907.semaphone.probe

import android.net.wifi.SoftApConfiguration
import android.net.wifi.WifiManager

/**
 * The hotspot's settings. Only a system app may read them, and the public SDK leaves the call out.
 *
 * They hold the hotspot's password, so nothing may log them.
 *
 * @throws SecurityException when the phone refuses the call.
 */
internal fun hotspotConfig(wifi: WifiManager): SoftApConfiguration = wifi.softApConfiguration
