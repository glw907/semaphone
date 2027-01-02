plugins { alias(libs.plugins.android.application) }

// An overlay: resources and no code. The add-on puts it on the phone, and it stays off until setup
// turns it on. `ThemeTest` in `design` checks its colors.
android {
    namespace = "io.github.glw907.semaphone.theme"
    compileSdk = 37
    enableKotlin = false // Otherwise the file carries all of Kotlin's library.
    defaultConfig {
        applicationId = "io.github.glw907.semaphone.theme"
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug" // io.github.glw907.semaphone.theme.debug
        }
    }
}
