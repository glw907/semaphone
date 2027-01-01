package io.github.glw907.semaphone.report

const val TOKEN = "github_pat_made_up"

/** A phone that holds what a test gives it. */
class TestPhone(var token: String? = TOKEN) : Phone {
    override fun token() = token

    override fun versions() = Versions("built 2026-12-30, Android 17", "0.1 (1)")
}
