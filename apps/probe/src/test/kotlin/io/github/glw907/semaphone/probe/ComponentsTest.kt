package io.github.glw907.semaphone.probe

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

class ComponentsTest {
    private val application = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(File("src/main/AndroidManifest.xml"))
        .getElementsByTagName("application").item(0) as Element

    @Test
    fun `its one component is exported, and only the shell can start it`() {
        val inside = application.childNodes
        val components = (0 until inside.length).map { inside.item(it) }.filterIsInstance<Element>()
        assertEquals(listOf("activity .Run"), components.map { "${it.tagName} ${it["name"]}" })
        assertEquals("true", components.single()["exported"])
        assertEquals("android.permission.DUMP", components.single()["permission"])
    }
}

private operator fun Element.get(attribute: String) = getAttribute("android:$attribute")
