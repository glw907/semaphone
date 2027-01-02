plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "io.github.glw907.semaphone.example"
    compileSdk = 37
    defaultConfig {
        applicationId = "io.github.glw907.semaphone.example"
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug" // io.github.glw907.semaphone.example.debug
        }
    }
    buildFeatures { compose = true }
    lint { checkDependencies = true }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":design"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    // For a page's ViewModel, which PageStack keeps until the page leaves the stack.
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
