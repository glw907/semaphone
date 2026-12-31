plugins { alias(libs.plugins.android.library) }

android {
    namespace = "io.github.glw907.semaphone.phone"
    compileSdk = 37
    defaultConfig { minSdk = 37 }
}

kotlin { jvmToolchain(17) }

dependencies { api(libs.androidx.lifecycle.runtime.ktx) }
