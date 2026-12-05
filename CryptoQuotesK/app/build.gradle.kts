import java.util.Properties

plugins {
    id("com.android.application") version "8.7.0"
    id("org.jetbrains.kotlin.android") version "2.0.21"
}

val localProperties = Properties()
rootProject.file("local.properties").takeIf { it.isFile }?.inputStream()?.use {
    localProperties.load(it)
}
val apiKey = localProperties.getProperty("cryptoApiKey", "")
require(apiKey.matches(Regex("[A-Za-z0-9_-]*"))) { "Invalid cryptoApiKey" }

android {
    buildFeatures {
        buildConfig = true
    }

    namespace = "com.example.cryptoquotesk"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.cryptoquotesk"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "CRYPTO_API_KEY", "\"$apiKey\"")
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
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-core:2.8.6")
}
