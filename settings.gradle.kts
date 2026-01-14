@file:Suppress("UnstableApiUsage")

rootProject.name = "KotlinConfApp"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        mavenLocal()
        google {
            mavenContent {
                includeGroupAndSubgroups("android")
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")

            }
        }
        gradlePluginPortal()
        mavenCentral()
        maven {
            name = "Kotzilla"
            url = uri("https://repository.kotzilla.io/repository/kotzilla-platform/")
        }
    }
}

dependencyResolutionManagement {
    repositories {
        mavenLocal()
        google {
            mavenContent {
                includeGroupAndSubgroups("android")
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        maven {
            name = "Kotzilla"
            url = uri("https://repository.kotzilla.io/repository/kotzilla-platform/")
        }
    }
}

include(":androidApp")
include(":ui-components")
include(":shared")
include(":backend")
include(":core")
