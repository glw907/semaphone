package io.github.glw907.semaphone.design.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import io.github.glw907.semaphone.design.Colors
import io.github.glw907.semaphone.design.DarkColors
import io.github.glw907.semaphone.design.LightColors
import io.github.glw907.semaphone.design.Times
import io.github.glw907.semaphone.design.pressTint
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/**
 * Holds `apps/theme`, which sets LineageOS's named colors and its four animations between apps, to
 * the colors and the fade of this module.
 *
 * `system-colors.txt` lists LineageOS's names, without `system_` in front or `_light` and `_dark`
 * behind.
 */
class ThemeTest {
    private val res = File("../theme/src/main/res")
    private val names = File("../theme/system-colors.txt").readLines()
    private val leftOut = setOf("scrim", "shadow") // LineageOS's black stays.
    private val themed = names - leftOut
    private val theme = colorsInTheme()

    /** LineageOS's four animations between apps. The page that fades is the one on top. */
    private val fades = mapOf(
        "task_open_enter" to fade(from = 0, to = 1, onTop = true),
        "task_open_exit" to fade(from = 1, to = 1),
        "task_close_enter" to fade(from = 1, to = 1),
        "task_close_exit" to fade(from = 1, to = 0, onTop = true)
    )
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
    fun theThemeHoldsThoseColorsAndTheFourAnimationsAndNothingElse() {
        val files = res.walk().filter { it.isFile }.map { it.toRelativeString(res) }
        val expected = fades.keys.map { "anim/$it.xml" } + "values/colors.xml"
        assertEquals(expected.sorted(), files.toList().sorted())
    }

    /** Naming every attribute leaves no room for a movement, a delay, or a rounded corner. */
    @Test
    fun eachAnimationOnlyFadesAndLastsAsLongAsAPageChange() {
        for ((name, fade) in fades) {
            val animation = rootOf("anim/$name.xml")
            assertEquals(name, "alpha", animation.tagName)
            assertEquals(name, 0, animation.getElementsByTagName("*").length)
            val attributes = (0 until animation.attributes.length)
                .map { animation.attributes.item(it) }
                .filter { it.nodeName != "xmlns:android" }
                .associate { it.nodeName to it.nodeValue }
            val expected = mapOf("android:duration" to Times.FADE.toString()) + fade
            assertEquals(name, expected, attributes)
        }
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

    private fun fade(from: Int, to: Int, onTop: Boolean = false) = buildMap {
        put("android:fromAlpha", "$from")
        put("android:toAlpha", "$to")
        if (onTop) put("android:zAdjustment", "top")
    }

    private fun rootOf(file: String): Element = DocumentBuilderFactory
        .newInstance()
        .newDocumentBuilder()
        .parse(File(res, file))
        .documentElement

    private fun colorsInTheme(): List<Pair<String, String>> {
        val resources = rootOf("values/colors.xml")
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
 * Our color for one of LineageOS's names. The first branch that fits wins, so the order counts.
 *
 * A raised surface gets the panel's color, because LineageOS draws its tiles and dialogs as boxes,
 * and a box needs an edge.
 */
private fun Colors.forName(name: String): Color = when {
    name == "inverse_surface" -> mainText

    name in setOf("inverse_on_surface", "inverse_primary") ||
        (name.startsWith("text_") && "inverse" in name) -> background

    name in setOf("on_surface", "on_background", "on_shade_inactive") -> mainText

    name in setOf("on_surface_variant", "on_shade_inactive_variant", "outline", "control_normal") ||
        name.startsWith("palette_key_color_neutral") -> secondText

    name in setOf("outline_variant", "shade_disabled") -> line

    name.startsWith("on_") -> background

    name in setOf("error", "error_container", "error_dim", "palette_key_color_error") -> ochre

    name in setOf("surface_container_high", "surface_container_highest") ||
        name in setOf("surface_variant", "shade_inactive") ||
        name.startsWith("surface_effect_") -> panel

    name in setOf("background", "overview_background", "widget_background", "under_surface") ||
        (name.startsWith("surface") && name != "surface_tint") -> background

    name == "control_highlight" -> pressTint

    else -> wisteria
}
