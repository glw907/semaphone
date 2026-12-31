package io.github.glw907.semaphone.probe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CallsTest {
    @Test
    fun `no two calls share a name, and no name has a space`() {
        assertEquals(CALLS.size, CALLS.map { it.name }.toSet().size)
        assertEquals(emptyList<String>(), CALLS.map { it.name }.filter { " " in it })
    }

    /** Any function of the phone that [READS] doesn't name counts as a write, an add, or a delete. */
    @Test
    fun `the whole run only reads`() {
        val phone = TestPhone()
        linesOf(phone)
        assertEquals(emptyList<String>(), phone.asked - READS.values.toSet() - "grants")
    }

    @Test
    fun `each read makes its one call`() {
        for ((name, function) in READS) {
            val phone = TestPhone()
            CALLS.single { it.name == name }.make(phone)
            assertEquals(name, listOf(function), phone.asked)
        }
    }

    @Test
    fun `each call that isn't a read is skipped`() {
        val skips = CALLS.filterIsInstance<Skip>().map { it.name }
        assertEquals(CALLS.map { it.name } - READS.keys, skips)
    }

    @Test
    fun `what a person would notice is skipped with a reason, and nothing is asked of the phone`() {
        for ((rule, names) in SKIPS) {
            for (name in names) {
                val phone = TestPhone()
                val lines = buildList {
                    probe(phone, CALLS.filter { it.name == name }) { add(it) }
                }
                val line = lines.single { nameIn(it) == name }
                assertTrue("$rule: $line", line.matches(Regex("\\S+ skipped \\S.*")))
                assertEquals(rule, listOf("grants"), phone.asked)
            }
        }
    }
}

/** Every read, and the one function of the phone it calls. */
val READS = mapOf(
    "wifi.read" to "wifiOn",
    "wifi.scan" to "startWifiScan",
    "wifi.scan.read" to "wifiInRange",
    "wifi.saved.read" to "wifiSaved",
    "bluetooth.read" to "bluetoothOn",
    "bluetooth.paired.read" to "bluetoothPaired",
    "data.read" to "mobileDataOn",
    "data.used.read" to "usedMobileData",
    "hotspot.config.read" to "hotspotSettingsAnswered",
    "sim.list.read" to "activeSims",
    "blocked.read" to "blockedNumbers",
    "blocked.unknown.read" to "blocksUnknownCallers",
    "wificalling.read" to "wifiCallingOn",
    "dark.read" to "nightMode",
    "timezone.auto.read" to "timeZoneAutomatic",
    "battery.health.read" to "batteryHealth",
    "storage.read" to "usedStorage",
    "device.imei.read" to "imeiAnswered",
    "device.serial.read" to "serialAnswered"
)

/** The spec's list of what a run never does, in its order. */
private val SKIPS = mapOf(
    "Wi-Fi" to listOf("wifi.switch", "wifi.join"),
    "Bluetooth" to listOf("bluetooth.switch"),
    "mobile data" to listOf("data.switch"),
    "airplane mode" to listOf("airplane.switch"),
    "turning a SIM off" to listOf("sim.switch", "esim.switch"),
    "the hotspot" to listOf("hotspot", "hotspot.config"),
    "roaming" to listOf("roaming.switch"),
    "Wi-Fi calling" to listOf("wificalling.switch"),
    "the time zone" to listOf("timezone", "timezone.auto"),
    "the volumes" to listOf("volume.ring", "volume.alarm", "volume.music"),
    "the ringtone" to listOf("ringtone", "texts.sound"),
    "dark screen" to listOf("dark"),
    "battery saver" to listOf("battery.saver"),
    "a search for devices" to listOf("bluetooth.search"),
    "a PIN or fingerprint change" to listOf("pin", "fingerprint"),
    "everything under Reset" to
        listOf("clear.texts", "clear.pictures", "reset.connections", "erase")
)
