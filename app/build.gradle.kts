plugins {
    alias(libs.plugins.nitech.android.application)
    alias(libs.plugins.nitech.hilt)
    alias(libs.plugins.nitech.android.room)
    alias(libs.plugins.google.android.gms.oss.licenses.plugin)
}

android {
    namespace = "com.punyo.nitechvacancyviewer"
    defaultConfig {
        applicationId = "com.punyo.nitechvacancyviewer"
        // TODO: 大画面対応
        targetSdk = 37
        versionCode = providers.gradleProperty("APP_VERSION_CODE").get().toInt()
        versionName = providers.gradleProperty("APP_VERSION_NAME").get()
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        create("release") {
            keyAlias = System.getenv("RELEASE_KEYSTORE_ALIAS")
            keyPassword = System.getenv("RELEASE_KEYSTORE_KEY_PASSWORD")
            storeFile =
                file("./release.keystore")
            storePassword = System.getenv("RELEASE_KEYSTORE_STORE_PASSWORD")
        }
    }
    buildTypes {
        release {
            optimization {
                enable = true
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            versionNameSuffix = "-release"
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            versionNameSuffix = "-debug"
        }
        create("staging") {
            matchingFallbacks += listOf("release")
            optimization {
                enable = true
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            versionNameSuffix = "-staging"
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.domain)
    implementation(projects.core.data)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose.android)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.play.services.licenses)
    implementation(libs.coil.compose)
    implementation(libs.tink.android)
    implementation(libs.accompanist.flowlayout)
    implementation(libs.jsoup)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.hilt.android.navigation.compose)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.ui.test.junit4)

    debugImplementation(libs.androidx.ui.test.manifest)
}
