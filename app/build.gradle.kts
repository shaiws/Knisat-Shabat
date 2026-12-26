plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("plugin.compose")
}
// The live release is 5100000 (3.0.1). The next update needs a higher number: phone N, watch N + 1.
val playCode = (findProperty("playCode") as String?)?.toInt() ?: 5100001

android {
    namespace = "com.shaiws.shabbat"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.knisat"
        minSdk = 26
        targetSdk = 36
        versionCode = playCode
        versionName = "4.0"
    }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Left unsigned: sign with the Play upload key, which is not in the repository.
        }
    }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    implementation(project(":ui"))
    implementation("androidx.activity:activity-compose:1.11.0")
    // Newer than the one Play services pulls in, which breaks permission requests.
    implementation("androidx.fragment:fragment-ktx:1.8.9")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4")
    implementation("androidx.work:work-runtime-ktx:2.10.5")
    implementation("com.google.android.gms:play-services-wearable:19.0.0")
    implementation("androidx.wear:wear-remote-interactions:1.1.0")
    implementation("com.google.guava:guava:33.5.0-android")
}
