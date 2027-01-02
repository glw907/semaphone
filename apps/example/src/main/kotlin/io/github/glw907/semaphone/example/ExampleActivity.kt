package io.github.glw907.semaphone.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.fadeInAndOut
import io.github.glw907.semaphone.design.setUpBars

/** The app to copy: a list, a page of choices that it opens, and two questions. */
class ExampleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpBars()
        fadeInAndOut()
        val people = (application as ExampleApp).people
        setContent { Page { ExamplePages(people) } }
    }
}
