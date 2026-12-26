plugins {
    `maven-publish`
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

group = "io.github.hmcompose"
version = "0.1.0-SNAPSHOT"

kotlin {
    jvmToolchain(17)
    jvm("desktop")
    android {
        namespace = "hmcompose.ui"
        compileSdk { version = release(37) { minorApiLevel = 2 } }
        minSdk = 24
        androidResources { enable = true }
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets.commonMain.dependencies {
        api(libs.compose.foundation)
        api(libs.compose.ui)
        api(libs.compose.runtime)
        implementation(libs.compose.components.resources)
        implementation(libs.compose.animation)
    }
    sourceSets.androidMain.dependencies {
        implementation(libs.androidx.activity.compose)
    }
}

compose.resources {
    packageOfResClass = "hmcompose.resources"
    generateResClass = always
}
