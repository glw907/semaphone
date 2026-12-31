package io.github.glw907.semaphone.slauncher

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Stands in for Android's main thread, which a view model runs on. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainThread : TestWatcher() {
    override fun starting(description: Description) =
        Dispatchers.setMain(UnconfinedTestDispatcher())

    override fun finished(description: Description) = Dispatchers.resetMain()
}

/** Watches [state] until the test ends, as a screen would. */
@OptIn(ExperimentalCoroutinesApi::class)
fun TestScope.watch(state: Flow<*>) {
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { state.collect {} }
}
