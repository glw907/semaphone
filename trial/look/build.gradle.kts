plugins {
  alias(libs.plugins.android.library)
  alias(libs.plugins.compose.compiler)
}

android {
  namespace = "com.semaphone.look"
  compileSdk = 37
  defaultConfig { minSdk = 37 }
  buildFeatures { compose = true }
}

kotlin { jvmToolchain(17) }

dependencies {
  api(platform(libs.androidx.compose.bom))
  api(libs.androidx.compose.ui)
  api(libs.androidx.compose.material3)
  api(libs.androidx.activity.compose)
  api(libs.androidx.compose.ui.tooling.preview)
  debugApi(libs.androidx.compose.ui.tooling)
}
