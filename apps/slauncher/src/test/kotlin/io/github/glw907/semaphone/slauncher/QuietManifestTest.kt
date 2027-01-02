package io.github.glw907.semaphone.slauncher

import android.service.quicksettings.TileService
import io.github.glw907.semaphone.phone.QuietChoice
import io.github.glw907.semaphone.phone.TestQuiet
import java.io.File
import java.time.Instant
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

private const val PACKAGE = "io.github.glw907.semaphone.slauncher"

/** What Android needs from the manifest before it takes Quiet's rule and ends it on time. */
class QuietManifestTest {
    private val manifest =
        DocumentBuilderFactory
            .newInstance()
            .newDocumentBuilder()
            .parse(File("src/main/AndroidManifest.xml"))
            .documentElement

    @Test
    fun quietMayUseTheRuleTheAlarmAndThePhonesStart() = assertTrue(
        manifest.all("uses-permission").map { it.android("name") }.containsAll(
            listOf(
                "android.permission.ACCESS_NOTIFICATION_POLICY",
                "android.permission.USE_EXACT_ALARM",
                "android.permission.RECEIVE_BOOT_COMPLETED"
            )
        )
    )

    @Test
    fun theAlarmReachesItsReceiverBeforeTheFirstUnlock() =
        assertWorksLocked(part("receiver", quietParts.alarmReceiver.name))

    @Test
    fun thePhonesStartReachesItsReceiverBeforeAndAfterTheFirstUnlock() {
        val receiver = part("receiver", QuietAtStart::class.java.name)

        assertWorksLocked(receiver)
        assertEquals(
            setOf(
                "android.intent.action.LOCKED_BOOT_COMPLETED",
                "android.intent.action.BOOT_COMPLETED"
            ),
            receiver.actions().toSet()
        )
    }

    @Test
    fun theRuleNamesAPageThatIsDeclaredAndEnabled() {
        val quiet = TestQuiet(quietParts)
        quiet.turnOn(QuietChoice.MORNING, until = Instant.ofEpochSecond(1_798_718_400))

        assertEquals(QuietActivity::class.java.name, quiet.rule?.page)
        assertEquals("semaphone://quiet/morning/1798718400", quiet.rule?.address)
        assertEnabled(part("activity", QuietActivity::class.java.name))
    }

    @Test
    fun thePanelAloneMayUseTheSwitch() {
        val tile = part("service", QuietTile::class.java.name)

        assertEquals("android.permission.BIND_QUICK_SETTINGS_TILE", tile.android("permission"))
        assertEquals("true", tile.android("exported"))
        assertEquals(listOf(TileService.ACTION_QS_TILE), tile.actions())
        assertEquals("Quiet", tile.android("label"))
        assertEquals("@drawable/ic_quiet", tile.android("icon"))
        assertEnabled(tile)
    }

    @Test
    fun aLongPressOnTheSwitchFindsQuietsPage() = assertEquals(
        listOf(TileService.ACTION_QS_TILE_PREFERENCES),
        part("activity", QuietActivity::class.java.name).actions()
    )

    /**
     * With the package's affinity, a tap on the switch would open Quiet over the first screen and
     * not over the app the person was in.
     */
    @Test
    fun quietOpensInATaskOfItsOwn() {
        val affinity = part("activity", QuietActivity::class.java.name).android("taskAffinity")

        assertNotEquals("", affinity)
        assertNotEquals(PACKAGE, affinity)
        assertNotEquals("$PACKAGE.debug", affinity)
    }

    @Test
    fun noOtherAppCanReachQuietsParts() = listOf(
        part("activity", QuietActivity::class.java.name),
        part("receiver", QuietAlarm::class.java.name),
        part("receiver", QuietAtStart::class.java.name)
    ).forEach { assertEquals("false", it.android("exported")) }

    private fun part(tag: String, className: String): Element =
        manifest.all(tag).single { PACKAGE + it.android("name") == className }

    private fun assertWorksLocked(receiver: Element) {
        assertEquals("true", receiver.android("directBootAware"))
        assertEnabled(receiver)
    }

    /** A part is enabled unless the manifest says otherwise. */
    private fun assertEnabled(part: Element) = assertNotEquals("false", part.android("enabled"))

    private fun Element.all(tag: String): List<Element> =
        getElementsByTagName(tag).let { found -> List(found.length) { found.item(it) as Element } }

    private fun Element.actions() = all("action").map { it.android("name") }

    private fun Element.android(name: String): String = getAttribute("android:$name")
}
