package io.github.glw907.semaphone.report

import android.net.TestUri
import java.io.File
import java.io.FileNotFoundException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class TokenTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun theLaptopMayWrite() {
        checkCaller(holdsDump = true)
        checkWrite("/token", "w")
    }

    @Test
    fun aCallerWithoutDumpIsRefused() {
        val provider = object : TokenProvider() {
            override fun callerHoldsDump() = false
        }
        assertThrows(SecurityException::class.java) {
            provider.openFile(TestUri("/token"), "w")
        }
    }

    @Test
    fun openFileIsRefusedForEveryModeButW() {
        for (mode in listOf("r", "rw", "wa", "rwt", "wt", "")) {
            assertThrows(mode, FileNotFoundException::class.java) {
                TokenProvider().openFile(TestUri("/token"), mode)
            }
        }
    }

    @Test
    fun openFileIsRefusedForEveryOtherPath() {
        for (path in listOf("", "/", "/other", "/token/more")) {
            assertThrows(path, FileNotFoundException::class.java) {
                TokenProvider().openFile(TestUri(path), "w")
            }
        }
    }

    @Test
    fun everyOtherCallIsRefused() {
        val provider = TokenProvider()
        val token = TestUri("/token")
        val refused = UnsupportedOperationException::class.java
        assertThrows(refused) { provider.query(token, null, null, null, null) }
        assertThrows(refused) { provider.insert(token, null) }
        assertThrows(refused) { provider.update(token, null, null, null) }
        assertThrows(refused) { provider.delete(token, null, null) }
        assertThrows(refused) { provider.call("read", null, null) }
    }

    @Test
    fun aTokenIsReadWithoutItsLineEnd() = assertEquals(TOKEN, readToken(holding("$TOKEN\n")))

    @Test
    fun noFileIsNoToken() = assertNull(readToken(File(folder.root, "token")))

    @Test
    fun whatIsNotAFineGrainedTokenIsNoToken() {
        for (text in listOf("", "ghp_made_up", "github_pat_", "$TOKEN\r\nX-Other: 1", "$TOKEN é")) {
            assertNull(text, readToken(holding(text)))
        }
    }

    private fun holding(text: String) = folder.newFile().apply { writeText(text) }
}
