plugins { alias(libs.plugins.android.library) }

android {
    namespace = "io.github.glw907.semaphone.phone"
    compileSdk = 37
    defaultConfig { minSdk = 37 }
    // The stand-ins, for the tests of any app that reads the phone.
    testFixtures { enable = true }
}

kotlin { jvmToolchain(17) }

dependencies {
    api(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
