package io.github.glw907.semaphone.probe

/** How the phone chooses between light and dark. */
enum class NightMode { YES, NO, AUTO, CUSTOM }

/**
 * Everything the test app asks of the phone. No other file reaches the phone.
 *
 * Each answer is a count or a state, because the answers go to the phone's log. A name, a number, an
 * address, or a password never leaves the class that reads it.
 *
 * Any of these may throw. A `SecurityException` means the phone refused. A null means the phone gave
 * no answer.
 */
interface Phone {
    /** Each permission the app asks for, by its full name, and whether the phone granted it. */
    fun grants(): Map<String, Boolean>

    fun wifiOn(): Boolean

    /** Asks for a new list of the networks in range. False when the phone didn't start looking. */
    fun startWifiScan(): Boolean

    /** How many networks are in range. A refusal looks like 0, because Android hides it. */
    fun wifiInRange(): Int

    /** How many networks are saved. A refusal can look like 0, because Android hides it. */
    fun wifiSaved(): Int

    fun bluetoothOn(): Boolean?

    /** How many devices are paired. It is 0 while Bluetooth is off. */
    fun bluetoothPaired(): Int?

    fun mobileDataOn(): Boolean

    /** Whether the phone gave the hotspot's settings. They hold its password. */
    fun hotspotSettingsAnswered(): Boolean

    fun activeSims(): Int

    /** Whether any mobile data was used in the last 30 days. */
    fun usedMobileData(): Boolean?

    fun blockedNumbers(): Int?

    fun blocksUnknownCallers(): Boolean

    /** Whether Wi-Fi calling is on for the SIM that makes calls. */
    fun wifiCallingOn(): Boolean

    fun nightMode(): NightMode?

    fun timeZoneAutomatic(): Boolean

    /** Whether the phone counts any storage as used. */
    fun usedStorage(): Boolean

    /** What the battery holds now, as a percent of what it held when new. */
    fun batteryHealth(): Int?

    /** Whether the phone gave its IMEI. */
    fun imeiAnswered(): Boolean

    /** Whether the phone gave its serial number. */
    fun serialAnswered(): Boolean
}
