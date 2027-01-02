package io.github.glw907.semaphone.design.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import io.github.glw907.semaphone.design.Colors
import io.github.glw907.semaphone.design.DarkColors
import io.github.glw907.semaphone.design.LightColors
import io.github.glw907.semaphone.design.pressTint
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/**
 * Holds `apps/theme`, which sets LineageOS's named colors, to the colors of this module.
 *
 * `system-colors.txt` lists LineageOS's names, without `system_` in front or `_light` and `_dark`
 * behind.
 */
class ThemeTest {
    private val names = File("../theme/system-colors.txt").readLines()
    private val leftOut = setOf("scrim", "shadow") // LineageOS's black stays.
    private val themed = names - leftOut
    private val theme = colorsInTheme()
    private val sets = mapOf("light" to LightColors, "dark" to DarkColors)

    @Test
    fun theListHoldsEachOfLineageOSsNamesOnce() {
        assertEquals(94, names.size)
        assertEquals(names.toSet().size, names.size)
        assertTrue(names.containsAll(leftOut))
    }

    @Test
    fun eachNameIsSetForLightAndDarkAndNoOtherIs() {
        val expected = themed.flatMap { name -> sets.keys.map { "system_${name}_$it" } }
        assertEquals(expected.sorted(), theme.map { it.first }.sorted())
    }

    @Test
    fun theThemeSetsNothingButThoseColors() {
        val res = File("../theme/src/main/res")
        val files = res.walk().filter { it.isFile }.map { it.toRelativeString(res) }
        assertEquals(listOf("values/colors.xml"), files.toList())
    }

    @Test
    fun eachColorIsTheOneItsNameCallsFor() {
        val values = theme.toMap()
        for ((set, colors) in sets) {
            for (name in themed) {
                val value = values["system_${name}_$set"]
                assertEquals("$name, $set", hex(colors.forName(name)), value)
            }
        }
    }

    @Test
    fun wordsCanBeReadOnTheColorTheyAreNamedFor() {
        val words = themed.filter { it.startsWith("on_") }
        for ((set, colors) in sets) {
            for (name in words) {
                val ground = groundOf(name)
                val contrast = contrast(colors.forName(name), colors.forName(ground))
                assertTrue("$name on $ground, $set: $contrast", contrast >= 4.5f)
            }
        }
    }

    /** `on_primary` is for words on `primary`, and so is `on_primary_variant` where it exists. */
    private fun groundOf(name: String): String {
        val ground = name.removePrefix("on_")
        return if (ground in names) ground else ground.removeSuffix("_variant")
    }

    private fun contrast(one: Color, other: Color): Float {
        assertEquals("only a solid color has a contrast", 2f, one.alpha + other.alpha)
        val (darker, lighter) = listOf(one.luminance(), other.luminance()).sorted()
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    private fun colorsInTheme(): List<Pair<String, String>> {
        val resources = DocumentBuilderFactory
            .newInstance()
            .newDocumentBuilder()
            .parse(File("../theme/src/main/res/values/colors.xml"))
            .documentElement
        val children = (0 until resources.childNodes.length).map { resources.childNodes.item(it) }
        return children.filterIsInstance<Element>().map {
            assertEquals("color", it.tagName)
            it.getAttribute("name") to it.textContent
        }
    }

    /** The color as the theme writes it, with its alpha only when it has one. */
    private fun hex(color: Color): String = if (color.alpha == 1f) {
        "#%06X".format(color.toArgb() and 0xFFFFFF)
    } else {
        "#%08X".format(color.toArgb())
    }
}

/**
 * Our color for one of LineageOS's names. The first line that fits wins, so the order counts.
 *
 * A raised surface gets the panel's color, because LineageOS draws its tiles and dialogs as boxes,
 * and a box needs an edge.
 */
private fun Colors.forName(name: String): Color = when {
    name == "inverse_surface" -> mainText
    name in setOf("inverse_on_surface", "inverse_primary") -> background
    name.startsWith("text_") && "inverse" in name -> background
    name in setOf("on_surface", "on_background", "on_shade_inactive") -> mainText
    name in setOf("on_surface_variant", "on_shade_inactive_variant") -> secondText
    name in setOf("outline", "control_normal") -> secondText
    name.startsWith("palette_key_color_neutral") -> secondText
    name in setOf("outline_variant", "shade_disabled") -> line
    name.startsWith("on_") -> background
    name in setOf("error", "error_container", "error_dim", "palette_key_color_error") -> ochre
    name.startsWith("surface_container_high") || name.startsWith("surface_effect_") -> panel
    name in setOf("surface_variant", "shade_inactive") -> panel
    name in setOf("background", "overview_background", "widget_background") -> background
    name == "under_surface" -> background
    name.startsWith("surface") && name != "surface_tint" -> background
    name == "control_highlight" -> pressTint
    else -> wisteria
}
