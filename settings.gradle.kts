pluginManagement {

    // 集中声明插件版本
    plugins {
        val agpVersion = "8.2.1"
        val kotlinVersion = "1.9.0"

        id("com.android.application") version agpVersion
        id("org.jetbrains.kotlin.android") version kotlinVersion
    }
    repositories {
        google()
        mavenCentral()

        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()

    }
}

rootProject.name = "Translate"
include(":app")
 