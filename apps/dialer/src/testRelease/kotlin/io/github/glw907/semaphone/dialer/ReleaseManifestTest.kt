package io.github.glw907.semaphone.dialer

import org.junit.Assert.assertEquals
import org.junit.Test

/** A release holds none of what `src/debug` adds for the proof. */
class ReleaseManifestTest {
    private val ours = mergedManifest()
        .filter { it["name"].startsWith("io.github.glw907.semaphone.dialer.") }

    private fun names(tag: String) =
        ours.named(tag).map { it["name"].removePrefix("io.github.glw907.semaphone.dialer.") }

    @Test
    fun theOnlyReceiverHangsUpFromTheNotice() {
        assertEquals(listOf("EndCallReceiver"), names("receiver"))
    }

    @Test
    fun theServicesAreTheOnesThatCannotBeBroken() {
        assertEquals(listOf("CallService", "PageKeeper"), names("service"))
    }

    @Test
    fun noClassOfTheProofIsInTheApp() {
        val proof = listOf(
            "CallFaultReceiver",
            "ListsFaultReceiver",
            "FaultyCallService",
            "line.FakeLineReceiver",
            "line.FakeLineService"
        )
        for (name in proof) {
            val found = runCatching { Class.forName("io.github.glw907.semaphone.dialer.$name") }
            assertEquals(name, true, found.exceptionOrNull() is ClassNotFoundException)
        }
    }
}
