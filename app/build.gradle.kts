plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "io.github.kushagrarishi.otherside"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.kushagrarishi.otherside"
        minSdk = 29
        targetSdk = 35
        versionCode = 2
        versionName = "0.1.1"
        ndk { abiFilters.add("arm64-v8a") }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Signed with the debug key so judges can install the release APK straight away.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    lint { abortOnError = false }
    testOptions { unitTests.isReturnDefaultValues = true }
}

kotlin { jvmToolchain(21) }

// The ear filters are built once by analysis/build_average_ear.py; the app ships the same file as the web pilot.
android.sourceSets.getByName("main").assets.directories.add(rootProject.file("assets").path)

dependencies {
    implementation(project(":core"))

    implementation(platform("com.pico.spatial:bom:6.3.4"))
    implementation("com.pico.spatial.core:core")
    implementation("com.pico.spatial.foundation:foundation")
    implementation("com.pico.spatial.tracking:tracking")
    implementation("com.pico.spatial.ui:platform")
    implementation("com.pico.spatial.ui:design")
    implementation("com.pico.spatial.ui:foundation")

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose-android:2.10.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:2.3.20")
    testImplementation("junit:junit:4.13.2")
}

// The SDK ships its own build of these Compose modules.
configurations.all {
    exclude("androidx.compose.ui", "ui")
    exclude("androidx.compose.ui", "ui-graphics")
    exclude("androidx.compose.ui", "ui-text")
    exclude("androidx.compose.foundation", "foundation")
}
