plugins { alias(libs.plugins.android.application) }

// The root build file reads this, and lets the module call what only a system app may.
extra["systemStubs"] = true

android {
    namespace = "io.github.glw907.semaphone.probe"
    compileSdk = 37
    defaultConfig {
        applicationId = "io.github.glw907.semaphone.probe"
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug" // io.github.glw907.semaphone.probe.debug
        }
    }
}

kotlin { jvmToolchain(17) }

// The permission test reads this file from the source, so a change to it has to run the test again.
tasks.withType<Test>().configureEach {
    inputs.file("src/main/AndroidManifest.xml").withPathSensitivity(PathSensitivity.RELATIVE)
}

dependencies { testImplementation(libs.junit) }
