plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android { namespace = "com.mahoraga.rhreview"; compileSdk = 35
 defaultConfig { applicationId = "com.mahoraga.rhreview"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "1.0-lab" }
 // Strip unused runtime classes from the isolated debug artifact.
 // Keep the APK inventory checks unchanged; fail closed if any extra DEX or marker remains.
 buildTypes {
  getByName("debug") {
   isMinifyEnabled = true
   proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
  }
 }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }; kotlinOptions { jvmTarget = "17" }
}
