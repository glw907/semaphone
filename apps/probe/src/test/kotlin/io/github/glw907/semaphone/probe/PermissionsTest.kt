package io.github.glw907.semaphone.probe

import org.junit.Assert.assertEquals
import org.junit.Test

/** The list is "The test app's permissions" in the settings app's research. */
class PermissionsTest {
    /** Asked for by any of the `uses-permission` tags. */
    private val asked = manifestElements()
        .filter { it.tagName.startsWith("uses-permission") }
        .map { it["name"] }

    @Test
    fun `it asks for the 35 permissions of the research table, once each`() {
        assertEquals(35, TABLE.size)
        assertEquals(TABLE.map { "android.permission.$it" }.sorted(), asked.sorted())
    }

    @Test
    fun `it can't erase or restart the phone, turn off an app, or reach the internet`() {
        val harmful = listOf("MASTER_CLEAR", "REBOOT", "CHANGE_COMPONENT_ENABLED_STATE", "INTERNET")
        assertEquals(emptyList<String>(), harmful.filter { "android.permission.$it" in asked })
    }
}

private val TABLE = listOf(
    // Privileged
    "OVERRIDE_WIFI_CONFIG",
    "READ_WIFI_CREDENTIAL",
    "TETHER_PRIVILEGED",
    "BLUETOOTH_PRIVILEGED",
    "MODIFY_PHONE_STATE",
    "READ_PRIVILEGED_PHONE_STATE",
    "WRITE_EMBEDDED_SUBSCRIPTIONS",
    "READ_NETWORK_USAGE_HISTORY",
    "PACKAGE_USAGE_STATS",
    "MODIFY_DAY_NIGHT_MODE",
    "SET_TIME_ZONE",
    "MANAGE_TIME_AND_ZONE_DETECTION",
    "WRITE_SECURE_SETTINGS",
    "POWER_SAVER",
    "BATTERY_STATS",
    "LOCAL_MAC_ADDRESS",
    // Preinstalled
    "WRITE_SETTINGS",
    // Dangerous
    "ACCESS_FINE_LOCATION",
    "ACCESS_COARSE_LOCATION",
    "NEARBY_WIFI_DEVICES",
    "BLUETOOTH_CONNECT",
    "BLUETOOTH_SCAN",
    "READ_PHONE_STATE",
    "READ_PHONE_NUMBERS",
    "READ_CALL_LOG",
    "WRITE_CALL_LOG",
    // Normal
    "ACCESS_WIFI_STATE",
    "CHANGE_WIFI_STATE",
    "ACCESS_NETWORK_STATE",
    "CHANGE_NETWORK_STATE",
    "ACCESS_NOTIFICATION_POLICY",
    "MODIFY_AUDIO_SETTINGS",
    "QUERY_ALL_PACKAGES",
    "GET_PACKAGE_SIZE",
    "USE_BIOMETRIC"
)
