plugins {
    alias(libs.plugins.nitech.android.feature)
}

android {
    namespace = "com.punyo.nitechvacancyviewer.feature.setting"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.model)
    implementation(projects.core.designsystem)
    implementation(libs.androidx.core.ktx)
    implementation(libs.play.services.licenses)
}
