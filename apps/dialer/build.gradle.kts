plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "io.github.glw907.semaphone.dialer"
    compileSdk = 37
    defaultConfig {
        applicationId = "io.github.glw907.semaphone.dialer"
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug" // io.github.glw907.semaphone.dialer.debug
        }
    }
    buildFeatures { compose = true }
    lint { checkDependencies = true }
}

// A test reads the release manifest, and only the debug build has tests by default.
androidComponents {
    beforeVariants(selector().withBuildType("release")) {
        it.hostTests.getValue("UnitTest").enable = true
    }
}

kotlin { jvmToolchain(17) }

// The manifest test reads these files from the source, so a change to one has to run the test again.
tasks.withType<Test>().configureEach {
    inputs.files("src/main/AndroidManifest.xml", "src/debug/AndroidManifest.xml")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}

dependencies {
    implementation(project(":design"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
