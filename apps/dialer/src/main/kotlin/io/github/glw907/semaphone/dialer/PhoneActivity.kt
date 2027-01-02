package io.github.glw907.semaphone.dialer

import android.content.Intent
import android.os.Bundle
import android.telephony.PhoneNumberUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.glw907.semaphone.design.Page
import io.github.glw907.semaphone.design.fadeInAndOut
import io.github.glw907.semaphone.design.setUpBars

/** The lists: recent calls, people, and the keypad. It never shows over the lock screen. */
class PhoneActivity : ComponentActivity() {
    private val guard by lazy { ListsGuard.of(applicationContext) }
    private var toDial by mutableStateOf<ToDial?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        guard.inFront(true)
        setUpBars()
        fadeInAndOut()
        // A page that comes back keeps what was typed since the link filled the keypad.
        if (savedInstanceState == null) toDial = toDial(intent)
        setContent { Page { PhonePages(toDial) } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        toDial(intent)?.let { toDial = it }
    }

    override fun onStart() {
        super.onStart()
        guard.inFront(true)
    }

    override fun onStop() {
        super.onStop()
        guard.inFront(false)
    }
}

/**
 * Another app asked for the keypad. Each request is new, even for the same number.
 *
 * @param number what to fill it with, or nothing. It is never called from here.
 */
internal class ToDial(val number: String)

private fun toDial(intent: Intent): ToDial? {
    val link = intent.data?.takeIf { it.scheme == "tel" }
    return when {
        link != null -> ToDial(dialable(link.schemeSpecificPart.orEmpty()))
        intent.action == Intent.ACTION_DIAL -> ToDial("")
        else -> null
    }
}

/** A link's number, as it would be typed. What follows it, such as `;phone-context=`, goes. */
internal fun dialable(link: String): String {
    val number = link.replace(Regex(";[A-Za-z].*"), "")
    return PhoneNumberUtils.stripSeparators(PhoneNumberUtils.convertKeypadLettersToDigits(number))
}
