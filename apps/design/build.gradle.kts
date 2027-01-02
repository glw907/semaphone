plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "io.github.glw907.semaphone.design"
    compileSdk = 37
    defaultConfig { minSdk = 37 }
    buildFeatures { compose = true }
    // What the picture tests of both apps share.
    testFixtures { enable = true }
}

kotlin { jvmToolchain(17) }

dependencies {
    api(libs.androidx.activity.compose)
    api(platform(libs.androidx.compose.bom))
    // Foundation and not Material, so that no screen can reach Material's theme or parts.
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.tooling.preview)
    // A page's key is a NavKey. The rest of Navigation 3 stays inside PageStack.
    api(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    debugApi(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
    testFixturesApi(libs.junit)
    testFixturesApi(libs.robolectric)
    testFixturesImplementation(libs.roborazzi.compose)
    constraints {
        testFixturesApi(libs.espresso.core) {
            because("the 3.5.1 that Roborazzi asks for calls a method that Android 17 removed")
        }
    }
}
