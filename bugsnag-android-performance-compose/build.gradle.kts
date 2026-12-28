import org.jetbrains.kotlin.compose.compiler.gradle.ComposeFeatureFlag
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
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
    namespace = "com.bugsnag.android.performance.compose"

    defaultConfig {
        minSdk = 21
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

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    buildFeatures {
        compose = true
    }
}

composeCompiler {
    // Kotlin 2.x bundles the Compose compiler, which enables strong skipping by default. Keep it
    // off so our composables recompose exactly as they did with the standalone 1.4 compiler.
    featureFlags.add(ComposeFeatureFlag.StrongSkipping.disabled())
}

project.tasks.withType(KotlinCompile::class.java).configureEach {
    // Workaround for https://youtrack.jetbrains.com/issue/KT-37652
    if (name.endsWith("TestKotlin")) return@configureEach
    compilerOptions.freeCompilerArgs.add("-Xexplicit-api=strict")
}

dependencies {
    api(libs.kotlin.stdlib)
    compileOnly(libs.okhttp)

    implementation(project(":bugsnag-android-performance"))
    implementation(project(":bugsnag-android-performance-impl"))
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.compose)
    implementation(libs.androidx.compose.foundation.layout)
    androidTestImplementation(libs.androidx.compose.ui.test.junit)
    androidTestImplementation(libs.bundles.test.android)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.bundles.test.jvm)
    testImplementation(libs.kotlin.reflect)

    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.material3:material3")
    androidTestImplementation("androidx.compose.material:material-icons-core")
    androidTestImplementation("androidx.activity:activity-compose:1.9.0")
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
