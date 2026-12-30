import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
}

android {
  namespace = "com.semaphone.settings"
  compileSdk = 37
  defaultConfig {
    applicationId = "com.semaphone.trial.settings"
    minSdk = 37
    targetSdk = 37
    versionCode = 1
    versionName = "trial"
  }
  buildFeatures { compose = true }
}

kotlin { jvmToolchain(17) }

// Calls open to system apps. ./system-stubs.sh fetches the file, and it must come before the public SDK,
// because the compiler takes the first copy of a class it finds.
val systemStubs = file("${System.getProperty("user.home")}/.cache/semaphone-trial/android-system-stubs-37.0/android.jar")

dependencies {
  implementation(project(":look"))
  testImplementation(libs.junit)
}

afterEvaluate {
  tasks.withType<KotlinCompile>().configureEach { libraries.setFrom(systemStubs, libraries.from.toList()) }
}
