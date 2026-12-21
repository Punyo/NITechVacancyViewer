plugins {
    alias(libs.plugins.nitech.android.library)
    alias(libs.plugins.nitech.android.room)
    alias(libs.plugins.nitech.hilt)
}

android {
    namespace = "com.punyo.nitechvacancyviewer.core.data"
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.model)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.tink.android)
    implementation(libs.jsoup)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
}
