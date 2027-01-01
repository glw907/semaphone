package io.github.glw907.semaphone.report

/** What the phone runs, as the report names it. */
data class Versions(val lineage: String, val slauncher: String)

/** GitHub refuses a longer title. */
private const val LONGEST_TITLE = 256

/**
 * The body of GitHub's request for a new issue. Its title is the first line of [typed], and it
 * holds the typed words and the two [versions] and nothing else.
 */
internal fun issue(typed: String, versions: Versions): String {
    val words = typed.trim()
    val body = "$words\n\nLineageOS: ${versions.lineage}\nSlauncher: ${versions.slauncher}"
    return """{"title":${jsonText(title(words))},"body":${jsonText(body)}}"""
}

private fun title(words: String): String {
    val line = words.lineSequence().first().trim()
    if (line.length <= LONGEST_TITLE) return line
    // An emoji is two characters, and the cut can fall between them.
    return line.take(LONGEST_TITLE - 1).trimEnd(Char::isHighSurrogate) + "…"
}

/** Written here because Android's own JSON class is only an empty copy in a test. */
private fun jsonText(text: String): String = buildString {
    append('"')
    for (char in text) {
        when {
            char == '"' || char == '\\' -> append('\\').append(char)
            char < ' ' -> append("\\u%04x".format(char.code))
            else -> append(char)
        }
    }
    append('"')
}
