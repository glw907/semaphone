package io.github.glw907.semaphone.probe

import io.github.glw907.semaphone.probe.Outcome.Failed
import io.github.glw907.semaphone.probe.Outcome.Ok
import io.github.glw907.semaphone.probe.Outcome.Refused
import io.github.glw907.semaphone.probe.Outcome.Skipped

/**
 * A call the run never makes. The shell names it, one at a time, with a person watching.
 *
 * It writes the reading before and after as `NAME.before` and `NAME.after`, for the laptop tool to
 * compare. They are the one place where a line holds a value from the phone, in one [word]. With no
 * first reading there is nothing to put back, so the call isn't made.
 *
 * @param change makes the call, given the first reading.
 * @param putBack makes the phone match the first reading. It runs whatever [change] did.
 */
class ByHand<T : Any>(
    override val name: String,
    private val read: (Phone) -> T?,
    private val word: (T) -> String,
    private val change: (Phone, T) -> Outcome,
    private val putBack: (Phone, T) -> Outcome
) : Call {
    override fun make(phone: Phone, line: Line) {
        var first: T? = null
        line("$name.before", attempt { reading(read(phone).also { first = it }) })
        val before = first ?: return

        var back: Outcome = Ok("same")
        val changed = try {
            attempt { change(phone, before) }
        } finally {
            back = attempt { putBack(phone, before) }
        }
        line(name, if (changed is Ok && back !is Ok) back else changed)
        line("$name.after", attempt { reading(read(phone)) })
    }

    private fun reading(value: T?) = value?.let { Ok(word(it)) } ?: noAnswer()
}

/** The ten calls the shell may name. */
val BY_HAND: List<Call> = listOf(
    sameAgain(
        "wifi.switch",
        read = { it.wifiOn() },
        word = ::onOrOff,
        // Android's reference gives false as its answer to an app that may not.
        set = { phone, on -> if (phone.setWifi(on)) Ok("set") else Refused("answered-false") }
    ),
    sameAgain(
        "bluetooth.switch",
        read = { it.bluetoothOn() },
        word = ::onOrOff,
        set = { phone, on -> if (phone.setBluetooth(on)) Ok("set") else Failed("answered-false") }
    ),
    sameAgain(
        "data.switch",
        read = { it.mobileDataOn() },
        word = ::onOrOff,
        set = { phone, on ->
            phone.setMobileData(on)
            Ok("set")
        }
    ),
    volume("volume.ring", Volume.RING),
    volume("volume.alarm", Volume.ALARM),
    volume("volume.music", Volume.MUSIC),
    sameAgain("ringtone", read = { it.ringtone() }, word = { it }, set = ::setRingtone),
    sameAgain(
        "timezone",
        read = { it.timeZone() },
        word = { "${it.id},${if (it.automatic) "auto" else "manual"}" },
        set = { phone, zone ->
            phone.setTimeZone(zone.id)
            val set = phone.setTimeZoneAutomatic(zone.automatic)
            if (set) Ok("set") else Refused("answered-false")
        }
    ),
    ByHand(
        "dark",
        read = { it.nightMode() },
        word = { it.word },
        change = ::showTheOther,
        putBack = { phone, mode ->
            phone.setNightMode(mode)
            Ok("set")
        }
    ),
    ByHand(
        "hotspot",
        read = { it.hotspotOn() },
        word = ::onOrOff,
        change = ::startHotspot,
        // Always asked for when the hotspot was off, because one that started late may read as off.
        putBack = { phone, on ->
            if (on || phone.stopHotspot()) Ok("same") else Failed("not-stopped")
        }
    )
)

/** A call that sets what was just read, so that nothing changes when it works. */
private fun <T : Any> sameAgain(
    name: String,
    read: (Phone) -> T?,
    word: (T) -> String,
    set: (Phone, T) -> Outcome
) = ByHand(
    name,
    read,
    word,
    change = set,
    putBack = { phone, first -> if (read(phone) == first) Ok("same") else set(phone, first) }
)

private fun volume(name: String, volume: Volume) = sameAgain(
    name,
    read = { it.volume(volume) },
    word = { "$it" },
    set = { phone, index ->
        if (index == 0) {
            // Android gives 0 for a muted sound whatever its level. Setting it would lose the level,
            // and could turn a silent phone to vibrate.
            Skipped("a volume of 0 can hide a level that a write would lose")
        } else {
            phone.setVolume(volume, index)
            Ok("set")
        }
    }
)

/** Checks the sound first, because Android ignores one it doesn't accept and says nothing. */
private fun setRingtone(phone: Phone, address: String): Outcome {
    val type = phone.soundType(address) ?: return Failed("no-type")
    if (!isAcceptedSound(type)) return Failed("type-not-accepted")
    phone.setRingtone(address)
    return Ok("set")
}

/** The types `RingtoneManager.setRingtoneUriForSetting` takes. */
private fun isAcceptedSound(type: String) = type.startsWith("audio/") ||
    type.startsWith("video/") ||
    type in listOf("application/ogg", "application/x-flac", "application/mp4")

/**
 * A real change, read again, because Android refuses this one without a word.
 *
 * A phone that chooses by itself takes its choice up again only when the screen next goes off
 * (`UiModeManagerService.setNightModeInternal`), so until then it may show the other one.
 */
private fun showTheOther(phone: Phone, mode: NightMode): Outcome {
    val other = if (mode == NightMode.YES) NightMode.NO else NightMode.YES
    phone.setNightMode(other)
    return if (phone.nightMode() == other) Ok("changed") else Refused("not-changed")
}

private fun startHotspot(phone: Phone, on: Boolean): Outcome {
    if (on) return Skipped("it is on, and someone may be using it")
    return when (val answer = phone.startHotspot()) {
        HotspotAnswer.STARTED -> Ok("started")
        HotspotAnswer.NOT_ALLOWED -> Refused("not-allowed")
        HotspotAnswer.FAILED -> Failed("not-started")
        null -> noAnswer()
    }
}

private fun onOrOff(on: Boolean) = if (on) "on" else "off"
