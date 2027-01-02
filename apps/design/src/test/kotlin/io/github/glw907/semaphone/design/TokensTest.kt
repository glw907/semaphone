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
    fun theLightColorsAreTheRules() = assertColors(
        LightColors,
        background = "#DFD9D1",
        panel = "#EAE4DD",
        mainText = "#1F1C19",
        secondText = "#47423C",
        faintText = "#625C55",
        arrow = "#7E7870",
        wisteria = "#614B73",
        ochre = "#6A4F13"
    )

    @Test
    fun theDarkColorsAreTheRules() = assertColors(
        DarkColors,
        background = "#151310",
        panel = "#221F1C",
        mainText = "#D0CDCA",
        secondText = "#AEABA6",
        faintText = "#918D87",
        arrow = "#6B6660",
        wisteria = "#C3AED4",
        ochre = "#D3B178"
    )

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
        assertEquals(500f, FlickSpeed.value)
    }

    @Test
    fun theNormalSizesAreTheRules() = assertSizes(
        NormalSizes,
        name = "28 on 36",
        day = "25",
        reading = "23 on 36",
        talk = "23 on 34",
        small = "20 on 30",
        note = "20 on 28",
        rows = "60, 86, 120",
        widestPanel = "292"
    )

    @Test
    fun theLargerSizesAreTheRules() = assertSizes(
        LargerSizes,
        name = "34 on 42",
        day = "30",
        reading = "27.5 on 42",
        talk = "27.5 on 39",
        small = "24 on 34",
        note = "24 on 33",
        rows = "72, 102, 142",
        widestPanel = "312"
    )

    @Test
    fun onlyANameIsMedium() {
        for (sizes in listOf(NormalSizes, LargerSizes)) {
            assertEquals(FontWeight.Medium, sizes.name.fontWeight)
            val others = listOf(sizes.day, sizes.reading, sizes.talk, sizes.small, sizes.note)
            assertEquals(setOf<FontWeight?>(null), others.map { it.fontWeight }.toSet())
        }
    }

    private fun assertColors(
        colors: Colors,
        background: String,
        panel: String,
        mainText: String,
        secondText: String,
        faintText: String,
        arrow: String,
        wisteria: String,
        ochre: String
    ) {
        assertEquals(background, hex(colors.background))
        assertEquals(panel, hex(colors.panel))
        assertEquals(mainText, hex(colors.mainText))
        assertEquals(secondText, hex(colors.secondText))
        assertEquals(faintText, hex(colors.faintText))
        assertEquals(arrow, hex(colors.arrow))
        assertEquals(arrow, hex(colors.line))
        // Alpha is kept in 255 steps, so 45 percent can't be met exactly.
        assertEquals(0.45f, colors.line.alpha, 1 / 255f)
        assertEquals(wisteria, hex(colors.wisteria))
        assertEquals(ochre, hex(colors.ochre))
    }

    private fun assertSizes(
        sizes: Sizes,
        name: String,
        day: String,
        reading: String,
        talk: String,
        small: String,
        note: String,
        rows: String,
        widestPanel: String
    ) {
        assertEquals(name, inRules(sizes.name))
        assertEquals(day, inRules(sizes.day))
        assertEquals(reading, inRules(sizes.reading))
        assertEquals(talk, inRules(sizes.talk))
        assertEquals(small, inRules(sizes.small))
        assertEquals(note, inRules(sizes.note))
        val heights = listOf(sizes.oneRow, sizes.twoRows, sizes.threeRows)
        assertEquals(rows, heights.joinToString { inRules(it) })
        assertEquals(widestPanel, inRules(sizes.widestPanel))
    }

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
