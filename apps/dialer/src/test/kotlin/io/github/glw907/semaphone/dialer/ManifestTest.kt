package io.github.glw907.semaphone.dialer

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/** What LineageOS asks of the phone role's holder is in its `roles.xml:245-267`. */
class ManifestTest {
    private val main = manifest(File("src/main/AndroidManifest.xml"))
    private val debug = manifest(File("src/debug/AndroidManifest.xml"))

    private fun List<Element>.one(tag: String, name: String) =
        named(tag).single { it["name"] == name }

    private fun Element.actions() = inside("action").map { it["name"] }

    private fun Element.schemes() = inside("data").map { it["scheme"] }.filter(String::isNotEmpty)

    @Test
    fun aKeypadOpensWithNoNumberAndWithOne() {
        val dial = main.one("activity", ".PhoneActivity").inside("intent-filter")
            .filter { "android.intent.action.DIAL" in it.actions() }

        assertEquals(listOf(emptyList(), listOf("tel")), dial.map { it.schemes() })
        // Without it no other app's request is matched.
        assertTrue(
            dial.all { filter ->
                "android.intent.category.DEFAULT" in filter.inside("category").map { it["name"] }
            }
        )
    }

    @Test
    fun onlyTelecomCanConnectToTheCallServiceWhichShowsThePage() {
        val service = main.one("service", ".CallService")

        assertEquals("android.permission.BIND_INCALL_SERVICE", service["permission"])
        assertEquals("true", service["exported"])
        assertEquals(listOf("android.telecom.InCallService"), service.actions())
        assertEquals(
            listOf("android.telecom.IN_CALL_SERVICE_UI" to "true"),
            service.inside("meta-data").map { it["name"] to it["value"] }
        )
    }

    @Test
    fun nothingSaysThatOursRings() {
        assertTrue((main + debug).none { "RINGING" in it["name"] })
    }

    @Test
    fun onlyTheCallPageShowsOverTheLock() {
        val over = main.named("activity").filter { it["showWhenLocked"].isNotEmpty() }

        assertEquals(listOf(".CallActivity"), over.map { it["name"] })
        assertEquals("true", over.single()["turnScreenOn"])
        assertEquals("false", over.single()["exported"])
    }

    @Test
    fun theCallsRunApartFromTheListsAndTheKeeper() {
        fun process(tag: String, name: String) = main.one(tag, name)["process"]

        assertEquals(":call", process("activity", ".CallActivity"))
        assertEquals(":call", process("service", ".CallService"))
        assertEquals(":call", process("receiver", ".EndCallReceiver"))
        assertEquals("", process("activity", ".PhoneActivity"))
        assertEquals("", process("service", ".PageKeeper"))
    }

    @Test
    fun noOtherAppReachesTheKeeperOrEndsACall() {
        assertEquals("false", main.one("service", ".PageKeeper")["exported"])
        assertEquals("false", main.one("receiver", ".EndCallReceiver")["exported"])
    }

    @Test
    fun oursWaitsForTheFirstUnlock() {
        assertTrue(main.none { it["directBootAware"] == "true" })
    }

    @Test
    fun itAsksForWhatTheResearchListsAndNothingMore() {
        val asked = main.named("uses-permission")
            .map { it["name"].removePrefix("android.permission.") }

        assertEquals(
            listOf(
                "ANSWER_PHONE_CALLS",
                "CALL_PHONE",
                "POST_NOTIFICATIONS",
                "READ_CALL_LOG",
                "READ_CONTACTS",
                "READ_PHONE_STATE",
                "USE_FULL_SCREEN_INTENT",
                "WAKE_LOCK",
                "WRITE_CALL_LOG"
            ),
            asked
        )
    }

    @Test
    fun theProofRunsAServiceLikeTheRealOne() {
        fun Element.shape() = listOf(this["permission"], this["exported"], this["process"]) +
            actions() + inside("meta-data").map { it["name"] + it["value"] }

        assertEquals(
            main.one("service", ".CallService").shape(),
            debug.one("service", ".FaultyCallService").shape()
        )
    }

    @Test
    fun onlyTheCableCanBreakADebugBuild() {
        val receivers = debug.named("receiver")

        assertEquals(2, receivers.size)
        assertTrue(receivers.all { it["permission"] == "android.permission.DUMP" })
    }
}
