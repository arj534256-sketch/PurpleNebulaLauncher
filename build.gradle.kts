
plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
}

android {
    namespace = "com.danashahr.purplenebula"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.danashahr.purplenebula"
        minSdk = 23
        targetSdk = 32
        versionCode = 1
        versionName = "1.0"
    }
}
