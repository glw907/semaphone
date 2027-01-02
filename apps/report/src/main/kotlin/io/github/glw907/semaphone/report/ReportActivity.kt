package io.github.glw907.semaphone.report

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.fadeInAndOut
import io.github.glw907.semaphone.design.setUpBars
import io.github.glw907.semaphone.design.stack.PageStack
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.Serializable

/** Names the app's one page in its stack. */
@Serializable
internal data object ReportPage : NavKey

/** Holds the app's one page. */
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
        setContent {
            val stack = remember { mutableStateListOf(ReportPage) }
            // The page's ViewModel is made here and not in the stack, so that the guard covers it.
            Page { PageStack(stack) { ReportScreen(report) } }
        }
    }
}

/**
 * Leaves out what the app that opened the page sent along. A saved state starts from it, so any app
 * could otherwise put its words in a public report.
 */
internal fun withoutLaunchExtras(given: CreationExtras): CreationExtras =
    MutableCreationExtras(given).apply { set(DEFAULT_ARGS_KEY, Bundle()) }
