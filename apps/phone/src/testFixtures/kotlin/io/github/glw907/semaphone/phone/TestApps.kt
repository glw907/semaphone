package io.github.glw907.semaphone.phone

/** An [Apps] with only the packages a test names, which keeps the ones it opened. */
class TestApps(private val installed: Set<String>) : Apps {
    val opened = mutableListOf<String>()

    override fun open(packageName: String): Boolean {
        if (packageName !in installed) return false
        opened += packageName
        return true
    }
}
