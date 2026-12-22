import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

// Generates ApiConfig.API_KEY from `flixbus.apiKey` in local.properties, so the key stays out of git.
val generateApiConfig = tasks.register("generateApiConfig") {
    val apiKey = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties")).asText
        .map { Properties().apply { load(it.reader()) }.getProperty("flixbus.apiKey").orEmpty() }
        .orElse("")
    val outputDir = layout.buildDirectory.dir("generated/apiConfig/kotlin")
    inputs.property("apiKey", apiKey)
    outputs.dir(outputDir)
    doLast {
        val key = apiKey.get().ifBlank {
            throw GradleException("Missing API key: add flixbus.apiKey=<key> to local.properties (see README).")
        }
        outputDir.get().file("com/flixbus/testapp/data/ApiConfig.kt").asFile.apply {
            parentFile.mkdirs()
            writeText(
                """
                |package com.flixbus.testapp.data
                |
                |internal object ApiConfig {
                |    const val API_KEY = "$key"
                |}
                |""".trimMargin()
            )
        }
    }
}

// Lets the IDE see the generated source right after sync.
tasks.matching { it.name == "prepareKotlinIdeaImport" }.configureEach { dependsOn(generateApiConfig) }

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    android {
        namespace = "com.flixbus.testapp.shared"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.koin.core)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.kotlinx.datetime)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.contentNegotiation)
            implementation(libs.ktor.serialization.kotlinxJson)
        }
        commonMain {
            kotlin.srcDir(generateApiConfig)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
            implementation(libs.androidx.compose.uiTestJunit4)
            implementation(libs.androidx.compose.uiTestManifest)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}
