package com.semaphone.home

data class Entry(val packageName: String, val name: String)

/** Which apps the home screen shows, what "More" calls the others, and what it leaves out. */
data class Layout(
  val home: List<Entry>,
  val names: Map<String, String> = emptyMap(),
  val hidden: Set<String> = emptySet(),
)

val DefaultLayout =
  Layout(
    home =
      listOf(
        Entry("com.android.dialer", "Phone"),
        Entry("com.android.messaging", "Messages"),
        Entry("com.eddyizm.degoogled.tempus", "Music"),
        Entry("org.lineageos.aperture", "Camera"),
      )
  )

private val PackageName = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")
private const val MaxHomeApps = 6

/**
 * Reads a layout of one instruction a line: `home <package> <name>`, `name <package> <name>`, or `hide <package>`.
 *
 * Returns null when any line is wrong, so that a damaged layout never half applies.
 */
fun parseLayout(text: String): Layout? {
  val home = mutableListOf<Entry>()
  val names = mutableMapOf<String, String>()
  val hidden = mutableSetOf<String>()
  for (line in text.lines().map(String::trim).filter(String::isNotEmpty)) {
    val parts = line.split(" ", limit = 3)
    val packageName = parts.getOrNull(1)?.takeIf(PackageName::matches) ?: return null
    val name = parts.getOrNull(2)?.trim()?.takeIf(String::isNotEmpty)
    when (parts[0]) {
      "home" -> home += Entry(packageName, name ?: return null)
      "name" -> names[packageName] = name ?: return null
      "hide" -> if (name == null) hidden += packageName else return null
      else -> return null
    }
  }
  if (home.isEmpty() || home.size > MaxHomeApps) return null
  if (home.distinctBy(Entry::packageName).size != home.size) return null
  return Layout(home, names, hidden)
}
