plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

kotlin.sourceSets.named("main") {
    kotlin.srcDir("../../buildSrc/src/main/kotlin")
    kotlin.include("ai/mahdi12/build/GenerateStringsTask.kt", "ai/mahdi12/build/StrictJson.kt",
        "ai/mahdi12/build/ReleaseConfig.kt")
}
