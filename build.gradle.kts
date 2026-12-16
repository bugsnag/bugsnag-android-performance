import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.agp.library) apply false
    alias(libs.plugins.benchmark) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.dokka) apply false
    alias(libs.plugins.licenseCheck) apply false
    alias(libs.plugins.binaryCompatibility) apply false
}

subprojects {
    tasks.withType(KotlinCompile::class.java).configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_1_8)
            // the Kotlin Gradle plugin is newer than the Kotlin version the SDK supports, so pin the
            // language and api version to keep the published metadata readable by older compilers
            apiVersion.set(KotlinVersion.fromVersion(libs.versions.kotlin.lang.get()))
            languageVersion.set(KotlinVersion.fromVersion(libs.versions.kotlin.lang.get()))
        }
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
