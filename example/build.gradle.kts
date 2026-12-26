plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    jvmToolchain(17)
    jvm("desktop")
    android {
        namespace = "hmcompose.example.shared"
        compileSdk { version = release(37) { minorApiLevel = 2 } }
        minSdk = 24
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":hmcompose-ui"))
        }
        val desktopMain by getting
        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}

compose.desktop.application {
    mainClass = "hmcompose.example.MainKt"
    // The headless renderer/recorder handles full-resolution frames; cap its heap so it can run
    // next to the emulator without exhausting memory.
    jvmArgs += listOf("-Xmx1g")
}
