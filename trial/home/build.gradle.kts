plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
}

android {
  namespace = "com.semaphone.home"
  compileSdk = 37
  defaultConfig {
    applicationId = "com.semaphone.trial.home"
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
