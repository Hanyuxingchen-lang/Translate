// Top-level build file where you can add configuration options common to all sub-projects/modules.


buildscript {
    val agpVersion = "8.2.1"

    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:$agpVersion")
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}

