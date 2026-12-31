package io.github.glw907.semaphone.phone

import android.app.Notification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Which apps have a missed call or an unread text. */
interface MissedMarks {
    /** Sends the marked packages at once, then again each time one gains or loses its mark. */
    val packages: Flow<Set<String>>
}

/**
 * The marks [MissedListener] finds. None show until Slauncher is allowed to read notifications,
 * which the laptop tool does.
 */
class PhoneMissedMarks : MissedMarks {
    override val packages: Flow<Set<String>> = markedPackages
}

/** Shared by the whole process, because Android starts the listener and never hands it over. */
internal val markedPackages = MutableStateFlow(emptySet<String>())

/** The parts of a notification that say whether it is a missed call or a text. */
data class Notice(val packageName: String, val channel: String?, val category: String?)

/**
 * The app that [notice] marks, or null when it is no missed call or text. A mail, a voicemail, or a
 * message in another chat app marks nothing.
 *
 * @param callApp the package that handles calls, null on a phone with none.
 * @param textApp the package that handles texts, null on a phone with none.
 */
fun markedPackage(notice: Notice, callApp: String?, textApp: String?): String? {
    val missedCall =
        when (notice.packageName) {
            callApp ->
                notice.category == Notification.CATEGORY_MISSED_CALL ||
                    notice.channel == LINEAGE_MISSED_CALLS

            ANDROID_CALLS -> notice.channel == ANDROID_MISSED_CALLS

            else -> false
        }
    val text = notice.packageName == textApp && notice.category == Notification.CATEGORY_MESSAGE
    return when {
        missedCall -> callApp
        text -> textApp
        else -> null
    }
}

/** LineageOS's Phone app sets no category, so its channel is the only sign of a missed call. */
private const val LINEAGE_MISSED_CALLS = "phone_missed_call"

/** The part of Android that reports a missed call itself when the Phone app doesn't. */
private const val ANDROID_CALLS = "com.android.server.telecom"
private const val ANDROID_MISSED_CALLS = "TelecomMissedCalls"
