plugins {
    // Lets Gradle download the JDK a module's toolchain asks for, if it isn't installed
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "seatdrop"

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}

include("engine")

// v1: include("api")
// v6: the Android apps live in android/ with their own Gradle build
