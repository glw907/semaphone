package io.github.glw907.semaphone.probe

import android.provider.Settings
import io.github.glw907.semaphone.probe.Outcome.Failed
import io.github.glw907.semaphone.probe.Outcome.Ok

private const val NOTICED = "a person would notice"
private const val CUTS_A_CALL = "it could cut a call"
private const val CALL_COULD_RING = "a call could ring during the run"
private const val REAL_DEVICE = "it would touch a real device"
private const val NO_MADE_UP_DEVICE = "no made-up device can be added, so $REAL_DEVICE"
private const val OWN_SCREEN = "only LineageOS's screen changes it"
private const val NEVER = "never on this phone"

/**
 * Every call of a full run, in order.
 *
 * The first phone is in daily use, so a run leaves it exactly as it found it. A call that a person
 * would notice, or that could cut a call, is a [Skip]. The shell can name ten of those in [BY_HAND].
 *
 * The SDK hides most of the settings, so those are named by their text in Android's `Settings.java`.
 */
val CALLS: List<Call> = listOf(
    RemoveLeftRules("quiet.rule.left"),

    Read("wifi.read") { onOrOff(it.wifiOn()) },
    Skip("wifi.switch", NOTICED),
    Read("wifi.scan") { if (it.startWifiScan()) Ok("started") else Failed("not-started") },
    Read("wifi.scan.read") { count(it.wifiInRange()) },
    Read("wifi.saved.read") { count(it.wifiSaved()) },
    Skip("wifi.join", "it would leave the network in use"),
    MadeUp("wifi.madeup", MadeUpNetwork),

    Read("bluetooth.read") { onOrOff(it.bluetoothOn()) },
    Skip("bluetooth.switch", NOTICED),
    Read("bluetooth.paired.read") { count(it.bluetoothPaired()) },
    Skip("bluetooth.search", "it can break up sound to a connected device"),
    Skip("bluetooth.pair", REAL_DEVICE),
    Skip("bluetooth.forget", NO_MADE_UP_DEVICE),
    Skip("bluetooth.rename", NO_MADE_UP_DEVICE),

    Read("data.read") { onOrOff(it.mobileDataOn()) },
    Skip("data.switch", CUTS_A_CALL),
    Read("data.used.read") { someOrNone(it.usedMobileData()) },
    Skip("roaming.switch", "it can cost money abroad"),
    Skip("airplane.switch", CUTS_A_CALL),

    Read("hotspot.config.read") { answered(it.hotspotSettingsAnswered()) },
    Skip("hotspot", NOTICED),
    Skip("hotspot.config", "a wrong write would lose the owner's password"),

    Read("sim.list.read") { count(it.activeSims()) },
    Skip("sim.switch", "it cuts service"),
    Skip("esim.switch", "it cuts service"),

    Read("blocked.read") { count(it.blockedNumbers()) },
    MadeUp("blocked.madeup", BLOCKED_ENTRY),
    Read("blocked.unknown.read") { onOrOff(it.blocksUnknownCallers()) },
    Skip("blocked.unknown", "it would change which calls ring"),
    Read("wificalling.read") { onOrOff(it.wifiCallingOn()) },
    Skip("wificalling.switch", CUTS_A_CALL),

    Skip("volume.ring", CALL_COULD_RING),
    Skip("volume.alarm", CALL_COULD_RING),
    Skip("volume.music", CALL_COULD_RING),
    Skip("ringtone", CALL_COULD_RING),
    Skip("texts.sound", "it may change every app's sound"),
    Rewrite("vibrate", system("vibrate_when_ringing")),
    MadeUp("quiet.rule", MadeUpRule),
    Rewrite("captions", secure("accessibility_captioning_enabled")),
    Rewrite("mono", system("master_mono")),

    Rewrite("brightness", system(Settings.System.SCREEN_BRIGHTNESS)),
    Rewrite("brightness.auto", system(Settings.System.SCREEN_BRIGHTNESS_MODE)),
    Read("dark.read") {
        it.nightMode()?.let { mode -> Ok(mode.word) } ?: noAnswer()
    },
    Skip("dark", "a person would see the screen change"),
    Rewrite("magnifier", secure("accessibility_display_magnification_enabled")),
    Rewrite("press.hold", secure("long_press_timeout")),
    Rewrite("screen.off", system(Settings.System.SCREEN_OFF_TIMEOUT)),

    Skip("pin", OWN_SCREEN),
    Skip("fingerprint", OWN_SCREEN),
    Rewrite("locks.after", secure("lock_screen_lock_after_timeout")),
    Rewrite("power.help", secure("emergency_gesture_enabled")),

    Skip("timezone", "the clock and every alarm follow it"),
    Read("timezone.auto.read") { Ok(if (it.timeZoneAutomatic()) "auto" else "manual") },
    Skip("timezone.auto", "the clock and every alarm follow it"),

    Skip("battery.saver", "it says nothing while the phone is on the cable"),
    Read("battery.health.read") { count(it.batteryHealth()) },
    Read("storage.read") { someOrNone(it.usedStorage()) },
    Read("device.imei.read") { answered(it.imeiAnswered()) },
    Read("device.serial.read") { answered(it.serialAnswered()) },

    MadeUp("calllog.madeup", CALL_LOG_ROW),
    Skip("clear.texts", "$NEVER, and a made-up text can't be removed by one id"),
    Skip("clear.pictures", "$NEVER, and a made-up picture needs a made-up text"),
    Skip("reset.connections", NEVER),
    Skip("erase", NEVER)
)

private fun system(key: String) = Setting(SettingTable.SYSTEM, key)

private fun secure(key: String) = Setting(SettingTable.SECURE, key)

private fun count(answer: Int?) = answer?.let { Ok("$it") } ?: noAnswer()

private fun onOrOff(answer: Boolean?) = answer?.let { Ok(if (it) "on" else "off") } ?: noAnswer()

private fun someOrNone(any: Boolean) = Ok(if (any) "some" else "none")

/** For a value that no line may hold, so the line says only that it came. */
private fun answered(answered: Boolean) = if (answered) Ok("answered") else noAnswer()
