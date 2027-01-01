package io.github.glw907.semaphone.report

import android.os.Bundle
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.viewmodel.MutableCreationExtras
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Test

class LaunchTest {
    @Test
    fun whatAnotherAppSendsNeverReachesTheSavedWords() {
        val sent = Bundle()
        val given = MutableCreationExtras().apply { set(DEFAULT_ARGS_KEY, sent) }
        val kept = withoutLaunchExtras(given)[DEFAULT_ARGS_KEY]
        assertNotNull(kept)
        assertNotSame(sent, kept)
    }
}
