package io.github.glw907.semaphone.slauncher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LayoutTest {
    @Test
    fun aLayoutKeepsItsOrderNamesAndHiddenApps() {
        val text =
            """
            home org.example.phone Phone
            home org.example.music My Music

            name org.example.maps Trail Maps
            hide org.example.clock
            """.trimIndent()

        assertEquals(
            Layout(
                firstScreen =
                    listOf(
                        NamedApp("org.example.phone", "Phone"),
                        NamedApp("org.example.music", "My Music")
                    ),
                names = mapOf("org.example.maps" to "Trail Maps"),
                hidden = setOf("org.example.clock")
            ),
            parseLayout(text)
        )
    }

    @Test
    fun sixAppsAreAllowedAndSevenAreRefused() {
        assertEquals(6, parseLayout(layoutOf(6))?.firstScreen?.size)
        assertNull(parseLayout(layoutOf(7)))
    }

    @Test
    fun aLayoutWithNoFirstScreenAppIsRefused() {
        assertNull(parseLayout(""))
        assertNull(parseLayout("hide org.example.clock"))
    }

    @Test
    fun oneWrongLineRefusesTheWholeLayout() {
        for (line in listOf("show org.example.a A", "home org.example.a", "name", "hide a b")) {
            assertNull(line, parseLayout("${layoutOf(1)}\n$line"))
        }
    }

    @Test
    fun anAppOnTheFirstScreenTwiceIsRefused() {
        assertNull(parseLayout("home org.example.a One\nhome org.example.a Two"))
    }

    @Test
    fun anAppNamedTwiceIsRefused() {
        val names = "name org.example.maps Maps\nname org.example.maps Trails"
        assertNull(parseLayout("${layoutOf(1)}\n$names"))
    }

    private fun layoutOf(apps: Int) =
        (1..apps).joinToString("\n") { "home org.example.app$it App $it" }
}
