package io.github.glw907.semaphone.report

import java.io.IOException
import java.net.URI
import javax.net.ssl.HttpsURLConnection

/** The one request the app makes. */
fun interface GitHub {
    /**
     * Asks for a new issue and returns the status of GitHub's answer.
     *
     * @throws IOException when there is no connection, or no answer.
     */
    @Throws(IOException::class)
    fun post(token: String, issue: String): Int
}

/** GitHub itself, over the platform's own connection. */
class HttpsGitHub : GitHub {
    override fun post(token: String, issue: String): Int {
        val connection = URI(ISSUES).toURL().openConnection() as HttpsURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = TIMEOUT
            connection.readTimeout = TIMEOUT
            // A redirect could carry the token to another server.
            connection.instanceFollowRedirects = false
            connection.useCaches = false
            connection.doOutput = true
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            // Android's own text here would name the phone's model and its build.
            connection.setRequestProperty("User-Agent", "Semaphone")
            connection.outputStream.use { it.write(issue.toByteArray()) }
            return connection.responseCode
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val ISSUES = "https://api.github.com/repos/glw907/semaphone/issues"

        /** Milliseconds, for connecting and again for the answer. */
        const val TIMEOUT = 15_000
    }
}
