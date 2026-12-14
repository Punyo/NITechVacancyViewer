import com.punyo.nitechvacancyviewer.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project

class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.devtools.ksp")

            pluginManager.withPlugin("com.android.base") {
                pluginManager.apply("com.google.dagger.hilt.android")
                dependencies.apply {
                    add("implementation", libs.findLibrary("hilt-android").get())
                    add("ksp", libs.findLibrary("hilt-android-compiler").get())
                }
            }

            pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
                dependencies.apply {
                    add("implementation", libs.findLibrary("hilt-core").get())
                    add("ksp", libs.findLibrary("hilt-android-compiler").get())
                }
            }
        }
    }
}
