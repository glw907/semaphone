plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose.compiler) apply false
}

val ktlint: Configuration by configurations.creating

dependencies {
    // The "all" file carries everything ktlint needs, so nothing else is fetched with it.
    ktlint(variantOf(libs.ktlint.cli) { classifier("all") }) { isTransitive = false }
    ktlint(libs.ktlint.compose.rules) { isTransitive = false }
}

tasks.register<JavaExec>("ktlint") {
    group = "verification"
    description = "Checks the Kotlin style of the apps and their libraries."
    classpath = ktlint
    mainClass = "io.github.ktlint.core.Main"
    args("**/src/**/*.kt", "**.kts", "!**/build/**")
}
