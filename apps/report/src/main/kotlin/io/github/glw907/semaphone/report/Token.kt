package io.github.glw907.semaphone.report

import android.content.Context
import java.io.File
import java.io.FileNotFoundException

/** The one path the laptop writes. */
private const val TOKEN_PATH = "/token"

/** A fine-grained GitHub token. Anything else would break the request, or be a wider token. */
private val FINE_GRAINED = Regex("github_pat_[A-Za-z0-9_]{1,244}")

/** Where the token is kept: private to the app, and left out of every backup. */
internal fun tokenFile(context: Context) = File(context.noBackupFilesDir, "token")

/** The token in [file], or null when there is none, or when what arrived isn't one. */
internal fun readToken(file: File): String? = try {
    file.readText().trim().takeIf(FINE_GRAINED::matches)
} catch (_: FileNotFoundException) {
    null
}

/**
 * Lets only the laptop write. Android checks the permission before it calls the provider, and
 * this holds if the manifest ever loses it.
 *
 * @throws SecurityException when the caller doesn't hold `DUMP`.
 */
internal fun checkCaller(holdsDump: Boolean) {
    if (!holdsDump) throw SecurityException("only the laptop can write here")
}

/**
 * Lets the token be written, and nothing be read.
 *
 * @throws FileNotFoundException for any path but the token's, and for any mode but `w`.
 */
internal fun checkWrite(path: String?, mode: String) {
    if (path != TOKEN_PATH) throw FileNotFoundException("there is nothing at this address")
    if (mode != "w") throw FileNotFoundException("the token can only be written")
}
