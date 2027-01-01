plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "io.github.glw907.semaphone.report"
    compileSdk = 37
    defaultConfig {
        applicationId = "io.github.glw907.semaphone.report"
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug" // io.github.glw907.semaphone.report.debug
        }
    }
    buildFeatures { compose = true }
    lint { checkDependencies = true }
    testOptions {
        unitTests {
            // The picture tests draw with the typefaces.
            isIncludeAndroidResources = true
            // The provider's tests make the real class, whose Android constructor throws without this.
            isReturnDefaultValues = true
        }
    }
}

kotlin { jvmToolchain(17) }

// The manifest test reads this file from the source, so a change to it has to run the test again.
tasks.withType<Test>().configureEach {
    inputs.file("src/main/AndroidManifest.xml").withPathSensitivity(PathSensitivity.RELATIVE)
}

dependencies {
    implementation(project(":design"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    testImplementation(testFixtures(project(":design")))
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
