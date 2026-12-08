plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
}

android {
  namespace = "com.aistudio.skoolzzhs.watch"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.aistudio.skoolzzhs.watch.mpqvxz"
    minSdk = 26
    targetSdk = 36
    versionCode = 2
    versionName = "2.0"
  }

  buildTypes {
    create("dist") {
      initWith(getByName("debug"))
      isDebuggable = false
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
      matchingFallbacks += listOf("release", "debug")
    }
  }
  packaging {
    jniLibs {
      useLegacyPackaging = true
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
  }
}

dependencies {
  implementation(project(":shared:design"))
  implementation(project(":shared:data"))
  implementation(project(":shared:sync"))

  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.core.ktx)
  implementation(libs.wear.compose.material3)
  implementation(libs.wear.compose.foundation)
}
