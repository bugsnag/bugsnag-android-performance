import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jlleitschuh.gradle.ktlint")
    id("io.gitlab.arturbosch.detekt")
    id("com.github.hierynomus.license")
    id("org.jetbrains.dokka")
    id("maven-publish")
    id("org.jetbrains.kotlinx.binary-compatibility-validator")
}

apply(from = "../gradle/release.gradle")

version = "${project.properties["VERSION_NAME"]}"
group = "${project.properties["GROUP"]}"

android {
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    namespace = "com.bugsnag.android.performance.impl"

    defaultConfig {
        minSdk = 17
        // AGP 9 defaults minCompileSdk in the AAR metadata to our compileSdk, which would force
        // every app using the SDK to compile against the same API level; keep the AGP 8 value
        aarMetadata.minCompileSdk = 1
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles.add(file("consumer-rules.pro"))
    }

    publishing {
        singleVariant("release") {
            withJavadocJar()
            withSourcesJar()
        }
    }

    testOptions {
        // AGP 9 defaults the test targetSdk to compileSdk; keep the AGP 8 default (minSdk)
        targetSdk = defaultConfig.minSdk

        unitTests {
            isIncludeAndroidResources = true
        }
    }

    testFixtures {
        enable = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

project.tasks.withType(KotlinCompile::class.java).configureEach {
    // Workaround for https://youtrack.jetbrains.com/issue/KT-37652
    if (name.endsWith("TestKotlin")) return@configureEach
    compilerOptions.freeCompilerArgs.add("-Xexplicit-api=strict")
}

dependencies {
    api(libs.kotlin.stdlib)
    api(project(":bugsnag-android-performance-api"))

    compileOnly(libs.bugsnag.android)

    implementation(libs.androidx.annotation)

    testImplementation(libs.bundles.test.jvm)
    testImplementation(testFixtures(project(":bugsnag-android-performance-impl")))
    testImplementation(libs.kotlin.reflect)
    testImplementation(libs.bugsnag.android)

    testFixturesApi(libs.kotlin.stdlib)
    testFixturesApi(project(":bugsnag-android-performance-api"))
    testFixturesImplementation(libs.androidx.annotation)
}

license {
    header = rootProject.file("LICENSE")
    ignoreFailures = true
}

downloadLicenses {
    dependencyConfiguration = "api"
}

detekt {
    source.from(files("src/main/kotlin"))
    baseline = file("detekt-baseline.xml")
}

configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
    enableExperimentalRules.set(true)
}
