plugins {
    kotlin("multiplatform")
}

kotlin {
    jvmToolchain(21)
    // Java 17 bytecode, so the Android app can use the same core.
    jvm { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
    js {
        browser {
            testTask { enabled = false }
        }
        nodejs()
        binaries.library()
        useEsModules()
        generateTypeScriptDefinitions()
    }
    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
