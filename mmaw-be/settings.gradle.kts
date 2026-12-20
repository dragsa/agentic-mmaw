pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

rootProject.name = "mmaw-be"

include(
    "common",
    "core",
    "data",
    "protocol",
    "http",
    "mcp",
    "research",
    "app",
)
