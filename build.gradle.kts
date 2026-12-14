// Load the plugins once in the root project, so that subprojects share them
// (the Kotlin Gradle plugin must not be loaded multiple times in different subprojects).
plugins {
    id("conventions.kotlin") apply false
    alias(libs.plugins.protobuf) apply false
}

allprojects {
    group = "dev.hsbrysk"

    val defaultVersion = "latest-SNAPSHOT"
    version = providers.gradleProperty("publishVersion").orNull
        ?: providers.environmentVariable("PUBLISH_VERSION").orNull
            ?: defaultVersion
}
