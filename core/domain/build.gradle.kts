plugins {
    alias(libs.plugins.nitech.jvm.library)
    alias(libs.plugins.nitech.hilt)
}

dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)
    implementation(libs.javax.inject)
}
