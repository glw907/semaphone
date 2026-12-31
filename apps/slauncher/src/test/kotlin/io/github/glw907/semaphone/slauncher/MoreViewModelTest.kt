package io.github.glw907.semaphone.slauncher

import io.github.glw907.semaphone.phone.InstalledApp
import io.github.glw907.semaphone.phone.TestApps
import io.github.glw907.semaphone.phone.TestLayoutSetting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MoreViewModelTest {
    private val apps = TestApps(listOf(app("Notes"), app("Bank"), app("Music"), app("Clock")))
    private val layoutSetting = TestLayoutSetting("home org.example.music Music")
    private val viewModel by lazy { MoreViewModel(apps, CurrentLayout(layoutSetting)) }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun theListIsAToZ() = runTest {
        watchState()

        assertEquals(listOf("Bank", "Clock", "Notes"), names())
    }

    @Test
    fun capitalsAndAccentsDoNotChangeTheOrder() {
        val installed = listOf("Zoo", "eBook", "Étude", "Fax", "Atlas").map(::app)

        assertEquals(
            listOf("Atlas", "eBook", "Étude", "Fax", "Zoo"),
            moreApps(installed, STARTING_LAYOUT).map(NamedApp::name)
        )
    }

    @Test
    fun twoAppsWithOneNameAreBothListed() {
        val installed = listOf(InstalledApp("b", "Notes"), InstalledApp("a", "Notes"))

        assertEquals(
            listOf(NamedApp("a", "Notes"), NamedApp("b", "Notes")),
            moreApps(installed, STARTING_LAYOUT)
        )
    }

    @Test
    fun theFirstScreensAppsAndTheHiddenOnesAreLeftOut() = runTest {
        watchState()
        layoutSetting.text.value = "home org.example.bank Bank\nhide org.example.clock"

        assertEquals(listOf("Music", "Notes"), names())
    }

    @Test
    fun aNameFromTheLayoutReplacesTheAppsOwnAndSetsItsPlace() = runTest {
        watchState()
        layoutSetting.text.value = "home org.example.music Music\nname org.example.bank Savings"

        assertEquals(listOf("Clock", "Notes", "Savings"), names())
    }

    @Test
    fun theListFollowsThePhonesApps() = runTest {
        watchState()
        apps.installed.value += app("Maps")
        assertEquals(listOf("Bank", "Clock", "Maps", "Notes"), names())

        apps.installed.value = emptyList()
        assertEquals(emptyList<String>(), names())
    }

    @Test
    fun theStateIsEmptyUntilSomeoneWatches() = assertNull(viewModel.state.value)

    private fun TestScope.watchState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }
    }

    private fun names() = viewModel.state.value?.map(NamedApp::name)

    private fun app(name: String) = InstalledApp("org.example.${name.lowercase()}", name)
}
