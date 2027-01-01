plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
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
    // The picture tests draw with the typefaces.
    testOptions { unitTests.isIncludeAndroidResources = true }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":design"))
    implementation(project(":phone"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    testImplementation(testFixtures(project(":phone")))
    testImplementation(testFixtures(project(":design")))
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
