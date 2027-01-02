package io.github.glw907.semaphone.probe

import android.media.AudioManager

/** How the phone chooses between light and dark, and the [word] a line gives it. */
enum class NightMode(val word: String) {
    YES("yes"),
    NO("no"),
    AUTO("auto"),
    CUSTOM("custom"),

    /**
     * Dark at the owner's bedtime. Android calls it custom too, but a write has to tell them
     * apart.
     */
    BEDTIME("custom")
}

/** A volume, and Android's number for its [stream]. */
enum class Volume(val stream: Int) {
    RING(AudioManager.STREAM_RING),
    ALARM(AudioManager.STREAM_ALARM),
    MUSIC(AudioManager.STREAM_MUSIC)
}

enum class HotspotAnswer { STARTED, NOT_ALLOWED, FAILED }

/** The clock's zone, and whether the phone finds it by itself. */
data class Zone(val id: String, val automatic: Boolean)

/** Android keeps its settings in tables. The run writes to these two. */
enum class SettingTable { SYSTEM, SECURE }

data class Setting(val table: SettingTable, val key: String)

/**
 * A do-not-disturb rule. The [activity] is a screen of the app with this [packageName]. Both are
 * empty for a rule that names no screen.
 */
data class Rule(
    val name: String,
    val packageName: String,
    val activity: String,
    val enabled: Boolean
)

/**
 * Everything the test app asks of the phone. No other file reaches the phone.
 *
 * A read in the first part answers with a count or a state, because its answer goes to the phone's
 * log. It never gives a name, a number, an address, or a password. The later parts hold what the
 * writes need, and [ByHand] says which of their answers a line may give.
 *
 * Any of these may throw. A `SecurityException` means the phone refused. A null means the phone
 * gave no answer.
 */
interface Phone {
    /** Each permission the app asks for, by its full name, and whether the phone granted it. */
    fun grants(): Map<String, Boolean>

    /** Null while Wi-Fi is turning on or off. */
    fun wifiOn(): Boolean?

    /** Asks for a new list of the networks in range. False when the phone didn't start looking. */
    fun startWifiScan(): Boolean

    /** How many networks are in range. A refusal looks like 0, because Android hides it. */
    fun wifiInRange(): Int

    /** How many networks are saved. A refusal can look like 0, because Android hides it. */
    fun wifiSaved(): Int

    /** Null while Bluetooth is turning on or off, and on a phone without it. */
    fun bluetoothOn(): Boolean?

    /** How many devices are paired. It is 0 while Bluetooth is off. */
    fun bluetoothPaired(): Int?

    fun mobileDataOn(): Boolean

    /** Whether the phone gave the hotspot's settings. They hold its password. */
    fun hotspotSettingsAnswered(): Boolean

    fun activeSims(): Int

    /** Whether any mobile data was used in the last 30 days. */
    fun usedMobileData(): Boolean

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

    // What the run changes and leaves as it was.

    /** Null when the setting has no value. */
    fun setting(setting: Setting): String?

    /** False when the phone didn't store the value. */
    fun writeSetting(setting: Setting, value: String): Boolean

    /** The new row's address, which ends in its id. */
    fun addRow(table: String, values: Map<String, String>): String?

    /** What the [row] has in [column]. Empty when the row is gone. */
    fun valuesIn(row: Row, column: String): List<String?>

    /** How many rows went. Only [MadeUpRow] calls this, with the id of a row it added. */
    fun deleteRow(row: Row): Int

    /** The new network's id. */
    fun addNetwork(name: String): Int?

    /** Marks a saved network for use and leaves the others alone. */
    fun enableNetwork(id: Int): Boolean

    /**
     * The name in each entry Android lists for one saved network. It lists an open network twice,
     * once more for the encrypted kind it can move up to.
     */
    fun networkNames(id: Int): List<String>

    fun removeNetwork(id: Int): Boolean

    fun ownPackage(): String

    /** The app's do-not-disturb rules, by id. Android gives an app no others. */
    fun rules(): Map<String, Rule>

    /** The new rule's id. */
    fun addRule(rule: Rule): String?

    fun removeRule(id: String): Boolean

    // What only a call by hand asks.

    fun setWifi(on: Boolean): Boolean

    fun setBluetooth(on: Boolean): Boolean

    fun setMobileData(on: Boolean)

    fun volume(volume: Volume): Int

    /** Sets the volume with no sound and no panel. */
    fun setVolume(volume: Volume, index: Int)

    /** The ringtone's address. Null when there is none. */
    fun ringtone(): String?

    /** What kind of file is at this [address], such as `audio/ogg`. */
    fun soundType(address: String): String?

    fun setRingtone(address: String)

    fun timeZone(): Zone

    fun setTimeZone(id: String)

    fun setTimeZoneAutomatic(automatic: Boolean): Boolean

    fun setNightMode(mode: NightMode)

    /** Null while the hotspot is turning on or off. */
    fun hotspotOn(): Boolean?

    /** Turns the hotspot on and waits for the phone's answer. Null when none came in time. */
    fun startHotspot(): HotspotAnswer?

    /** Turns the hotspot off and waits until it is. False when it wasn't off in time. */
    fun stopHotspot(): Boolean
}
