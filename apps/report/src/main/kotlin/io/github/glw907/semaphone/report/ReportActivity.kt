package io.github.glw907.semaphone.report

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.fadeInAndOut
import io.github.glw907.semaphone.design.setUpBars
import kotlinx.coroutines.Dispatchers

/** The app's one page. */
class ReportActivity : ComponentActivity() {
    private val report: ReportViewModel by viewModels({
        withoutLaunchExtras(defaultViewModelCreationExtras)
    }) {
        viewModelFactory {
            initializer {
                ReportViewModel(
                    createSavedStateHandle(),
                    AndroidPhone(applicationContext),
                    HttpsGitHub(),
                    Dispatchers.IO
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpBars()
        fadeInAndOut()
        setContent { Page { ReportScreen(report) } }
    }
}

/**
 * Leaves out what the app that opened the page sent along. A saved state starts from it, so any app
 * could otherwise put its words in a public report.
 */
internal fun withoutLaunchExtras(given: CreationExtras): CreationExtras =
    MutableCreationExtras(given).apply { set(DEFAULT_ARGS_KEY, Bundle()) }
