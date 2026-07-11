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
            version("fabric.loom", "1.17.14")
            version("junit", "6.0.3")
            version("junit.platform", "6.0.3")

            library("junit.jupiter.api", "org.junit.jupiter", "junit-jupiter-api").versionRef("junit")
            library("junit.jupiter.engine", "org.junit.jupiter", "junit-jupiter-engine").versionRef("junit")
            library("junit.jupiter.params", "org.junit.jupiter", "junit-jupiter-params").versionRef("junit")
            library("junit.platform.launcher", "org.junit.platform", "junit-platform-launcher").versionRef("junit.platform")
            plugin("fabric.loom", "fabric-loom").versionRef("fabric.loom")
        }
    }
}
