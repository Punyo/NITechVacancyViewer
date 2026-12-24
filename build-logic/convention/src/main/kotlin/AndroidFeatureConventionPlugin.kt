import com.punyo.nitechvacancyviewer.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.punyo.nitechvacancyviewer.android.library")
            pluginManager.apply("com.punyo.nitechvacancyviewer.android.library.compose")
            pluginManager.apply("com.punyo.nitechvacancyviewer.hilt")

            dependencies.apply {
                add("implementation", libs.findLibrary("androidx-lifecycle-runtime-compose-android").get())
                add("implementation", libs.findLibrary("androidx-lifecycle-viewmodel-compose").get())
                add("implementation", libs.findLibrary("hilt-android-navigation-compose").get())
            }
        }
    }
}
