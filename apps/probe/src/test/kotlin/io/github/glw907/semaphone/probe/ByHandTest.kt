package io.github.glw907.semaphone.probe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ByHandTest {
    @Test
    fun `there are ten names, and a full run skips each`() {
        assertEquals(EXPECTED.keys.toList(), BY_HAND.map { it.name })
        val phone = TestPhone()
        val lines = linesOf(phone)
        for (name in EXPECTED.keys) {
            assertTrue(name, lines.single { nameIn(it) == name }.startsWith("$name skipped "))
        }
        val writes = EXPECTED.values.flatMap { it.writes }.map(::nameIn).toSet()
        assertEquals(emptyList<String>(), phone.asked.filter { it in writes })
    }

    @Test
    fun `each name makes its own call between two readings and leaves the phone as it was`() {
        for ((name, expected) in EXPECTED) {
            val phone = TestPhone()
            val before = phone.state()
            assertEquals(
                listOf(
                    "$name.before ok ${expected.reading}",
                    "$name ok ${expected.detail}",
                    "$name.after ok ${expected.reading}",
                    "done 3"
                ),
                byHandLines(phone, name)
            )
            assertEquals(name, expected.writes, phone.writes)
            assertEquals(name, before, phone.state())
        }
    }

    @Test
    fun `a switch that is off is set to off`() {
        for (name in listOf("wifi.switch", "bluetooth.switch", "data.switch")) {
            val phone = TestPhone(yes = false)
            assertEquals("$name.before ok off", byHandLines(phone, name).first())
            assertEquals(1, phone.writes.size)
            assertTrue(phone.writes.single().endsWith(" false"))
        }
    }

    @Test
    fun `a call that spoils what it touches is put back, and also when it throws`() {
        for (throws in listOf(false, true)) {
            for (name in EXPECTED.keys) {
                val phone = SpoiledPhone(throws)
                val before = phone.state()
                val lines = byHandLines(phone, name)
                assertEquals("$name throws: $throws", before, phone.state())
                assertEquals(
                    lines[0].substringAfter(' '),
                    lines[2].substringAfter(' ')
                )
                if (throws) {
                    assertEquals("$name failed java.lang.IllegalStateException", lines[1])
                }
            }
        }
    }

    @Test
    fun `a value that can't be read after the call is put back`() {
        val phone = object : TestPhone() {
            var reads = 0

            override fun volume(volume: Volume) =
                if (++reads == 2) error("555-0142") else super.volume(volume)
        }
        assertEquals(
            listOf("volume.ring.before ok 5", "volume.ring ok set", "volume.ring.after ok 5"),
            byHandLines(phone, "volume.ring").take(3)
        )
        assertEquals(List(2) { "setVolume RING 5" }, phone.writes)
    }

    @Test
    fun `any other name is refused, and the phone is asked nothing`() {
        val others = CALLS.map { it.name } - EXPECTED.keys +
            listOf("", " ", "wifi", "wifi.switch ", "WIFI.SWITCH", "wifi.switch,dark", "call")
        for (name in others) {
            val phone = TestPhone()
            assertEquals(
                listOf("call refused unknown-name", "done 1"),
                byHandLines(phone, name)
            )
            assertEquals(name, emptyList<String>(), phone.asked)
        }
    }

    @Test
    fun `with no first reading the call isn't made`() {
        for (name in EXPECTED.keys) {
            val phone = TestPhone(throws = ::IllegalStateException)
            assertEquals(
                listOf("$name.before failed java.lang.IllegalStateException", "done 1"),
                byHandLines(phone, name)
            )
            assertEquals(name, emptyList<String>(), phone.writes)
        }
        for (name in listOf("bluetooth.switch", "dark")) {
            val phone = TestPhone(silent = true)
            assertEquals(
                listOf("$name.before failed no-answer", "done 1"),
                byHandLines(phone, name)
            )
            assertEquals(name, emptyList<String>(), phone.writes)
        }
    }

    @Test
    fun `a ringtone Android wouldn't accept is a failure and is never written`() {
        for ((type, why) in mapOf(null to "no-type", "text/plain" to "type-not-accepted")) {
            val phone = TestPhone().apply { toneType = type }
            assertEquals("ringtone failed $why", byHandLines(phone, "ringtone")[1])
            assertEquals(emptyList<String>(), phone.writes)
        }
    }

    @Test
    fun `each type of sound Android accepts is written`() {
        val types =
            listOf(
                "audio/mpeg",
                "application/ogg",
                "application/x-flac",
                "video/mp4",
                "application/mp4"
            )
        for (type in types) {
            val phone = TestPhone().apply { toneType = type }
            assertEquals("ringtone ok set", byHandLines(phone, "ringtone")[1])
        }
    }

    @Test
    fun `a phone with no ringtone is left alone`() {
        val phone = TestPhone().apply { tone = null }
        assertEquals(
            listOf("ringtone.before failed no-answer", "done 1"),
            byHandLines(phone, "ringtone")
        )
        assertEquals(emptyList<String>(), phone.writes)
    }

    @Test
    fun `a volume of 0 is never written`() {
        val phone = TestPhone().apply { Volume.entries.forEach { volumes[it] = 0 } }
        for (name in listOf("volume.ring", "volume.alarm", "volume.music")) {
            val lines = byHandLines(phone, name)
            assertEquals("$name.before ok 0", lines[0])
            assertTrue(lines[1], lines[1].startsWith("$name skipped "))
        }
        assertEquals(emptyList<String>(), phone.writes)
    }

    @Test
    fun `dark goes to the other and back from every mode`() {
        for (mode in NightMode.entries) {
            val phone = TestPhone().apply { night = mode }
            val other = if (mode == NightMode.YES) NightMode.NO else NightMode.YES
            byHandLines(phone, "dark")
            assertEquals(listOf("setNightMode $other", "setNightMode $mode"), phone.writes)
        }
    }

    @Test
    fun `a change of dark that the phone ignores is a refusal`() {
        val phone = object : TestPhone() {
            override fun setNightMode(mode: NightMode) = Unit
        }
        assertEquals("dark refused not-changed", byHandLines(phone, "dark")[1])
    }

    @Test
    fun `a hotspot already on is left on`() {
        val phone = TestPhone().apply { hotspot = true }
        val lines = byHandLines(phone, "hotspot")
        assertEquals("hotspot.before ok on", lines[0])
        assertTrue(lines[1], lines[1].startsWith("hotspot skipped "))
        assertEquals("hotspot.after ok on", lines[2])
        assertEquals(emptyList<String>(), phone.writes)
    }

    @Test
    fun `the hotspot is asked to stop whatever came of its start`() {
        val answers = mapOf(
            HotspotAnswer.NOT_ALLOWED to "refused not-allowed",
            HotspotAnswer.FAILED to "failed not-started",
            null to "failed no-answer"
        )
        for ((answer, expected) in answers) {
            val phone = object : TestPhone() {
                override fun startHotspot() = answer
            }
            assertEquals("hotspot $expected", byHandLines(phone, "hotspot")[1])
            assertEquals(listOf("stopHotspot"), phone.writes)
        }
    }

    @Test
    fun `a hotspot that won't stop is a failure`() {
        val phone = object : TestPhone() {
            override fun stopHotspot() = false
        }
        assertEquals(
            listOf("hotspot.before ok off", "hotspot failed not-stopped", "hotspot.after ok on"),
            byHandLines(phone, "hotspot").dropLast(1)
        )
    }

    @Test
    fun `a switch the phone answers false to has its own word`() {
        val phone = object : TestPhone() {
            override fun setWifi(on: Boolean) = false

            override fun setBluetooth(on: Boolean) = false

            override fun setTimeZoneAutomatic(automatic: Boolean) = false
        }
        assertEquals("wifi.switch refused answered-false", byHandLines(phone, "wifi.switch")[1])
        assertEquals(
            "bluetooth.switch failed answered-false",
            byHandLines(phone, "bluetooth.switch")[1]
        )
        assertEquals("timezone refused answered-false", byHandLines(phone, "timezone")[1])
    }

    @Test
    fun `nothing erases, resets, or clears, and each delete names the id its add returned`() {
        val phone = TestPhone()
        val before = phone.state()
        linesOf(phone)
        for (call in BY_HAND) byHandLines(phone, call.name)
        val bad = Regex("erase|reset|clear|wipe", RegexOption.IGNORE_CASE)
        assertEquals(emptyList<String>(), phone.asked.filter { bad in it })
        assertEquals(
            listOf(
                "removeNetwork 91",
                "deleteRow $BLOCKED/92 null",
                "removeRule rule-93",
                "deleteRow $CALL_LOG _id = 94"
            ),
            phone.deletes()
        )
        assertEquals(before, phone.state())
        val offered = Phone::class.java.methods.map { it.name }
        assertEquals(emptyList<String>(), offered.filter { bad in it })
    }
}

/** What a call by hand reads on a [TestPhone], what its line says, and every write it makes. */
private class Expected(val reading: String, val detail: String, vararg writes: String) {
    val writes = writes.toList()
}

private val EXPECTED = mapOf(
    "wifi.switch" to Expected("on", "set", "setWifi true"),
    "bluetooth.switch" to Expected("on", "set", "setBluetooth true"),
    "data.switch" to Expected("on", "set", "setMobileData true"),
    "volume.ring" to Expected("5", "set", "setVolume RING 5"),
    "volume.alarm" to Expected("6", "set", "setVolume ALARM 6"),
    "volume.music" to Expected("9", "set", "setVolume MUSIC 9"),
    "ringtone" to Expected(TONE, "set", "setRingtone $TONE"),
    "timezone" to Expected(
        "America/Anchorage,auto",
        "set",
        "setTimeZone America/Anchorage",
        "setTimeZoneAutomatic true"
    ),
    "dark" to Expected("custom", "changed", "setNightMode YES", "setNightMode CUSTOM"),
    "hotspot" to Expected("off", "started", "startHotspot", "stopHotspot")
)

/** Its first write leaves something else behind, and then fails when it [throws]. */
private class SpoiledPhone(private val throws: Boolean) : TestPhone() {
    private var spoiled = false

    private fun spoil(work: () -> Unit) {
        if (spoiled) return
        spoiled = true
        work()
        if (throws) error("555-0142")
    }

    override fun setWifi(on: Boolean) = super.setWifi(on).also { spoil { wifi = !on } }

    override fun setBluetooth(on: Boolean) =
        super.setBluetooth(on).also { spoil { bluetooth = !on } }

    override fun setMobileData(on: Boolean) = super.setMobileData(on).also { spoil { data = !on } }

    override fun setVolume(volume: Volume, index: Int) =
        super.setVolume(volume, index).also { spoil { volumes[volume] = 1 } }

    override fun setRingtone(address: String) =
        super.setRingtone(address).also { spoil { tone = null } }

    override fun setTimeZone(id: String) =
        super.setTimeZone(id).also { spoil { zone = Zone("Etc/UTC", false) } }

    override fun setNightMode(mode: NightMode) =
        super.setNightMode(mode).also { spoil { night = NightMode.AUTO } }

    override fun startHotspot() = super.startHotspot().also { spoil { } }
}

private fun byHandLines(phone: Phone, name: String): List<String> =
    buildList { probeByHand(phone, name) { add(it) } }
