pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") {
            name = "Fabric"
        }
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            version("jvm", "2.1.21")
            version("fabric.loom", "1.10.5")
            version("junit", "5.12.2")
            version("junit.platform", "1.12.2")

            library("junit.jupiter.api", "org.junit.jupiter", "junit-jupiter-api").versionRef("junit")
            library("junit.jupiter.engine", "org.junit.jupiter", "junit-jupiter-engine").versionRef("junit")
            library("junit.jupiter.params", "org.junit.jupiter", "junit-jupiter-params").versionRef("junit")
            library("junit.platform.launcher", "org.junit.platform", "junit-platform-launcher").versionRef("junit.platform")
            plugin("kotlin.jvm", "org.jetbrains.kotlin.jvm").versionRef("jvm")
            plugin("fabric.loom", "fabric-loom").versionRef("fabric.loom")
        }
    }
}
