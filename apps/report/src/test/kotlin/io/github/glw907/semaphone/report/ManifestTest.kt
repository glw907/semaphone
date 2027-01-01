package io.github.glw907.semaphone.report

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

class ManifestTest {
    private val elements = elements()

    @Test
    fun theAppAsksForTheInternetAndNothingElse() = assertEquals(
        listOf("android.permission.INTERNET"),
        elements.filter { it.tagName.startsWith("uses-permission") }.map { it["name"] }
    )

    @Test
    fun noBackupHoldsTheToken() =
        assertEquals("false", elements.single { it.tagName == "application" }["allowBackup"])

    @Test
    fun dumpGuardsTheTokensReadingAndItsWriting() {
        val provider = elements.single { it.tagName == "provider" }
        assertEquals(".TokenProvider", provider["name"])
        assertEquals("android.permission.DUMP", provider["readPermission"])
        assertEquals("android.permission.DUMP", provider["writePermission"])
        // Each of these could open a way around the two permissions.
        assertEquals("", provider["grantUriPermissions"])
        assertEquals(0, provider.getElementsByTagName("*").length)
    }

    private fun elements(): List<Element> {
        val all = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/AndroidManifest.xml"))
            .getElementsByTagName("*")
        return (0 until all.length).map { all.item(it) as Element }
    }

    private operator fun Element.get(attribute: String) = getAttribute("android:$attribute")
}
