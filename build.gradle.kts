plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    // TODO: Uncomment once ObjectBox Gradle plugin is available in your build environment.
    // ObjectBox plugin is hosted at https://dl.objectbox.io/maven — add to pluginManagement repos.
    // alias(libs.plugins.objectbox) apply false
    alias(libs.plugins.detekt) apply false
}
