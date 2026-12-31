plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serial) apply false
}
allprojects {
    layout.buildDirectory.set(file("C:/GradleBuild/Roots/" + project.path.replace(":", "_").trimStart('_')))
}