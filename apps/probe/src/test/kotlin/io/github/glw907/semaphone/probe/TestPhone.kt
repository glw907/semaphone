package io.github.glw907.semaphone.probe

/** Made up, and in the message of everything [TestPhone] throws, as a real phone's might be. */
val PRIVATE = listOf("Pat Example", "555-0142", "02:00:00:00:00:01", "Example Home Wi-Fi")

/** The address of the made-up phone's blocked list, and of its call log. */
const val BLOCKED = "content://com.android.blockednumber/blocked"
const val CALL_LOG = "content://call_log/calls"

/** The package the made-up phone gives the test app. */
const val OWN_PACKAGE = "io.github.glw907.semaphone.probe.debug"

/**
 * A made-up phone. It answers every call, unless it has something to [throws]. It records each call
 * it gets in [asked], by the name of the function, and each write in [writes], with what it was given.
 *
 * It starts with things of its owner's: rows, networks, rules, settings, and states. A delete is held
 * to what a real phone would do with it, so one that names too much takes the owner's things too.
 */
open class TestPhone(
    private val throws: ((message: String) -> Throwable)? = null,
    private val grants: Map<String, Boolean> = mapOf("android.permission.READ_CALL_LOG" to true),
    private val yes: Boolean = true,
    private val silent: Boolean = false
) : Phone {
    val asked = mutableListOf<String>()
    val writes = mutableListOf<String>()

    /** Each table's rows by id, each row by column. */
    val tables = mapOf(
        BLOCKED to mutableMapOf(
            3L to mapOf("original_number" to "555-0142"),
            4L to mapOf("original_number" to "555-0143")
        ),
        CALL_LOG to mutableMapOf(
            11L to mapOf("number" to "555-0142"),
            12L to mapOf("number" to "555-0144")
        )
    )
    val networks = mutableMapOf(0 to "Example Home Wi-Fi", 1 to "Example Cafe")
    val rules = mutableMapOf<String, Rule>()
    val settings = WRITTEN_SETTINGS.withIndex().associate { (i, it) -> it to "${100 + i}" }
        .toMutableMap()

    var wifi = yes
    var bluetooth = yes
    var data = yes
    var zone = Zone("America/Anchorage", yes)
    var night = NightMode.CUSTOM
    var hotspot = false
    val volumes = mutableMapOf(Volume.RING to 5, Volume.ALARM to 6, Volume.MUSIC to 9)
    var tone: String? = "content://media/internal/audio/media/42"
    var toneType: String? = "audio/ogg"

    private var lastId = 90

    /** Everything of the owner's that a run must leave as it was. */
    fun state() = listOf(
        tables.mapValues { it.value.toMap() },
        networks.toMap(),
        rules.toMap(),
        settings.toMap(),
        volumes.toMap(),
        listOf(wifi, bluetooth, data, zone, night, hotspot, tone)
    )

    private fun <T> answer(call: String, value: T): T {
        asked += call
        throws?.let { throw it(PRIVATE.joinToString()) }
        return value
    }

    override fun grants() = answer("grants", grants)

    override fun wifiOn(): Boolean? = answer("wifiOn", wifi)

    override fun startWifiScan() = answer("startWifiScan", yes)

    override fun wifiInRange() = answer("wifiInRange", 7)

    override fun wifiSaved() = answer("wifiSaved", 3)

    override fun bluetoothOn() = answer("bluetoothOn", bluetooth.unlessSilent())

    override fun bluetoothPaired() = answer("bluetoothPaired", 2.unlessSilent())

    override fun mobileDataOn() = answer("mobileDataOn", data)

    override fun hotspotSettingsAnswered() = answer("hotspotSettingsAnswered", yes)

    override fun activeSims() = answer("activeSims", 1)

    override fun usedMobileData() = answer("usedMobileData", yes)

    override fun blockedNumbers() = answer("blockedNumbers", 4.unlessSilent())

    override fun blocksUnknownCallers() = answer("blocksUnknownCallers", yes)

    override fun wifiCallingOn() = answer("wifiCallingOn", yes)

    override fun nightMode() = answer("nightMode", night.unlessSilent())

    override fun timeZoneAutomatic() = answer("timeZoneAutomatic", yes)

    override fun usedStorage() = answer("usedStorage", yes)

    override fun batteryHealth() = answer("batteryHealth", 91.unlessSilent())

    override fun imeiAnswered() = answer("imeiAnswered", yes)

    override fun serialAnswered() = answer("serialAnswered", yes)

    /** Answers a write by making it, and records it with what it was [given]. */
    private fun <T> write(call: String, vararg given: Any?, make: () -> T): T {
        writes += (listOf(call) + given).joinToString(" ")
        answer(call, Unit)
        return make()
    }

    override fun setting(setting: Setting) = answer("setting", settings[setting])

    override fun writeSetting(setting: Setting, value: String) =
        write("writeSetting", setting.key, value) {
            settings[setting] = value
            true
        }

    override fun addRow(table: String, values: Map<String, String>): String? =
        write("addRow", table) {
            val id = (++lastId).toLong()
            tables.getValue(table)[id] = values
            "$table/$id"
        }

    override fun valuesIn(rows: Rows, column: String): List<String?> = answer(
        "valuesIn",
        idsOf(rows).map { (table, id) -> tables.getValue(table).getValue(id)[column] }
    )

    override fun deleteRows(rows: Rows) = write("deleteRows", rows.address, rows.where) {
        idsOf(rows).onEach { (table, id) -> tables.getValue(table).remove(id) }.size
    }

    /** The table and id of each row that [rows] names. It names a whole table when it has no id. */
    private fun idsOf(rows: Rows): List<Pair<String, Long>> {
        val table = tables.keys.single { rows.address == it || rows.address.startsWith("$it/") }
        val inAddress = rows.address.removePrefix(table).removePrefix("/")
        val inWhere = rows.where?.let {
            checkNotNull(Regex("_id = ([0-9]+)").matchEntire(it)) { "another where: $it" }
                .groupValues[1]
        }
        return tables.getValue(table).keys
            .filter { inAddress.isEmpty() || it == inAddress.toLong() }
            .filter { inWhere == null || it == inWhere.toLong() }
            .map { table to it }
    }

    override fun addNetwork(name: String): Int? = write("addNetwork") {
        (++lastId).also { networks[it] = name }
    }

    override fun enableNetwork(id: Int) = write("enableNetwork", id) { id in networks }

    override fun networkName(id: Int) = answer("networkName", networks[id])

    override fun removeNetwork(id: Int) = write("removeNetwork", id) { networks.remove(id) != null }

    override fun ownPackage() = answer("ownPackage", OWN_PACKAGE)

    override fun rules() = answer("rules", rules.toMap())

    override fun addRule(rule: Rule): String? = write("addRule", rule) {
        "rule-${++lastId}".also { rules[it] = rule }
    }

    override fun removeRule(id: String) = write("removeRule", id) { rules.remove(id) != null }

    override fun setWifi(on: Boolean) = write("setWifi", on) {
        wifi = on
        true
    }

    override fun setBluetooth(on: Boolean) = write("setBluetooth", on) {
        bluetooth = on
        true
    }

    override fun setMobileData(on: Boolean) = write("setMobileData", on) { data = on }

    override fun volume(volume: Volume) = answer("volume", volumes.getValue(volume))

    override fun setVolume(volume: Volume, index: Int) =
        write("setVolume", volume, index) { volumes[volume] = index }

    override fun ringtone() = answer("ringtone", tone)

    override fun soundType(address: String) = answer("soundType", toneType)

    override fun setRingtone(address: String) = write("setRingtone", address) { tone = address }

    override fun timeZone() = answer("timeZone", zone)

    override fun setTimeZone(id: String) = write("setTimeZone", id) { zone = zone.copy(id = id) }

    override fun setTimeZoneAutomatic(automatic: Boolean) =
        write("setTimeZoneAutomatic", automatic) {
            zone = zone.copy(automatic = automatic)
            true
        }

    override fun setNightMode(mode: NightMode) = write("setNightMode", mode) { night = mode }

    override fun hotspotOn(): Boolean? = answer("hotspotOn", hotspot)

    override fun startHotspot(): HotspotAnswer? = write("startHotspot") {
        hotspot = true
        HotspotAnswer.STARTED
    }

    override fun stopHotspot() = write("stopHotspot") {
        hotspot = false
        true
    }

    private fun <T> T.unlessSilent(): T? = takeUnless { silent }
}

/** The settings the run writes, by the names in Android's `Settings.java`. */
val WRITTEN_SETTINGS = listOf(
    Setting(SettingTable.SYSTEM, "vibrate_when_ringing"),
    Setting(SettingTable.SECURE, "accessibility_captioning_enabled"),
    Setting(SettingTable.SYSTEM, "master_mono"),
    Setting(SettingTable.SYSTEM, "screen_brightness"),
    Setting(SettingTable.SYSTEM, "screen_brightness_mode"),
    Setting(SettingTable.SECURE, "accessibility_display_magnification_enabled"),
    Setting(SettingTable.SECURE, "long_press_timeout"),
    Setting(SettingTable.SYSTEM, "screen_off_timeout"),
    Setting(SettingTable.SECURE, "lock_screen_lock_after_timeout"),
    Setting(SettingTable.SECURE, "emergency_gesture_enabled")
)
