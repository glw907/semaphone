package io.github.glw907.semaphone.example

import android.app.Application
import kotlinx.coroutines.MainScope

/** Holds what outlives the activity. The pages are given [people], and a test gives them its own. */
internal open class ExampleApp : Application() {
    open val people: People by lazy { MadeUpPeople(MainScope()) }
}
