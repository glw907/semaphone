import com.android.build.api.dsl.ApplicationExtension
import io.github.takahirom.roborazzi.RoborazziExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.roborazzi) apply false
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
    commandLine("bash", "system-stubs.sh")
    inputs.file("system-stubs.sh")
    // The path that the script prints.
    val home = System.getProperty("user.home")
    outputs.file("$home/.cache/semaphone/android-system-stubs-37.0/android.jar")
}

// A module that calls the system sets `extra["systemStubs"] = true` in its build file.
subprojects {
    tasks.withType<KotlinCompile>().configureEach {
        if (project.findProperty("systemStubs") == true) {
            // The compiler takes the first copy of a class it finds. This runs before the Android
            // plugin adds the public SDK, so the system's definitions come first. As a compileOnly
            // dependency they would come after it.
            libraries.from(systemStubs)
        }
    }
}

// An app that holds picture tests applies the Roborazzi plugin, and the rest is done here.
subprojects {
    plugins.withId("io.github.takahirom.roborazzi") {
        extensions.configure<RoborazziExtension> {
            outputDir = layout.projectDirectory.dir("src/test/snapshots")
            // Keeps the picture of a difference out of the source.
            compare { outputDir = layout.buildDirectory.dir("outputs/roborazzi") }
        }
        // The pictures draw with the typefaces, which are resources.
        extensions.configure<ApplicationExtension> {
            testOptions.unitTests.isIncludeAndroidResources = true
        }
        dependencies { "testImplementation"(testFixtures(project(":design"))) }
        // Robolectric draws Android 17 only on Java 21. Everything is still compiled for 17.
        val java21 =
            extensions.getByType<JavaToolchainService>().launcherFor {
                languageVersion = JavaLanguageVersion.of(21)
            }
        tasks.withType<Test>().configureEach { javaLauncher = java21 }
    }
}
