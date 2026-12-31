package io.github.glw907.semaphone.probe

import org.junit.Assert.assertEquals
import org.junit.Test

class ComponentsTest {
    @Test
    fun `its one component is exported, and only the shell can start it`() {
        val components = manifestElements().filter { it.parentNode.nodeName == "application" }
        assertEquals(listOf("activity .Run"), components.map { "${it.tagName} ${it["name"]}" })
        assertEquals("true", components.single()["exported"])
        assertEquals("android.permission.DUMP", components.single()["permission"])
    }
}
