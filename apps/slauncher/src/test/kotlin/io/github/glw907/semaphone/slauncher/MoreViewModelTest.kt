package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.design.first.AppName
import io.github.glw907.semaphone.phone.InstalledApp
import io.github.glw907.semaphone.phone.TestApps
import io.github.glw907.semaphone.phone.TestLayoutSetting
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MoreViewModelTest {
    @get:Rule
    val mainThread = MainThread()

    private val apps = TestApps(listOf(app("Notes"), app("Bank"), app("Music"), app("Clock")))
    private val layoutSetting = TestLayoutSetting("home org.example.music Music")
    private val viewModel by lazy { MoreViewModel(apps, CurrentLayout(layoutSetting)) }

    @Test
    fun theListIsAToZ() = runTest {
        watch(viewModel.state)

        assertEquals(listOf("Bank", "Clock", "Notes"), names())
    }

    @Test
    fun capitalsAndAccentsDoNotChangeTheOrder() {
        val installed = listOf("Zoo", "eBook", "Étude", "Fax", "Atlas").map(::app)

        assertEquals(
            listOf("Atlas", "eBook", "Étude", "Fax", "Zoo"),
            moreApps(installed, STARTING_LAYOUT).map(AppName::name)
        )
    }

    @Test
    fun twoAppsWithOneNameAreBothListed() {
        val installed = listOf(InstalledApp("b", "Notes"), InstalledApp("a", "Notes"))

        assertEquals(
            listOf(AppName("a", "Notes"), AppName("b", "Notes")),
            moreApps(installed, STARTING_LAYOUT)
        )
    }

    @Test
    fun theFirstScreensAppsAndTheHiddenOnesAreLeftOut() = runTest {
        watch(viewModel.state)
        layoutSetting.text.value = "home org.example.bank Bank\nhide org.example.clock"

        assertEquals(listOf("Music", "Notes"), names())
    }

    @Test
    fun aNameFromTheLayoutReplacesTheAppsOwnAndSetsItsPlace() = runTest {
        watch(viewModel.state)
        layoutSetting.text.value = "home org.example.music Music\nname org.example.bank Savings"

        assertEquals(listOf("Clock", "Notes", "Savings"), names())
    }

    @Test
    fun theListFollowsThePhonesApps() = runTest {
        watch(viewModel.state)
        apps.installed.value += app("Maps")
        assertEquals(listOf("Bank", "Clock", "Maps", "Notes"), names())

        apps.installed.value = emptyList()
        assertEquals(emptyList<String>(), names())
    }

    @Test
    fun theStateIsEmptyUntilSomeoneWatches() = assertNull(viewModel.state.value)

    private fun names() = viewModel.state.value?.map(AppName::name)

    private fun app(name: String) = InstalledApp("org.example.${name.lowercase()}", name)
}
