plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.waffle245.chessmovemirror"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.waffle245.chessmovemirror"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
}
