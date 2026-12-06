plugins {
    id("com.android.application")
}

android {
    namespace = "com.valoria.alertdemo"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.valoria.alertdemo"
        minSdk = 21
        targetSdk = 34
        versionCode = 2
        versionName = "1.1"
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
