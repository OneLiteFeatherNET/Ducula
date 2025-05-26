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

            plugin("kotlin.jvm", "org.jetbrains.kotlin.jvm").versionRef("jvm")
            plugin("fabric.loom", "fabric-loom").versionRef("fabric.loom")
        }
    }
}
