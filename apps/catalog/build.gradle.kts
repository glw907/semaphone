plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "io.github.glw907.semaphone.catalog"
    compileSdk = 37
    defaultConfig {
        applicationId = "io.github.glw907.semaphone.catalog"
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug" // io.github.glw907.semaphone.catalog.debug
        }
    }
    buildFeatures { compose = true }
    lint { checkDependencies = true }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":design"))
    implementation(libs.androidx.activity.compose)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    // For LocalViewModelStoreOwner, which `design` keeps to itself.
    testImplementation(libs.androidx.lifecycle.viewmodel.navigation3)
    testImplementation(libs.junit)
}
