package io.github.glw907.semaphone.report

import java.io.IOException

/** A GitHub that gives one answer, where null is no connection, and keeps what it was sent. */
class TestGitHub(var answer: Int? = 201) : GitHub {
    data class Request(val token: String, val issue: String)

    val requests = mutableListOf<Request>()

    override fun post(token: String, issue: String): Int {
        requests += Request(token, issue)
        return answer ?: throw IOException("made up")
    }
}
