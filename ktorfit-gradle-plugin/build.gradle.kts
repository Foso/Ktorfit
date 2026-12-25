plugins {
    `kotlin-dsl`
    id("ktorfit.jvm")
    id("java-gradle-plugin")
    alias(libs.plugins.gradlePluginPublish)
    id("ktorfit.publishing")
    id("org.jlleitschuh.gradle.ktlint")
}

dependencies {
    implementation(libs.kotlin.gradle.plugin)
}

val generateKtorfitVersion by tasks.registering {
    val ktorfitVersion = libs.versions.ktorfit.get()
    val outputDir = layout.buildDirectory.dir("generated/ktorfitVersion/kotlin")
    inputs.property("ktorfitVersion", ktorfitVersion)
    outputs.dir(outputDir)
    doLast {
        outputDir.get().file("KtorfitVersion.kt").asFile.writeText(
            """
            package de.jensklingenberg.ktorfit.gradle

            internal const val KTORFIT_VERSION = "$ktorfitVersion"

            """.trimIndent()
        )
    }
}

kotlin.sourceSets.main {
    kotlin.srcDir(generateKtorfitVersion)
}

gradlePlugin {
    website.set("https://github.com/Foso/Ktorfit")
    vcsUrl.set("https://github.com/Foso/Ktorfit")
    plugins {

        create("ktorfitPlugin") {
            id = "de.jensklingenberg.ktorfit" // users will do `apply plugin: "de.jensklingenberg.ktorfit"`
            implementationClass = "de.jensklingenberg.ktorfit.gradle.KtorfitGradlePlugin" // entry-point class
            displayName = "Ktorfit Gradle Plugin"
            description = "Gradle Plugin for Ktorfit"
            tags.set(listOf("http", "kotlin", "kotlin-mpp", "ktor", "rest"))
        }
    }
}

mavenPublishing {
    coordinates(version = libs.versions.ktorfit.get())
}
