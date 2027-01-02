package io.github.glw907.semaphone.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

/** Holds the tokens to a copy of the values in `docs/design-rules.md`, and the XML to them. */
class TokensTest {
    @Test
    fun theLightColorsAreTheRules() = assertEquals(
        mapOf(
            "background" to "#DFD9D1",
            "panel" to "#EAE4DD",
            "mainText" to "#1F1C19",
            "secondText" to "#47423C",
            "faintText" to "#625C55",
            "arrow" to "#7E7870",
            "wisteria" to "#614B73",
            "ochre" to "#6A4F13"
        ),
        inRules(LightColors)
    )

    @Test
    fun theDarkColorsAreTheRules() = assertEquals(
        mapOf(
            "background" to "#151310",
            "panel" to "#221F1C",
            "mainText" to "#D0CDCA",
            "secondText" to "#AEABA6",
            "faintText" to "#918D87",
            "arrow" to "#6B6660",
            "wisteria" to "#C3AED4",
            "ochre" to "#D3B178"
        ),
        inRules(DarkColors)
    )

    @Test
    fun aLineIsTheArrowColorAt45Percent() {
        for (colors in listOf(LightColors, DarkColors)) {
            assertEquals(hex(colors.arrow), hex(colors.line))
            // Alpha is kept in 255 steps, so 45 percent can't be met exactly.
            assertEquals(0.45f, colors.line.alpha, 1 / 255f)
        }
    }

    @Test
    fun androidsBackgroundsAreTheKotlinOnes() {
        assertEquals(hex(LightColors.background), backgroundIn("values"))
        assertEquals(hex(DarkColors.background), backgroundIn("values-night"))
    }

    @Test
    fun anActivityFadesAsLongAsAPage() {
        assertEquals(150, Times.FADE)
        for (name in listOf("page_fade_in", "page_fade_out", "page_stay")) {
            val duration = resource("anim/$name.xml").getAttribute("android:duration")
            assertEquals(name, "${Times.FADE}", duration)
        }
    }

    @Test
    fun theOtherTimesAreTheRules() {
        assertEquals(300, Times.SETTLE)
        assertEquals(120, Times.SHORTEST_MOVE)
        assertEquals(100, Times.TINT)
        assertEquals(1000, Times.TAP_GUARD)
        assertEquals(500f, Times.Flick.value)
    }

    @Test
    fun theNormalSizesAreTheRules() = assertEquals(
        mapOf(
            "name" to "28 on 36",
            "day" to "25",
            "reading" to "23 on 36",
            "talk" to "23 on 34",
            "small" to "20 on 30",
            "note" to "20 on 28",
            "rows" to "60, 86, 120",
            "widestPanel" to "292"
        ),
        inRules(NormalSizes)
    )

    @Test
    fun theLargerSizesAreTheRules() = assertEquals(
        mapOf(
            "name" to "34 on 42",
            "day" to "30",
            "reading" to "27.5 on 42",
            "talk" to "27.5 on 39",
            "small" to "24 on 34",
            "note" to "24 on 33",
            "rows" to "72, 102, 142",
            "widestPanel" to "312"
        ),
        inRules(LargerSizes)
    )

    @Test
    fun onlyANameIsMedium() {
        for (sizes in listOf(NormalSizes, LargerSizes)) {
            assertEquals(FontWeight.Medium, sizes.name.fontWeight)
            val others = listOf(sizes.day, sizes.reading, sizes.talk, sizes.small, sizes.note)
            assertEquals(setOf<FontWeight?>(null), others.map { it.fontWeight }.toSet())
        }
    }

    private fun inRules(colors: Colors) = mapOf(
        "background" to hex(colors.background),
        "panel" to hex(colors.panel),
        "mainText" to hex(colors.mainText),
        "secondText" to hex(colors.secondText),
        "faintText" to hex(colors.faintText),
        "arrow" to hex(colors.arrow),
        "wisteria" to hex(colors.wisteria),
        "ochre" to hex(colors.ochre)
    )

    private fun inRules(sizes: Sizes) = mapOf(
        "name" to inRules(sizes.name),
        "day" to inRules(sizes.day),
        "reading" to inRules(sizes.reading),
        "talk" to inRules(sizes.talk),
        "small" to inRules(sizes.small),
        "note" to inRules(sizes.note),
        "rows" to listOf(sizes.oneRow, sizes.twoRows, sizes.threeRows).joinToString { inRules(it) },
        "widestPanel" to inRules(sizes.widestPanel)
    )

    /** A size as the rules write it, such as "28 on 36", or "25" with no line. */
    private fun inRules(style: TextStyle): String = listOf(style.fontSize, style.lineHeight)
        .filter { it.isSp }
        .joinToString(" on ") { inRules(it.value) }

    private fun inRules(size: Dp): String = inRules(size.value)

    private fun inRules(number: Float): String = "$number".removeSuffix(".0")

    /** The color without its alpha, as the rules write it. */
    private fun hex(color: Color): String = "#%06X".format(color.toArgb() and 0xFFFFFF)

    private fun backgroundIn(folder: String): String {
        val colors = resource("$folder/colors.xml").getElementsByTagName("color")
        return (0 until colors.length)
            .map { colors.item(it) as Element }
            .single { it.getAttribute("name") == "background" }
            .textContent
    }

    private fun resource(path: String): Element = DocumentBuilderFactory
        .newInstance()
        .newDocumentBuilder()
        .parse(File("src/main/res/$path"))
        .documentElement
}
