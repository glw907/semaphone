package io.github.glw907.semaphone.slauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import io.github.glw907.semaphone.design.Page

/** Quiet's page, which is still empty. Android refuses a do-not-disturb rule that names no page. */
class QuietActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Page {} }
    }
}
