@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import com.mikepenz.aboutlibraries.plugin.DuplicateMode
import com.mikepenz.aboutlibraries.plugin.DuplicateRule
import java.net.URL
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.plugin.mpp.NativeBuildType
import org.jetbrains.kotlin.gradle.tasks.KotlinNativeLink

plugins {
    alias(libs.plugins.aboutLibraries)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.kotlinParcelize)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.kotzilla)
}

kotzilla {
    // All defaults: composeInstrumentation=true, keyGeneration auto-detected, versionName from kotzilla.key, autoInjectXcodeScript=true
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    androidTarget {
        compilerOptions {
            freeCompilerArgs.addAll(
                "-P",
                "plugin:org.jetbrains.kotlin.parcelize:additionalAnnotation=org.jetbrains.kotlinconf.zoomable.internal.AndroidParcelize"
            )
        }
    }

    jvm()

    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        binaries.executable()
        browser {
            val projectDir = project.projectDir.path
            val rootDir = project.rootDir.path
            commonWebpackConfig {
                outputFileName = "kotlinconf-app.js"
            }
        }
    }

    js {
        binaries.executable()
        browser {
            commonWebpackConfig {
                outputFileName = "kotlinconf-app.js"
            }
        }
    }

    val firebaseMessagingVersion = "11.9.0"
    val firebaseMessagingZipUrl = "https://dl.google.com/dl/firebase/ios/carthage/$firebaseMessagingVersion/FirebaseMessaging-379bf3738f94ef44.zip"
    val firebaseMessagingZip = layout.buildDirectory.file("firebase/FirebaseMessaging-$firebaseMessagingVersion.zip")
    val firebaseMessagingExtractDir = layout.buildDirectory.dir("firebase")
    val firebaseMessagingXcframeworkDir = firebaseMessagingExtractDir.map { it.dir("FirebaseMessaging.xcframework") }

    val downloadFirebaseMessaging by tasks.registering {
        inputs.property("url", firebaseMessagingZipUrl)
        outputs.file(firebaseMessagingZip)
        doLast {
            firebaseMessagingZip.get().asFile.parentFile.mkdirs()
            URL(firebaseMessagingZipUrl).openStream().use { input ->
                firebaseMessagingZip.get().asFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
    }

    val unzipFirebaseMessaging by tasks.registering(Copy::class) {
        dependsOn(downloadFirebaseMessaging)
        from(zipTree(firebaseMessagingZip))
        into(firebaseMessagingExtractDir)
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { target ->
        target.binaries.framework {
            baseName = "shared"
            isStatic = true
        }
        target.binaries.getTest(NativeBuildType.DEBUG).linkerOpts.addAll(
            listOf(
                "-framework",
                "FirebaseMessaging",
                "-F${firebaseMessagingXcframeworkDir.get().dir("ios-arm64_x86_64-simulator").asFile.absolutePath}"
            )
        )
    }

    tasks.withType<KotlinNativeLink>().configureEach {
        if (name.contains("Ios", ignoreCase = true)) {
            dependsOn(unzipFirebaseMessaging)
        }
    }

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            api(projects.core)
            api(projects.uiComponents)

            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.animation)
            api(libs.compose.components.resources)

            api(libs.koin.compose.viewmodel.navigation)
            // NOTE: kotzilla-sdk-compose dependency is AUTO-ADDED by the Kotzilla Gradle plugin
            // when Compose is detected. No explicit dependency declaration needed!

            api(libs.ktor.client.logging)
            api(libs.ktor.serialization.kotlinx.json)
            api(libs.ktor.client.content.negotiation)
            api(libs.ktor.utils)

            implementation(libs.kotlinx.datetime)

            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.navigation3.ui)
            implementation(libs.androidx.lifecycle.viewmodel.navigation3)
            implementation(libs.ktor.client.core)

            implementation(libs.aboutlibraries.core)

            // Multiplatform Settings
            implementation(libs.settings)
            implementation(libs.settings.serialization)
            implementation(libs.settings.observable)
            implementation(libs.settings.coroutines)

            api(libs.kmpnotifier)

            implementation(libs.doistx.normalize)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.settings.test)
            implementation(libs.kotlinx.coroutines.test)
        }

        val nonAndroidMain by creating {
            dependsOn(commonMain.get())
        }
        configure(listOf(iosMain, jvmMain, webMain)) {
            get().dependsOn(nonAndroidMain)
        }

        androidMain.dependencies {
            implementation(libs.android.svg)
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.preference)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.ktor.client.okhttp)
        }

        iosMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.client.darwin)
        }

        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(compose.desktop.currentOs)
            implementation(libs.android.svg)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.slf4j.nop)
        }

        webMain.dependencies {
            implementation(libs.ktor.client.js)
            implementation(npm("@js-joda/timezone", "2.22.0"))
        }
    }

    jvmToolchain(21)
}

android {
    namespace = "org.jetbrains.kotlinconf"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// Android preview support
dependencies {
    debugImplementation(libs.compose.ui.tooling)
}

compose.desktop {
    application {
        mainClass = "org.jetbrains.kotlinconf.MainKt"
    }
}

compose.resources {
    packageOfResClass = "org.jetbrains.kotlinconf.generated.resources"
}

aboutLibraries {
    library.duplicationMode = DuplicateMode.MERGE
    library.duplicationRule = DuplicateRule.SIMPLE
    export.outputFile = File("src/commonMain/composeResources/files")
}
