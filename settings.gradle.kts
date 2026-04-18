pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
        // ObjectBox Gradle plugin repository
        maven { url = uri("https://dl.objectbox.io/maven") }
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // ObjectBox maven repo
        maven { url = uri("https://dl.objectbox.io/maven") }
    }
}

rootProject.name = "android-edge-agent"
include(":app")
include(":domain")
include(":data")
include(":llm-engine")
include(":benchmark")
