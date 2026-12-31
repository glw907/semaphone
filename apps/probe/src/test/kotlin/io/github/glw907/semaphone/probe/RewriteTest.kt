package io.github.glw907.semaphone.probe

import org.junit.Assert.assertEquals
import org.junit.Test

private val SETTING = Setting(SettingTable.SYSTEM, "screen_off_timeout")
private val CALL = Rewrite("screen.off", SETTING)

class RewriteTest {
    @Test
    fun `each call writes to its setting the value it read`() {
        for ((name, setting) in REWRITES) {
            val phone = TestPhone()
            val first = phone.settings.toMap()
            callLines(phone, name)
            val written = "writeSetting ${setting.key} ${first.getValue(setting)}"
            assertEquals(name, listOf(written), phone.writes)
            assertEquals(name, first, phone.settings)
        }
    }

    @Test
    fun `each setting has its line and its restore line`() {
        val lines = linesOf(TestPhone())
        for (name in REWRITES.keys) {
            assertEquals(
                listOf("$name ok same", "$name.restore ok same"),
                lines.filter { nameIn(it) == name || nameIn(it) == "$name.restore" }
            )
        }
    }

    @Test
    fun `a setting with no value is skipped and never written`() {
        val phone = TestPhone().apply { settings.clear() }
        val lines = linesOf(phone)
        for (name in REWRITES.keys) {
            assertEquals(
                listOf("$name skipped it has no value yet, and a write would create one"),
                lines.filter { nameIn(it) == name || nameIn(it) == "$name.restore" }
            )
        }
        assertEquals(emptyList<String>(), phone.writes.filter { nameIn(it) == "writeSetting" })
        assertEquals(emptyMap<Setting, String>(), phone.settings)
    }

    @Test
    fun `a write that throws and spoils the value is put back`() {
        val phone = SpoilingPhone(spoiled = 1) { throw SecurityException("555-0142") }
        assertEquals(
            listOf(
                "screen.off refused java.lang.SecurityException",
                "screen.off.restore ok written-back"
            ),
            callLines(phone, CALL)
        )
        assertEquals("107", phone.settings[SETTING])
    }

    @Test
    fun `a write that is refused changes nothing, and the restore line says so`() {
        val phone = object : TestPhone() {
            override fun writeSetting(setting: Setting, value: String) = throw SecurityException()
        }
        assertEquals(
            listOf("screen.off refused java.lang.SecurityException", "screen.off.restore ok same"),
            callLines(phone, CALL)
        )
    }

    @Test
    fun `a value that differs afterward gets the first reading back`() {
        val phone = SpoilingPhone(spoiled = 1) { true }
        assertEquals(
            listOf("screen.off failed differs", "screen.off.restore ok written-back"),
            callLines(phone, CALL)
        )
        assertEquals(List(2) { "writeSetting screen_off_timeout 107" }, phone.writes)
        assertEquals("107", phone.settings[SETTING])
    }

    @Test
    fun `a value that can't be read after the write gets the first reading back`() {
        val phone = object : TestPhone() {
            var reads = 0

            // The read after the write fails, and so does the restore's first one.
            override fun setting(setting: Setting) =
                if (++reads in 2..3) error("555-0142") else super.setting(setting)
        }
        assertEquals(
            listOf(
                "screen.off failed java.lang.IllegalStateException",
                "screen.off.restore ok written-back"
            ),
            callLines(phone, CALL)
        )
        assertEquals(List(2) { "writeSetting screen_off_timeout 107" }, phone.writes)
    }

    @Test
    fun `a restore that doesn't take is a failure`() {
        val phone = SpoilingPhone(spoiled = 2) { true }
        assertEquals(
            listOf("screen.off failed differs", "screen.off.restore failed differs"),
            callLines(phone, CALL)
        )
    }

    @Test
    fun `a restore that throws or is refused is a failure`() {
        for (error in listOf(IllegalStateException("555-0142"), SecurityException("555-0142"))) {
            val phone = SpoilingPhone(spoiled = 2) { throw error }
            assertEquals(
                "screen.off.restore failed ${error.javaClass.name}",
                callLines(phone, CALL).last()
            )
        }
    }

    @Test
    fun `a write the phone didn't store is a failure`() {
        val phone = object : TestPhone() {
            override fun writeSetting(setting: Setting, value: String) = false
        }
        assertEquals(
            listOf("screen.off failed not-written", "screen.off.restore ok same"),
            callLines(phone, CALL)
        )
    }
}

/** Stores another value for the first [spoiled] writes, and answers each of those by [answer]. */
private class SpoilingPhone(private var spoiled: Int, private val answer: () -> Boolean) :
    TestPhone() {
    override fun writeSetting(setting: Setting, value: String): Boolean {
        super.writeSetting(setting, value)
        if (spoiled-- <= 0) return true
        settings[setting] = "1"
        return answer()
    }
}
