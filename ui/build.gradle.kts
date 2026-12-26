plugins {
    id("com.android.library")
    kotlin("android")
    kotlin("plugin.compose")
    id("app.cash.paparazzi")
}
android {
    namespace = "com.shaiws.shabbat.ui"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    api(project(":core"))
    api(platform("androidx.compose:compose-bom:2025.12.01"))
    api("androidx.compose.material3:material3")
    api("androidx.compose.ui:ui")
    api("androidx.compose.foundation:foundation")
    testImplementation("junit:junit:4.13.2")
}
// Gradle's HTML test report fails to load with this Paparazzi version; the XML results are enough.
tasks.withType<Test>().configureEach { reports.html.required.set(false) }
