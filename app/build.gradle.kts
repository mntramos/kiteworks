import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

// Same scheme as Binged/Vaulti: major.minor.patch -> major*1_000_000 + minor*10_000 + patch.
fun calculateVersionCode(versionName: String): Int {
    val (major, minor, patch) = versionName.split(".")
        .map { it.toIntOrNull() ?: 0 }
    return major * 1_000_000 + minor * 10_000 + patch
}

val version = "0.2.0"

android {
    namespace = "com.app.kiteworks"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.app.kiteworks"
        minSdk = 26
        targetSdk = 37

        versionName = version
        versionCode = calculateVersionCode(version)
    }

    signingConfigs {
        create("release") {
            storeFile = rootProject.file(
                localProperties.getProperty("RELEASE_STORE_FILE") ?: "keystore/kiteworks.jks"
            )
            storePassword = localProperties.getProperty("RELEASE_STORE_PASSWORD")
            keyAlias = localProperties.getProperty("RELEASE_KEY_ALIAS")
            keyPassword = localProperties.getProperty("RELEASE_KEY_PASSWORD")
        }
    }

    buildTypes {
        debug {
            versionNameSuffix = "-debug"
        }
        release {
            optimization {
                enable = false
            }
            if (localProperties.getProperty("RELEASE_STORE_PASSWORD") != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

@Suppress("UnstableApiUsage")
androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set("kiteworks-${variant.buildType}-$version.apk")
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.work.runtime)
    implementation(libs.okhttp)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    testImplementation(libs.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
