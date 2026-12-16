plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.lantern.android"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.lantern.android"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
    }

    // Release signing comes from the environment (CI secrets) or ~/.gradle/gradle.properties,
    // never from the repository. Without it, release builds are left unsigned.
    val keystore = providers.environmentVariable("LANTERN_KEYSTORE")
        .orElse(providers.gradleProperty("lantern.keystore"))
    signingConfigs {
        if (keystore.isPresent) {
            create("release") {
                storeFile = file(keystore.get())
                storePassword = secret("LANTERN_KEYSTORE_PASSWORD", "lantern.keystorePassword")
                keyAlias = secret("LANTERN_KEY_ALIAS", "lantern.keyAlias")
                keyPassword = secret("LANTERN_KEY_PASSWORD", "lantern.keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // Provided at runtime by LSPosed inside SystemUI.
    compileOnly(libs.xposed.api)
    testImplementation(libs.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

fun secret(env: String, property: String): String =
    providers.environmentVariable(env).orElse(providers.gradleProperty(property)).get()