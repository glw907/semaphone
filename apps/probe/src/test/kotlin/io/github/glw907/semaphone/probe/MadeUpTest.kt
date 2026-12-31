package io.github.glw907.semaphone.probe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MadeUpTest {
    @Test
    fun `a blocked entry is deleted by the address its add returned`() {
        val phone = TestPhone()
        val before = phone.state()
        assertEquals(
            listOf("blocked.madeup ok added-and-removed"),
            callLines(phone, "blocked.madeup")
        )
        assertEquals(listOf("addRow $BLOCKED", "deleteRow $BLOCKED/91 null"), phone.writes)
        assertEquals(before, phone.state())
    }

    @Test
    fun `a call log row is deleted by a where that holds only its id`() {
        val phone = TestPhone()
        val before = phone.state()
        assertEquals(
            listOf("calllog.madeup ok added-and-removed"),
            callLines(phone, "calllog.madeup")
        )
        assertEquals(listOf("addRow $CALL_LOG", "deleteRow $CALL_LOG _id = 91"), phone.writes)
        assertEquals(before, phone.state())
    }

    @Test
    fun `a network is marked for use and removed by the id its add returned`() {
        val phone = TestPhone()
        val before = phone.state()
        assertEquals(
            listOf("wifi.madeup ok added-and-removed"),
            callLines(phone, "wifi.madeup")
        )
        assertEquals(listOf("addNetwork", "enableNetwork 91", "removeNetwork 91"), phone.writes)
        assertEquals(before, phone.state())
    }

    @Test
    fun `a rule is removed by the id its add returned, and it was off and named Run`() {
        val phone = TestPhone().apply { rules["own"] = rule("Quiet") }
        val before = phone.state()
        var added: Rule? = null
        val watched = object : Phone by phone {
            override fun addRule(rule: Rule) = phone.addRule(rule).also { added = rule }
        }
        assertEquals(listOf("quiet.rule ok added-and-removed"), callLines(watched, "quiet.rule"))
        val rule = checkNotNull(added)
        assertEquals("io.github.glw907.semaphone.probe.Run", rule.activity)
        assertEquals(OWN_PACKAGE, rule.packageName)
        assertFalse(rule.enabled)
        assertTrue(rule.name, rule.name.matches(MADE_UP_VALUE))
        assertEquals(listOf("addRule $rule", "removeRule rule-91"), phone.writes)
        assertEquals(before, phone.state())
    }

    @Test
    fun `the phone offers no way to turn a rule on`() {
        val offered = Phone::class.java.methods.map { it.name }.toSet()
        assertEquals(
            setOf("rules", "addRule", "removeRule"),
            offered.filter { "rule" in it.lowercase() }.toSet()
        )
    }

    @Test
    fun `the made-up call is an old one that went out and lasted no time`() {
        lateinit var row: Map<String, String>
        val phone = object : TestPhone() {
            override fun addRow(table: String, values: Map<String, String>): String? {
                row = values
                return super.addRow(table, values)
            }
        }
        callLines(phone, "calllog.madeup")
        assertTrue(row.getValue("number").matches(MADE_UP_VALUE))
        assertEquals(
            mapOf(
                "type" to "2",
                "duration" to "0",
                "date" to "946684800000",
                "new" to "0",
                "is_read" to "1"
            ),
            row - "number"
        )
    }

    @Test
    fun `a network's name fits in the 32 bytes Wi-Fi allows`() {
        lateinit var given: String
        val phone = object : TestPhone() {
            override fun addNetwork(name: String): Int? {
                given = name
                return super.addNetwork(name)
            }
        }
        callLines(phone, "wifi.madeup")
        assertTrue(given, given.matches(MADE_UP_VALUE))
        assertTrue(given, given.length <= 32)
    }

    @Test
    fun `an add that fails makes no delete`() {
        for (name in ITEMS) {
            val phone = NoAddPhone { null }
            assertEquals(listOf("$name failed not-added"), callLines(phone, name))
            assertEquals(name, emptyList<String>(), phone.writes)
        }
    }

    @Test
    fun `an add that throws makes no delete`() {
        for (name in ITEMS) {
            val phone = NoAddPhone { throw SecurityException("555-0142") }
            assertEquals(
                listOf("$name refused java.lang.SecurityException"),
                callLines(phone, name)
            )
            assertEquals(name, emptyList<String>(), phone.writes)
        }
    }

    @Test
    fun `an answer that holds no new id makes no delete`() {
        for (table in mapOf("blocked.madeup" to BLOCKED, "calllog.madeup" to CALL_LOG)) {
            val answers = listOf("/-1", "/0", "", "/", "/x", "/3/4").map { table.value + it }
            for (answer in answers + "3" + "content://org.example.other/3") {
                val phone = NoAddPhone { answer }
                assertEquals(
                    answer,
                    listOf("${table.key} failed not-added"),
                    callLines(phone, table.key)
                )
                assertEquals(answer, emptyList<String>(), phone.writes)
            }
        }
    }

    @Test
    fun `an item read back without the made-up value is left alone and named by its id`() {
        for ((name, id) in ITEMS_AND_IDS) {
            val phone = ChangedPhone()
            assertEquals(listOf("$name failed left $id value-differs"), callLines(phone, name))
            assertEquals(name, emptyList<String>(), phone.deletes())
        }
    }

    @Test
    fun `a network listed with a second name, or not at all, is left alone`() {
        for (others in listOf(listOf("Example Home Wi-Fi"), null)) {
            val phone = object : TestPhone() {
                override fun networkNames(id: Int) =
                    others?.let { super.networkNames(id) + it }.orEmpty()
            }
            assertEquals(
                listOf("wifi.madeup failed left 91 value-differs"),
                callLines(phone, "wifi.madeup")
            )
            assertEquals(emptyList<String>(), phone.deletes())
        }
    }

    @Test
    fun `an item that can't be read back is left alone and named by its id`() {
        for ((name, id) in ITEMS_AND_IDS) {
            val phone = object : TestPhone() {
                override fun valuesIn(row: Row, column: String) = error("555-0142")

                override fun networkNames(id: Int) = error("555-0142")

                override fun rules() = error("555-0142")
            }
            assertEquals(
                listOf("$name failed left $id java.lang.IllegalStateException"),
                callLines(phone, name)
            )
            assertEquals(name, emptyList<String>(), phone.deletes())
        }
    }

    @Test
    fun `an item the phone won't remove is named by its id`() {
        for ((name, id) in ITEMS_AND_IDS) {
            val stuck = object : TestPhone() {
                override fun deleteRow(row: Row) = 0

                override fun removeNetwork(id: Int) = false

                override fun removeRule(id: String) = false
            }
            assertEquals(listOf("$name failed left $id not-removed"), callLines(stuck, name))
            val refusing = object : TestPhone() {
                override fun deleteRow(row: Row) = throw SecurityException()

                override fun removeNetwork(id: Int) = throw SecurityException()

                override fun removeRule(id: String) = throw SecurityException()
            }
            assertEquals(
                listOf("$name refused left $id java.lang.SecurityException"),
                callLines(refusing, name)
            )
        }
    }

    @Test
    fun `a network the phone won't mark for use is still removed`() {
        val no = object : TestPhone() {
            override fun enableNetwork(id: Int) = false
        }
        assertEquals(listOf("wifi.madeup failed not-used"), callLines(no, "wifi.madeup"))
        assertEquals(listOf("removeNetwork 91"), no.deletes())
        val refusing = object : TestPhone() {
            override fun enableNetwork(id: Int) = throw SecurityException()
        }
        assertEquals(
            listOf("wifi.madeup refused java.lang.SecurityException"),
            callLines(refusing, "wifi.madeup")
        )
        assertEquals(listOf("removeNetwork 91"), refusing.deletes())
    }

    @Test
    fun `a run first removes its own rules that an earlier run left, and no other`() {
        val phone = TestPhone().apply {
            rules["left"] = rule("semaphone-probe-abc")
            rules["name"] = rule("Quiet")
            rules["inside"] = rule("My semaphone-probe-abc")
            rules["package"] = rule("semaphone-probe-abc", "org.example.other")
            rules["none"] = rule("semaphone-probe-abc", "")
        }
        val lines = linesOf(phone)
        assertEquals("quiet.rule.left ok 1", lines[1])
        assertEquals("removeRule left", phone.writes.first())
        assertEquals(setOf("name", "inside", "package", "none"), phone.rules.keys)
    }

    @Test
    fun `a left rule that won't go is named, and the others still go`() {
        val phone = object : TestPhone() {
            override fun removeRule(id: String) = when (id) {
                "stuck" -> false
                "refused" -> throw SecurityException()
                else -> super.removeRule(id)
            }
        }
        for (id in listOf("stuck", "refused", "loose")) phone.rules[id] = rule("semaphone-probe-a")
        assertEquals(
            listOf("quiet.rule.left failed left stuck refused"),
            callLines(phone, "quiet.rule.left")
        )
        assertEquals(setOf("stuck", "refused"), phone.rules.keys)
    }
}

private val MADE_UP_VALUE = Regex("semaphone-probe-[a-z]{12}")

private val ITEMS_AND_IDS = mapOf(
    "blocked.madeup" to "91",
    "calllog.madeup" to "91",
    "wifi.madeup" to "91",
    "quiet.rule" to "rule-91"
)
val ITEMS = ITEMS_AND_IDS.keys

private fun rule(name: String, packageName: String = OWN_PACKAGE) =
    Rule(name, packageName, Run::class.java.name, enabled = false)

/** Adds nothing. An add of a row gets [answer], and any other gets no id. */
private class NoAddPhone(private val answer: () -> String?) : TestPhone() {
    override fun addRow(table: String, values: Map<String, String>) = answer()

    override fun addNetwork(name: String): Int? = answer().let { null }

    override fun addRule(rule: Rule) = answer()
}

/** Has another value in each new item than the one it was given. */
private class ChangedPhone : TestPhone() {
    override fun valuesIn(row: Row, column: String) = listOf("555-0142")

    override fun networkNames(id: Int) = listOf("Example Home Wi-Fi")

    override fun rules() = super.rules().mapValues { it.value.copy(name = "Quiet") }
}
