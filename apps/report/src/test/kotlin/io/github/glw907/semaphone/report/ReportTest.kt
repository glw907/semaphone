package io.github.glw907.semaphone.report

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportTest {
    private val versions = TestPhone().versions()

    @Test
    fun theFirstLineIsTheTitleAndOnlyTheTwoVersionsAreAdded() = assertEquals(
        """{"title":"The alarm was quiet","body":"The alarm was quiet\u000aTwice this week.""" +
            """\u000a\u000aLineageOS: built 2026-12-30, Android 17\u000aSlauncher: 0.1 (1)"}""",
        issue("The alarm was quiet\nTwice this week.", versions)
    )

    @Test
    fun blankLinesAboveTheWordsAreNotTheTitle() =
        assertTitled("Too quiet", " \n\nToo quiet \nReally")

    @Test
    fun aTitleIsCutAtGitHubsLimitAndTheBodyIsWhole() {
        assertTitled("a".repeat(256), "a".repeat(256))
        assertTitled("a".repeat(255) + "…", "a".repeat(257))
        assertTitled("a".repeat(254) + "…", "a".repeat(254) + "\uD83D\uDE00" + "a")
        val body = """"body":"${"a".repeat(257)}\u000a"""
        assertTrue(issue("a".repeat(257), versions).contains(body))
    }

    @Test
    fun typedMarksCannotEndTheText() =
        assertTitled("""a\", \"labels\": [\"b\"] \\ c""", """a", "labels": ["b"] \ c""")

    @Test
    fun theTokenIsNeverInTheReport() {
        val gitHub = TestGitHub()
        send("Too quiet", TestPhone(), gitHub)
        assertEquals(TOKEN, gitHub.requests.single().token)
        assertFalse(gitHub.requests.single().issue.contains(TOKEN))
    }

    private fun assertTitled(title: String, typed: String) = assertEquals(
        title,
        issue(typed, versions).substringBetween("""{"title":"""", """","body":""")
    )

    private fun String.substringBetween(start: String, end: String) =
        substringAfter(start).substringBefore(end)
}
