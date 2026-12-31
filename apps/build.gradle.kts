import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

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

val systemStubs = tasks.register<Exec>("systemStubs") {
    description = "Puts Android's definitions of the system's calls in the cache."
    // It prints the jar's path, which a quiet build has no use for.
    commandLine("bash", "-c", "bash system-stubs.sh > /dev/null")
}

// A module that calls the system sets `extra["systemStubs"] = true` in its build file.
subprojects {
    tasks.withType<KotlinCompile>().configureEach {
        if (project.findProperty("systemStubs") == true) {
            dependsOn(systemStubs)
            // The compiler takes the first copy of a class it finds. This runs before the Android
            // plugin adds the public SDK, so the system's definitions come first. As a compileOnly
            // dependency they would come after it.
            val home = System.getProperty("user.home")
            val stubs = "$home/.cache/semaphone/android-system-stubs-37.0/android.jar"
            libraries.from(stubs)
        }
    }
}
