import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Kunci rilis dibaca dari keystore.properties (tidak di-commit). Tanpa file itu, build rilis tidak ditandatangani.
val kunciProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "id.sonalab"
    compileSdk = 34

    defaultConfig {
        applicationId = "id.sonalab"
        minSdk = 26
        targetSdk = 34
        // Naikkan keduanya setiap rilis; tag GitHub = "v" + versionName (mis. v1.1)
        versionCode = 16
        versionName = "1.8.5"
    }

    signingConfigs {
        if (kunciProps.getProperty("storeFile") != null) {
            create("rilis") {
                storeFile = file(kunciProps.getProperty("storeFile"))
                storePassword = kunciProps.getProperty("storePassword")
                keyAlias = kunciProps.getProperty("keyAlias")
                keyPassword = kunciProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("rilis")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
