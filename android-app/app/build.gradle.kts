plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.nixvault.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.nixvault.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "3.0-alpha1"
    }
}

dependencies {
    implementation("androidx.activity:activity-ktx:1.10.0")
}
