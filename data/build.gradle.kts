plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    // TODO: Apply ObjectBox plugin once dl.objectbox.io/maven is added to pluginManagement repos.
    // alias(libs.plugins.objectbox)
    alias(libs.plugins.detekt)
}

android {
    namespace = "dev.novanest.edgeagent.data"
    compileSdk = 35

    defaultConfig {
        minSdk = 28
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":llm-engine"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.coroutines.android)
    implementation(libs.timber)

    // hilt-android provides javax.inject annotations for @Inject constructor() in library modules.
    // Hilt code generation runs in :app; this module only needs the annotation APIs.
    implementation(libs.hilt.android)

    // Room — KSP handles code generation
    // https://developer.android.com/training/data-storage/room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // TODO: Uncomment ObjectBox once the plugin and repo are configured.
    // Add to pluginManagement: maven { url = uri("https://dl.objectbox.io/maven") }
    // Reference: https://docs.objectbox.io/android/android-support
    // implementation(libs.objectbox.android)
    // implementation(libs.objectbox.kotlin)

    testImplementation(libs.junit4)
    testImplementation(libs.mockk)
    testImplementation(libs.coroutines.test)
}
