plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

kotlin.sourceSets.named("main") {
    kotlin.srcDir("../../buildSrc/src/main/kotlin")
    kotlin.include("ai/pskcodx/build/GenerateStringsTask.kt", "ai/pskcodx/build/StrictJson.kt",
        "ai/pskcodx/build/ReleaseConfig.kt")
}
