package io.github.glw907.semaphone.probe

import io.github.glw907.semaphone.probe.Outcome.Failed
import io.github.glw907.semaphone.probe.Outcome.Ok
import io.github.glw907.semaphone.probe.Outcome.Refused

private const val NOTICED = "a person would notice"
private const val CUTS_A_CALL = "it could cut a call"
private const val CALL_COULD_RING = "a call could ring during the run"
private const val REAL_DEVICE = "it would touch a real device"
private const val OWN_SCREEN = "only LineageOS's screen changes it"
private const val NEVER = "never on this phone"
private const val READS_ONLY = "this build only reads"

/**
 * Every call of a full run, in order.
 *
 * The first phone is in daily use, so a run leaves it exactly as it found it. A call that a person
 * would notice, or that could cut a call, is a [Skip].
 */
val CALLS: List<Call> = listOf(
    Read("wifi.read") { onOrOff(it.wifiOn()) },
    Skip("wifi.switch", NOTICED),
    Read("wifi.scan") { if (it.startWifiScan()) Ok("started") else Failed("not-started") },
    Read("wifi.scan.read") { count(it.wifiInRange()) },
    Read("wifi.saved.read") { count(it.wifiSaved()) },
    Skip("wifi.join", "it would leave the network in use"),
    Skip("wifi.madeup", READS_ONLY),

    Read("bluetooth.read") { onOrOff(it.bluetoothOn()) },
    Skip("bluetooth.switch", NOTICED),
    Read("bluetooth.paired.read") { count(it.bluetoothPaired()) },
    Skip("bluetooth.search", "it can break up sound to a connected device"),
    Skip("bluetooth.pair", REAL_DEVICE),
    Skip("bluetooth.forget", REAL_DEVICE),
    Skip("bluetooth.rename", REAL_DEVICE),

    Read("data.read") { onOrOff(it.mobileDataOn()) },
    Skip("data.switch", CUTS_A_CALL),
    Read("data.used.read") {
        // Android's reference gives null as the answer to an app without the permission.
        it.usedMobileData()?.let(::someOrNone) ?: Refused("no-answer")
    },
    Skip("roaming.switch", "it can cost money abroad"),
    Skip("airplane.switch", CUTS_A_CALL),

    Read("hotspot.config.read") { answered(it.hotspotSettingsAnswered()) },
    Skip("hotspot", NOTICED),
    Skip("hotspot.config", "a wrong write would lose the owner's password"),

    Read("sim.list.read") { count(it.activeSims()) },
    Skip("sim.switch", "it cuts service"),
    Skip("esim.switch", "it cuts service"),

    Read("blocked.read") { count(it.blockedNumbers()) },
    Skip("blocked.madeup", READS_ONLY),
    Read("blocked.unknown.read") { onOrOff(it.blocksUnknownCallers()) },
    Skip("blocked.unknown", "it would change which calls ring"),
    Read("wificalling.read") { onOrOff(it.wifiCallingOn()) },
    Skip("wificalling.switch", CUTS_A_CALL),

    Skip("volume.ring", CALL_COULD_RING),
    Skip("volume.alarm", CALL_COULD_RING),
    Skip("volume.music", CALL_COULD_RING),
    Skip("ringtone", CALL_COULD_RING),
    Skip("texts.sound", "it may change every app's sound"),
    Skip("vibrate", READS_ONLY),
    Skip("quiet.rule", READS_ONLY),
    Skip("captions", READS_ONLY),
    Skip("mono", READS_ONLY),

    Skip("brightness", READS_ONLY),
    Skip("brightness.auto", READS_ONLY),
    Read("dark.read") {
        it.nightMode()?.let { mode -> Ok(mode.name.lowercase()) } ?: noAnswer()
    },
    Skip("dark", "a person would see the screen change"),
    Skip("magnifier", READS_ONLY),
    Skip("press.hold", READS_ONLY),
    Skip("screen.off", READS_ONLY),

    Skip("pin", OWN_SCREEN),
    Skip("fingerprint", OWN_SCREEN),
    Skip("locks.after", READS_ONLY),
    Skip("power.help", READS_ONLY),

    Skip("timezone", "the clock and every alarm follow it"),
    Read("timezone.auto.read") { Ok(if (it.timeZoneAutomatic()) "auto" else "manual") },
    Skip("timezone.auto", "the clock and every alarm follow it"),

    Skip("battery.saver", "it says nothing while the phone is on the cable"),
    Read("battery.health.read") { count(it.batteryHealth()) },
    Read("storage.read") { someOrNone(it.usedStorage()) },
    Read("device.imei.read") { answered(it.imeiAnswered()) },
    Read("device.serial.read") { answered(it.serialAnswered()) },

    Skip("calllog.madeup", READS_ONLY),
    Skip("clear.texts", NEVER),
    Skip("clear.pictures", NEVER),
    Skip("reset.connections", NEVER),
    Skip("erase", NEVER)
)

private fun noAnswer() = Failed("no-answer")

private fun count(answer: Int?) = answer?.let { Ok("$it") } ?: noAnswer()

private fun onOrOff(answer: Boolean?) = answer?.let { Ok(if (it) "on" else "off") } ?: noAnswer()

private fun someOrNone(any: Boolean) = Ok(if (any) "some" else "none")

/** For a value that no line may hold, so the line says only that it came. */
private fun answered(answered: Boolean) = if (answered) Ok("answered") else noAnswer()
