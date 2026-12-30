plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
}

android {
  namespace = "com.semaphone.settings"
  compileSdk = 37
  defaultConfig {
    applicationId = "com.semaphone.trial.settings"
    minSdk = 37
    targetSdk = 37
    versionCode = 1
    versionName = "trial"
  }
  buildFeatures { compose = true }
}

kotlin { jvmToolchain(17) }

dependencies {
  implementation(project(":look"))
  testImplementation(libs.junit)
}
