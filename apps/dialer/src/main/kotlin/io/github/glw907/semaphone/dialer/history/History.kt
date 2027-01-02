package io.github.glw907.semaphone.dialer.history

import kotlinx.coroutines.flow.Flow

/** The phone's record of calls. */
internal interface History {
    /**
     * Sends at once an entry for each person, unknown number, and hidden call, the latest first,
     * then all of them again at each change. It sends null when Phone may not read the calls.
     */
    val entries: Flow<List<Entry>?>

    /** Takes LineageOS's missed-call notice away. Soon after, no missed call is new any more. */
    fun clearMissedNotice()
}
