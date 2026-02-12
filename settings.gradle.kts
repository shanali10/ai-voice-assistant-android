pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()

        maven("https://jitpack.io")
        maven ("https://nexus.snips.ai/repository/snips-maven-public")

    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()

        maven("https://jitpack.io")
        maven ("https://nexus.snips.ai/repository/snips-maven-public")


    }
}

rootProject.name = "AI Voice Assistant"
include(":app")
 