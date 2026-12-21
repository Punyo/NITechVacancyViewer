plugins {
    alias(libs.plugins.nitech.android.feature)
}

android {
    namespace = "com.punyo.nitechvacancyviewer.feature.startup"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.model)
    implementation(projects.core.designsystem)
    implementation(libs.androidx.core.ktx)
}
