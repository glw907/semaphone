package io.github.glw907.semaphone.phone

import org.junit.Assert.assertEquals
import org.junit.Test

class AppsTest {
    @Test
    fun eachAppIsListedByTheNameOfItsIcon() = assertEquals(
        listOf(InstalledApp("org.example.notes", "Notes")),
        installedApps(listOf(AppIcon("org.example.notes", "Main", "Notes")))
    )

    @Test
    fun anAppWithTwoIconsIsListedOnceByItsFirst() = assertEquals(
        listOf(InstalledApp("org.example.mail", "Mail")),
        installedApps(
            listOf(
                AppIcon("org.example.mail", "Main", "Mail"),
                AppIcon("org.example.mail", "Contacts", "Contacts")
            )
        )
    )

    @Test
    fun anAppThatTurnedItsIconOffIsLeftOut() = assertEquals(
        emptyList<InstalledApp>(),
        installedApps(
            listOf(AppIcon("org.example.hidden", "android.app.AppDetailsActivity", "Hidden"))
        )
    )
}
