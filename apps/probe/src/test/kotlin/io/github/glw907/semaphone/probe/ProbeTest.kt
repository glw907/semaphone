package io.github.glw907.semaphone.probe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProbeTest {
    @Test
    fun `each read has a line when the phone answers`() {
        assertEquals(
            listOf(
                "wifi.read ok on",
                "wifi.scan ok started",
                "wifi.scan.read ok 7",
                "wifi.saved.read ok 3",
                "bluetooth.read ok on",
                "bluetooth.paired.read ok 2",
                "data.read ok on",
                "data.used.read ok some",
                "hotspot.config.read ok answered",
                "sim.list.read ok 1",
                "blocked.read ok 4",
                "blocked.unknown.read ok on",
                "wificalling.read ok on",
                "dark.read ok custom",
                "timezone.auto.read ok auto",
                "battery.health.read ok 91",
                "storage.read ok some",
                "device.imei.read ok answered",
                "device.serial.read ok answered"
            ),
            readLines(TestPhone())
        )
    }

    @Test
    fun `each read has a line when the answer is off or none`() {
        val expected = mapOf(
            "wifi.read" to "ok off",
            "wifi.scan" to "failed not-started",
            "bluetooth.read" to "ok off",
            "data.read" to "ok off",
            "data.used.read" to "ok none",
            "hotspot.config.read" to "failed no-answer",
            "blocked.unknown.read" to "ok off",
            "wificalling.read" to "ok off",
            "timezone.auto.read" to "ok manual",
            "storage.read" to "ok none",
            "device.imei.read" to "failed no-answer",
            "device.serial.read" to "failed no-answer"
        )
        val lines = readLines(TestPhone(yes = false)).filter { nameIn(it) in expected }
        assertEquals(expected.map { "${it.key} ${it.value}" }, lines)
    }

    @Test
    fun `a call that gets no answer is a failure`() {
        val lines = readLines(TestPhone(silent = true)).filter { it.endsWith("no-answer") }
        assertEquals(
            listOf(
                "bluetooth.read failed no-answer",
                "bluetooth.paired.read failed no-answer",
                "blocked.read failed no-answer",
                "dark.read failed no-answer",
                "battery.health.read failed no-answer"
            ),
            lines
        )
    }

    @Test
    fun `each read has a line when the phone refuses`() {
        assertEquals(
            READS.keys.map { "$it refused java.lang.SecurityException" },
            readLines(TestPhone(throws = ::SecurityException))
        )
    }

    @Test
    fun `each read has a line when the call fails`() {
        assertEquals(
            READS.keys.map { "$it failed java.lang.IllegalStateException" },
            readLines(TestPhone(throws = ::IllegalStateException))
        )
    }

    @Test
    fun `a call the phone doesn't have is a failure, and the run goes on`() {
        assertEquals(
            READS.keys.map { "$it failed java.lang.NoSuchMethodError" },
            readLines(TestPhone(throws = ::NoSuchMethodError))
        )
    }

    @Test
    fun `the first lines give each permission's grant`() {
        val phone = TestPhone(
            grants = mapOf(
                "android.permission.READ_CALL_LOG" to true,
                "android.permission.SET_TIME_ZONE" to false
            )
        )
        assertEquals(
            listOf(
                "permission.READ_CALL_LOG ok granted",
                "permission.SET_TIME_ZONE refused not-granted"
            ),
            linesOf(phone).take(2)
        )
    }

    @Test
    fun `a run whose permissions can't be read says so and goes on`() {
        val lines = linesOf(TestPhone(throws = ::IllegalStateException))
        assertEquals("permissions failed java.lang.IllegalStateException", lines.first())
        assertEquals(CALLS.size + 2, lines.size)
    }

    @Test
    fun `the last line counts the lines before it`() {
        val lines = linesOf(TestPhone())
        assertEquals(1 + CALLS.size + REWRITES.size, lines.size - 1)
        assertEquals("done ${lines.size - 1}", lines.last())
        assertEquals(1, lines.count { it.startsWith("done") })
    }

    @Test
    fun `an empty run still ends`() {
        assertEquals(listOf("done 0"), linesOf(TestPhone(grants = emptyMap()), emptyList()))
    }

    @Test
    fun `no line holds a name, a number, or an address`() {
        val throwers = listOf<((String) -> Throwable)?>(
            null,
            ::SecurityException,
            ::IllegalStateException,
            ::NoSuchMethodError
        )
        for (throws in throwers) {
            val lines = linesOf(TestPhone(throws))
            for (line in lines) {
                assertTrue(line, PRIVATE.none { it in line })
            }
            for (line in lines.filter { it.split(" ")[1] != "skipped" }) {
                assertTrue(line, line.substringAfterLast(" ").matches(SAFE_DETAIL))
            }
        }
    }
}

/** A count of up to three digits, a word this app chose, or the class of an exception. */
private val SAFE_DETAIL = Regex(
    "[0-9]{1,3}|on|off|some|none|auto|manual|custom|started|answered|granted|same|" +
        "added-and-removed|" +
        "java\\.lang\\.[A-Za-z]+"
)

fun linesOf(phone: Phone, calls: List<Call> = CALLS): List<String> =
    buildList { probe(phone, calls) { add(it) } }

/** The lines of one [call] by itself. */
fun callLines(phone: Phone, call: Call): List<String> =
    linesOf(phone, listOf(call)).drop(1).dropLast(1)

fun callLines(phone: Phone, name: String) = callLines(phone, CALLS.single { it.name == name })

fun nameIn(line: String) = line.substringBefore(" ")

private fun readLines(phone: Phone) = linesOf(phone).filter { nameIn(it) in READS }
