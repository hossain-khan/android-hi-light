pluginManagement {
    includeBuild("build-logic")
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
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Snippet - HiLight"

include(
    ":app",
    ":feature:snippet-list",
    ":feature:snippet-detail",
    ":feature:snippet-editor",
    ":feature:chat",
    ":feature:showcase",
    ":feature:settings",
    ":feature:gist",
    ":core:screens",
    ":core:model",
    ":core:data",
    ":core:database",
    ":core:datastore",
    ":core:network",
    ":core:highlight",
    ":core:designsystem",
    ":core:export",
    ":core:testing",
    ":benchmark",
)
