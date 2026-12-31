package io.github.glw907.semaphone.phone

import kotlinx.coroutines.flow.MutableStateFlow

/** A [LayoutSetting] that a test sets. */
class TestLayoutSetting(text: String?) : LayoutSetting {
    override val text = MutableStateFlow(text)
}
