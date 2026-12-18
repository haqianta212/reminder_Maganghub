plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.contoh.reminder"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.contoh.reminder"
        minSdk = 26          // Android 8.0 ke atas
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    // Kunci tanda tangan tetap, supaya APK versi baru bisa langsung dipasang
    // menimpa versi lama tanpa harus uninstall dulu.
    signingConfigs {
        create("reminderku") {
            storeFile = file("reminderku.keystore")
            storePassword = "android"
            keyAlias = "reminderku"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("reminderku")
        }
        debug {
            signingConfig = signingConfigs.getByName("reminderku")
        }
    }

    lint {
        // Jangan gagalkan build hanya karena peringatan lint
        abortOnError = false
        checkReleaseBuilds = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

// Tidak ada library tambahan: aplikasi ini hanya memakai API bawaan Android.
