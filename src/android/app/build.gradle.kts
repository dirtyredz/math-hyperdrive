import groovy.json.JsonSlurper
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val appVersion = Properties().apply { file("version.properties").inputStream().use { load(it) } }

val certificate = JsonSlurper().parseText(
    providers.fileContents(rootProject.layout.projectDirectory.file("releases/signing-certificate.json")).asText.get()
) as Map<*, *>
val signer = certificate["certificateSha256"].toString()
require(signer.matches(Regex("[0-9a-f]{64}")))

android {
    namespace = "com.dirtyredz.astromath"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.dirtyredz.astromath"
        buildConfigField("String", "SIGNER_SHA256", "\"$signer\"")
        minSdk = 28
        targetSdk = 36
        versionCode = appVersion.getProperty("versionCode").toInt()
        versionName = appVersion.getProperty("versionName")
    }
    signingConfigs.getByName("debug") {
        storeFile = file("validator.keystore")
        storeType = "PKCS12"
        storePassword = "android"
        keyAlias = "androiddebugkey"
        keyPassword = "android"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".dev"
        }
        release {
            applicationIdSuffix = ".debug"
        }
    }
    testOptions.unitTests.isIncludeAndroidResources = true
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
