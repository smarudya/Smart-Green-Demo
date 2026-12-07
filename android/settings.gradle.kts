pluginManagement {
    repositories {
        google()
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

rootProject.name = "SmartGreen"

include(":app")
include(":core:model")
include(":core:data")
include(":core:designsystem")
include(":feature:home")
include(":feature:mart")
include(":feature:cart")
include(":feature:account")
