import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

// Release signing credentials are loaded from an untracked keystore.properties file
// or environment variables. Never commit keystores or passwords.
val keystoreProperties = Properties().apply {
    val keystorePropertiesFile = rootProject.file("keystore.properties")
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

fun signingValue(propertyName: String, envName: String): String? =
    keystoreProperties.getProperty(propertyName) ?: System.getenv(envName)

val releaseStoreFile = signingValue("storeFile", "SMSFORWARDER_STORE_FILE")
val releaseStorePassword = signingValue("storePassword", "SMSFORWARDER_STORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "SMSFORWARDER_KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "SMSFORWARDER_KEY_PASSWORD")
val hasReleaseSigning = listOf(
    releaseStoreFile,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword
).all { !it.isNullOrBlank() }

// AdMob IDs are loaded from an untracked admob.properties file in the project root
// (keys: appId, bannerUnitId) or environment variables ADMOB_APP_ID and
// ADMOB_BANNER_UNIT_ID. When either is missing, Google's official test IDs are used so
// builds never serve real ads by accident. Debug builds always use test ads.
val admobProperties = Properties().apply {
    val admobPropertiesFile = rootProject.file("admob.properties")
    if (admobPropertiesFile.exists()) {
        admobPropertiesFile.inputStream().use { load(it) }
    }
}

fun admobValue(propertyName: String, envName: String): String? =
    admobProperties.getProperty(propertyName)?.takeIf { it.isNotBlank() }
        ?: System.getenv(envName)?.takeIf { it.isNotBlank() }

val testAdMobAppId = "ca-app-pub-3940256099942544~3347511713"
val testAdMobBannerUnitId = "ca-app-pub-3940256099942544/9214589741"
val configuredAdMobAppId = admobValue("appId", "ADMOB_APP_ID")
val configuredAdMobBannerUnitId = admobValue("bannerUnitId", "ADMOB_BANNER_UNIT_ID")
val usingTestAds = configuredAdMobAppId == null || configuredAdMobBannerUnitId == null
val admobAppId = if (usingTestAds) testAdMobAppId else configuredAdMobAppId!!
val admobBannerUnitId = if (usingTestAds) testAdMobBannerUnitId else configuredAdMobBannerUnitId!!

android {
    namespace = "ch.benlu.smsforwarderapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "ch.benlu.smsforwarderapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["admobAppId"] = admobAppId
        buildConfigField("String", "ADMOB_BANNER_UNIT_ID", "\"$admobBannerUnitId\"")
        buildConfigField("boolean", "ADMOB_USING_TEST_ADS", usingTestAds.toString())
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = rootProject.file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            // Always use Google's test AdMob App ID in debug builds.
            manifestPlaceholders["admobAppId"] = testAdMobAppId
        }
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
    }

    lint {
        // Localized resource folders translate the older core strings only; newer strings
        // intentionally fall back to the English default strings.
        disable += "MissingTranslation"
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // WorkManager with Hilt integration
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    // Timber (Logging)
    implementation(libs.timber)

    // WebView for dark mode support
    implementation("androidx.webkit:webkit:1.12.1")

    // Ads: Google Mobile Ads (banner ads) + User Messaging Platform (consent)
    implementation(libs.play.services.ads)
    implementation(libs.user.messaging.platform)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}