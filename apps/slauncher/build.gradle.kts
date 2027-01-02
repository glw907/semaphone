plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "io.github.glw907.semaphone.slauncher"
    compileSdk = 37
    defaultConfig {
        applicationId = "io.github.glw907.semaphone.slauncher"
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug" // io.github.glw907.semaphone.slauncher.debug
        }
    }
    buildFeatures { compose = true }
    lint { checkDependencies = true }
}

kotlin { jvmToolchain(17) }

// QuietManifestTest reads the manifest, so a change to it runs the tests again.
tasks.withType<Test>().configureEach {
    inputs.file("src/main/AndroidManifest.xml").withPathSensitivity(PathSensitivity.RELATIVE)
}

dependencies {
    implementation(project(":design"))
    implementation(project(":phone"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    testImplementation(testFixtures(project(":phone")))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
