package io.github.glw907.semaphone.catalog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CatalogScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<CatalogActivity>()

    private fun open(name: String) = compose.onNodeWithText(name).performClick()

    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    /** The page on top has [title]. */
    private fun assertShows(title: String) = compose.onNodeWithText(title).assertIsDisplayed()

    @Test
    fun backGoesThroughAPagesStackThenTheCatalogs() {
        open("Stack")
        open("Two pages")
        assertShows("Lisbon")
        back()
        assertShows("Cities")
        back()
        assertShows("Two pages")
        back()
        assertShows("Catalog")
        back()
        assertTrue(compose.activity.isFinishing)
    }

    @Test
    fun theOpenPageIsTheSameAfterTheActivityIsMadeAgain() {
        open("Stack")
        open("One page")
        assertShows("Cities")
        compose.activityRule.scenario.recreate()
        assertShows("Cities")
        back()
        assertShows("Two pages")
    }

    @Test
    fun noTwoPagesOfAGroupShareAName() {
        for (group in Group.entries) {
            val names = group.pages.map { it.name }
            assertEquals(group.name, names.distinct(), names)
        }
    }
}
