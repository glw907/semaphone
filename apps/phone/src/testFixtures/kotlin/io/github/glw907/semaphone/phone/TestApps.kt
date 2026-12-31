package io.github.glw907.semaphone.phone

import kotlinx.coroutines.flow.MutableStateFlow

/** An [Apps] with the apps a test names, which keeps the packages it opened. */
class TestApps(installed: List<InstalledApp>) : Apps {
    override val installed = MutableStateFlow(installed)
    val opened = mutableListOf<String>()

    override fun open(packageName: String): Boolean {
        if (installed.value.none { it.packageName == packageName }) return false
        opened += packageName
        return true
    }
}
