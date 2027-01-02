package io.github.glw907.semaphone.slauncher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.glw907.semaphone.design.first.AppName
import io.github.glw907.semaphone.phone.Apps
import io.github.glw907.semaphone.phone.InstalledApp
import java.text.Collator
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MoreViewModel(apps: Apps, currentLayout: CurrentLayout) : ViewModel() {
    /** The names on More, top to bottom. It is null until the apps have been read. */
    val state: StateFlow<List<AppName>?> =
        combine(apps.installed, currentLayout.layout, ::moreApps)
            .stateIn(viewModelScope, WhileSubscribed(5_000), initialValue = null)
}

/** The apps that are neither on the first screen nor hidden, A to Z in the phone's language. */
fun moreApps(installed: List<InstalledApp>, layout: Layout): List<AppName> {
    val elsewhere = layout.firstScreen.map(NamedApp::packageName) + layout.hidden
    return installed
        .filter { it.packageName !in elsewhere }
        .map { AppName(it.packageName, layout.names[it.packageName] ?: it.name) }
        // Two apps with one name keep their order from one reading to the next.
        .sortedWith(compareBy(Collator.getInstance(), AppName::name).thenBy(AppName::id))
}
