package io.github.glw907.semaphone.slauncher

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.glw907.semaphone.design.ChoiceGroup
import io.github.glw907.semaphone.design.ChoiceLine
import io.github.glw907.semaphone.design.PreviewPage
import io.github.glw907.semaphone.design.SettingsPage
import io.github.glw907.semaphone.phone.MORNING_HOURS
import io.github.glw907.semaphone.phone.STARTING_MORNING
import java.time.LocalTime

/** The page where the owner picks the hour that ends "Until morning". It stays open after a tap. */
@Composable
fun MorningScreen(viewModel: MorningViewModel, modifier: Modifier = Modifier) {
    val chosen by viewModel.chosen.collectAsStateWithLifecycle()
    chosen?.let { MorningScreen(it, viewModel::choose, modifier) }
}

@Composable
internal fun MorningScreen(
    chosen: LocalTime,
    onChoose: (LocalTime) -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsPage("Morning starts", modifier, longTitle = true) {
        ChoiceGroup {
            for (hour in MORNING_HOURS) {
                ChoiceLine(timeText(hour), hour == chosen, onChoose = { onChoose(hour) })
            }
        }
    }
}

@Composable
private fun MorningPreviewPage(dark: Boolean) =
    PreviewPage(dark) { MorningScreen(STARTING_MORNING, onChoose = {}) }

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun MorningPreview() = MorningPreviewPage(dark = false)

@Preview(widthDp = 411, heightDp = 914)
@Composable
private fun MorningNightPreview() = MorningPreviewPage(dark = true)
