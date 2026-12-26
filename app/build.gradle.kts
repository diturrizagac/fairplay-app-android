plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Default API base URL per environment. Override one from the command line or CI, for example
// -Pfairplay.api.prod=https://staging.example/api/v1 (the property name is lowercase).
val defaultApiBaseUrls = mapOf(
    "LOCAL" to "http://10.0.2.2:8000/api/v1",
    "DEV" to "https://fairplay-api-dev-development.up.railway.app/api/v1",
    "PROD" to "https://fairplay-api-production-01fc.up.railway.app/api/v1",
)

// Release signing comes from Gradle properties (-Pfairplay.keystore.path=...) or the matching environment
// variables. Without all four the release build stays unsigned, so CI can still run assembleRelease.
fun releaseSigningSetting(property: String, envName: String): String? =
    ((project.findProperty(property) as String?) ?: System.getenv(envName))?.takeIf { it.isNotBlank() }

val releaseKeystorePath = releaseSigningSetting("fairplay.keystore.path", "FAIRPLAY_KEYSTORE_PATH")
val releaseStorePassword = releaseSigningSetting("fairplay.keystore.password", "FAIRPLAY_KEYSTORE_PASSWORD")
val releaseKeyAlias = releaseSigningSetting("fairplay.key.alias", "FAIRPLAY_KEY_ALIAS")
val releaseKeyPassword = releaseSigningSetting("fairplay.key.password", "FAIRPLAY_KEY_PASSWORD")

android {
    namespace = "com.iturrizaga.fairplay"
    compileSdk = 36

    defaultConfig {
        buildConfigField("String", "FAIRPLAY_API", "\"${if (providers.gradleProperty("fairplay.api").orNull == "fake") "fake" else "live"}\"")
        applicationId = "com.iturrizaga.fairplay"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Debug builds hit the local API unless overridden with -Pfairplay.env=dev|prod.
        val env = (project.findProperty("fairplay.env") as String?) ?: "local"
        buildConfigField("String", "FAIRPLAY_ENV", "\"$env\"")
        defaultApiBaseUrls.forEach { (name, default) ->
            val url = (project.findProperty("fairplay.api.${name.lowercase()}") as String?) ?: default
            buildConfigField("String", "API_BASE_URL_$name", "\"$url\"")
        }
    }

    signingConfigs {
        if (releaseKeystorePath != null && releaseStorePassword != null &&
            releaseKeyAlias != null && releaseKeyPassword != null
        ) {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            buildConfigField("String", "FAIRPLAY_ENV", "\"prod\"")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        // The UI tests run on the JVM with Robolectric and need the real strings.
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.haze)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)

    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    testImplementation(libs.junit)
    // android.jar only has stubs of org.json, so JVM tests need the real classes.
    testImplementation(libs.json)
    testImplementation(composeBom)
    testImplementation(libs.androidx.ui.test.junit4)
    testImplementation(libs.robolectric)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(composeBom)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
