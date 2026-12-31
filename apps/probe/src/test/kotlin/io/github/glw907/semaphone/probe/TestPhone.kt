package io.github.glw907.semaphone.probe

/** Made up, and in the message of everything [TestPhone] throws, as a real phone's might be. */
val PRIVATE = listOf("Pat Example", "555-0142", "02:00:00:00:00:01", "Example Home Wi-Fi")

/**
 * A made-up phone. It answers every call, unless it has something to [throws]. It records each call
 * it gets in [asked], by the name of the function.
 */
class TestPhone(
    private val throws: ((message: String) -> Throwable)? = null,
    private val grants: Map<String, Boolean> = mapOf("android.permission.READ_CALL_LOG" to true),
    private val yes: Boolean = true,
    private val silent: Boolean = false
) : Phone {
    val asked = mutableListOf<String>()

    private fun <T> answer(call: String, value: T): T {
        asked += call
        throws?.let { throw it(PRIVATE.joinToString()) }
        return value
    }

    override fun grants() = answer("grants", grants)

    override fun wifiOn() = answer("wifiOn", yes)

    override fun startWifiScan() = answer("startWifiScan", yes)

    override fun wifiInRange() = answer("wifiInRange", 7)

    override fun wifiSaved() = answer("wifiSaved", 3)

    override fun bluetoothOn() = answer("bluetoothOn", yes.unlessSilent())

    override fun bluetoothPaired() = answer("bluetoothPaired", 2.unlessSilent())

    override fun mobileDataOn() = answer("mobileDataOn", yes)

    override fun hotspotSettingsAnswered() = answer("hotspotSettingsAnswered", yes)

    override fun activeSims() = answer("activeSims", 1)

    override fun usedMobileData() = answer("usedMobileData", yes.unlessSilent())

    override fun blockedNumbers() = answer("blockedNumbers", 4.unlessSilent())

    override fun blocksUnknownCallers() = answer("blocksUnknownCallers", yes)

    override fun wifiCallingOn() = answer("wifiCallingOn", yes)

    override fun nightMode() = answer("nightMode", NightMode.CUSTOM.unlessSilent())

    override fun timeZoneAutomatic() = answer("timeZoneAutomatic", yes)

    override fun usedStorage() = answer("usedStorage", yes)

    override fun batteryHealth() = answer("batteryHealth", 91.unlessSilent())

    override fun imeiAnswered() = answer("imeiAnswered", yes)

    override fun serialAnswered() = answer("serialAnswered", yes)

    private fun <T> T.unlessSilent(): T? = takeUnless { silent }
}
