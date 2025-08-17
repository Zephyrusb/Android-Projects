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
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS) // Change to PREFER_SETTINGS to avoid potential issues
    repositories {
        google()  // Required for Firebase and Google Play services
        mavenCentral()
    }
}

rootProject.name = "My Application"
include(":app")
