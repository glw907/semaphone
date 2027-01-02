package io.github.glw907.semaphone.design.choices

/** What became of the last tap on a line. The line that was tapped says it, and nothing pops up. */
sealed interface LineStatus {
    data object None : LineStatus

    /** Work is going on. A gray [word], such as "Joining…", is at the right. Taps do nothing. */
    data class Waiting(val word: String) : LineStatus

    /** A gray [word], such as "Copied", stays at the right until the person leaves the page. */
    data class Done(val word: String) : LineStatus

    /**
     * It didn't work, or the line needs something before a form can be saved. The [note] takes the
     * place of the line's own, in ochre. It says what happened, then what to do. The page scrolls
     * to it only when a tap on "Save" gave it.
     */
    data class Failed(val note: String) : LineStatus
}
