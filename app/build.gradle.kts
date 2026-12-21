plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
base.archivesName.set("ScreenBrew")

android {
    namespace = "com.sunilbarigala.screenbrew"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.sunilbarigala.screenbrew"
        minSdk = 26
        targetSdk = 34
        versionCode = 5
        versionName = "1.4"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
