rootProject.name = "one-ear-sound-direction-trainer"

pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        // The PICO Spatial SDK is published here.
        maven("https://artifact.bytedance.com/repository/Volcengine") { content { includeGroupByRegex("com\\.pico.*") } }
    }
}

include(":core")
// The headset app needs the Android SDK; CI for the shared core can skip it with -PcoreOnly.
if (!providers.gradleProperty("coreOnly").isPresent) include(":app")
