plugins {
    id("com.android.library")
    kotlin("android")
    kotlin("plugin.compose")
    id("app.cash.paparazzi")
}
android {
    namespace = "com.shaiws.shabbat.wearui"
    compileSdk = 36
    defaultConfig { minSdk = 30 }
    buildFeatures { compose = true }
    testOptions { unitTests { isIncludeAndroidResources = true } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    api(project(":core"))
    api(platform("androidx.compose:compose-bom:2025.12.01"))
    api("androidx.compose.ui:ui")
    api("androidx.compose.foundation:foundation")
    api("androidx.wear.compose:compose-material3:1.5.6")
    api("androidx.wear.compose:compose-foundation:1.5.6")
    api("androidx.wear.protolayout:protolayout:1.3.0")
    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.wear.tiles:tiles-renderer:1.5.0")
}
tasks.withType<Test>().configureEach { reports.html.required.set(false) }
