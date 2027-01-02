package io.github.glw907.semaphone.example

import android.app.Application
import kotlinx.coroutines.MainScope

/** Holds what outlives the activity. The pages are given [people], and tests give their own. */
internal open class ExampleApp : Application() {
    open val people: People by lazy { MadeUpPeople(MainScope()) }
}
