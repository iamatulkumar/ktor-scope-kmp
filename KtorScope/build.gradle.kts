import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.androidLint)
    alias(libs.plugins.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.vanniktech.maven.publish)
}
val kspIosSimulatorArm64 by configurations.creating
val kspIosX64 by configurations.creating
val kspIosArm64 by configurations.creating

group = "io.github.iamatulkumar"
version = "0.0.4"


kotlin {

    // Target declarations - add or remove as needed below. These define
    // which platforms this KMP module supports.
    // See: https://kotlinlang.org/docs/multiplatform-discover-project.html#targets
    androidLibrary {
        namespace = "io.github.iamatulkumar"
        compileSdk = 36
        minSdk = 24

        withHostTestBuilder {
        }

        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    // For iOS targets, this is also where you should
    // configure native binary output. For more information, see:
    // https://kotlinlang.org/docs/multiplatform-build-native-binaries.html#build-xcframeworks

    // A step-by-step guide on how to include this library in an XCode
    // project can be found here:
    // https://developer.android.com/kotlin/multiplatform/migrate
    val xcfName = "KtorScopeKit"

    iosX64 {
        binaries.framework {
            baseName = xcfName
        }
    }

    iosArm64 {
        binaries.framework {
            baseName = xcfName
        }
    }

    iosSimulatorArm64 {
        binaries.framework {
            baseName = xcfName
        }
    }

    // Source set declarations.
    // Declaring a target automatically creates a source set with the same name. By default, the
    // Kotlin Gradle Plugin creates additional source sets that depend on each other, since it is
    // common to share sources between related targets.
    // See: https://kotlinlang.org/docs/multiplatform-hierarchy.html
    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.kotlin.stdlib)
                implementation(libs.kotlinx.serialization)
                // Add KMP dependencies here

                implementation(libs.kotlinx.coroutines.core)
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(compose.components.uiToolingPreview)
                implementation(libs.navigation.compose)
                implementation(libs.kotlinx.serialization)
                implementation(libs.androidx.lifecycle.viewmodelCompose)

                implementation(libs.ktor.serialization.kotlinx.json)
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.logging)
                implementation(libs.ktor.client.content.negotiation)

                implementation(libs.kotlinx.coroutines.core)

                implementation(libs.material.icons.core.v173)
            }
        }

        commonTest {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }

        androidMain {
            dependencies {
                // Add Android-specific dependencies here. Note that this source set depends on
                // commonMain by default and will correctly pull the Android artifacts of any KMP
                // dependencies declared in commonMain.
                implementation(libs.kotlinx.coroutines.android)
                implementation(libs.androidx.core.ktx)
            }
        }

        getByName("androidDeviceTest") {
            dependencies {
                implementation(libs.androidx.runner)
                implementation(libs.androidx.core)
                implementation(libs.androidx.testExt.junit)
            }
        }

        iosMain {
            dependencies {
                // Add iOS-specific dependencies here. This a source set created by Kotlin Gradle
                // Plugin (KGP) that each specific iOS target (e.g., iosX64) depends on as
                // part of KMP’s default source set hierarchy. Note that this source set depends
                // on common by default and will correctly pull the iOS artifacts of any
                // KMP dependencies declared in commonMain.
                implementation(libs.ktor.client.darwin)
            }
        }
    }

}

room {
    schemaDirectory("$projectDir/schemas")

}

dependencies {
    commonMainApi(libs.room.runtime)
    commonMainApi(libs.sqlite.bundled)
    kspAndroid(libs.room.compiler)
    kspIosSimulatorArm64(libs.room.compiler)
    kspIosX64(libs.room.compiler)
    kspIosArm64(libs.room.compiler)
}

// Load properties from local.properties and set them for the plugin
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { localProperties.load(it) }
    // Set Maven Central credentials from local.properties
    val mavenUsername = localProperties.getProperty("mavenCentralUsername")
    val mavenPassword = localProperties.getProperty("mavenCentralPassword")
    if (mavenUsername != null) {
        System.setProperty("mavenCentralUsername", mavenUsername)
    }
    if (mavenPassword != null) {
        System.setProperty("mavenCentralPassword", mavenPassword)
    }
    // Set signing properties from local.properties
    val signingKeyId = localProperties.getProperty("signing.keyId")
    val signingPassword = localProperties.getProperty("signing.password")
    val signingKeyFile = localProperties.getProperty("signing.key") ?: localProperties.getProperty("signing.secretKeyRingFile")
    if (signingKeyId != null) {
        System.setProperty("signing.keyId", signingKeyId)
    }
    if (signingPassword != null) {
        System.setProperty("signing.password", signingPassword)
    }
    if (signingKeyFile != null) {
        System.setProperty("signing.secretKeyRingFile", signingKeyFile)
    }
}

mavenPublishing {
    coordinates("io.github.iamatulkumar", "ktorscope-kmp", "0.0.4")

    pom {
        name.set("KtorScope")
        description.set("A Kotlin Multiplatform library for inspecting and debugging Ktor HTTP client requests")
        inceptionYear.set("2024")
        url.set("https://github.com/iamatulkumar/KtorScope")
        
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        
        developers {
            developer {
                id.set("iamatulkumar")
                name.set("atulkumar")
                email.set("iamatul9074@gmail.com")
                url.set("https://github.com/iamatulkumar")
            }
        }
        
        scm {
            url.set("https://github.com/iamatulkumar/KtorScope")
            connection.set("scm:git:git://github.com/iamatulkumar/KtorScope.git")
            developerConnection.set("scm:git:ssh://git@github.com/iamatulkumar/KtorScope.git")
        }
    }

    publishToMavenCentral(
        host = com.vanniktech.maven.publish.SonatypeHost.CENTRAL_PORTAL,
        automaticRelease = true
    )
    
    // Sign all publications - required for Maven Central
    signAllPublications()
}