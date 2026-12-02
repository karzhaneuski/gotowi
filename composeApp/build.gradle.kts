import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import java.util.Locale

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.kover)
}

kotlin {
    // Pinned so builds never pick up an unsupported host JDK (e.g. JDK 26).
    jvmToolchain(21)
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    androidTarget()
    jvm()
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "gotowi.js"
            }
        }
        binaries.executable()
    }

    applyDefaultHierarchyTemplate()
    sourceSets {
        val nonWebMain by creating { dependsOn(commonMain.get()) }
        val nonWebTest by creating { dependsOn(commonTest.get()) }
        val jvmAndAndroidMain by creating { dependsOn(nonWebMain) }
        androidMain.get().dependsOn(jvmAndAndroidMain)
        jvmMain.get().dependsOn(jvmAndAndroidMain)
        iosMain.get().dependsOn(nonWebMain)
        androidUnitTest.get().dependsOn(nonWebTest)
        jvmTest.get().dependsOn(nonWebTest)
        iosTest.get().dependsOn(nonWebTest)

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(libs.compose.material.icons.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.io.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}

android {
    namespace = "pl.gotowi"
    compileSdk =
        libs.versions.android.compileSdk
            .get()
            .toInt()

    defaultConfig {
        applicationId = "pl.gotowi"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        versionCode = 1
        versionName = project.version.toString()
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

compose.resources {
    packageOfResClass = "pl.gotowi.resources"
}

compose.desktop {
    application {
        mainClass = "pl.gotowi.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Gotowi"
            packageVersion = project.version.toString()
        }
    }
}

ktlint {
    filter {
        exclude { it.file.path.contains("/build/") }
    }
}

/**
 * Prints Kotlin lines of code (non-blank, non-comment) per source set and the share of
 * production code that lives in commonMain. Used for the "% shared code" figure in the README.
 */
tasks.register("countLoc") {
    group = "reporting"
    description = "Counts Kotlin LOC per source set and prints the shared-code percentage."
    val sourceRoot = layout.projectDirectory.dir("src").asFile

    doLast {
        val commentPrefixes = listOf("//", "/*", "*")
        val locPerSourceSet =
            sourceRoot
                .listFiles()
                .orEmpty()
                .filter { it.isDirectory }
                .sortedBy { it.name }
                .associate { dir ->
                    dir.name to
                        dir
                            .walk()
                            .filter { it.extension == "kt" }
                            .sumOf { file ->
                                file.readLines().map(String::trim).count { line ->
                                    line.isNotEmpty() && commentPrefixes.none(line::startsWith)
                                }
                            }
                }.filterValues { it > 0 }

        val production = locPerSourceSet.filterKeys { it.endsWith("Main") }
        val total = production.values.sum()
        val common = production["commonMain"] ?: 0
        val nonWeb = common + (production["nonWebMain"] ?: 0)

        fun percent(lines: Int) = "%.1f".format(Locale.ROOT, if (total == 0) 0.0 else 100.0 * lines / total)

        println("Kotlin LOC (non-blank, non-comment) per source set:")
        locPerSourceSet.forEach { (name, loc) -> println("  ${name.padEnd(16)}${loc.toString().padStart(7)}") }
        println("  ${"production".padEnd(16)}${total.toString().padStart(7)}")
        println("  ${"tests".padEnd(16)}${(locPerSourceSet.values.sum() - total).toString().padStart(7)}")
        println("Web-specific production code (wasmJsMain / all *Main): ${percent(production["wasmJsMain"] ?: 0)}%")
        println("Shared by all targets (commonMain / all *Main): ${percent(common)}%")
        println("Shared by Android, Desktop & iOS ((commonMain + nonWebMain) / all *Main): ${percent(nonWeb)}%")
    }
}
