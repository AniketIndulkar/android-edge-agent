plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.detekt)
}

android {
    namespace = "dev.novanest.edgeagent.llmengine"
    compileSdk = 35

    defaultConfig {
        minSdk = 28
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            // MediaPipe ships arm64-v8a native libs. x86/x86_64 emulators are not supported
            // for GPU-backed Gemma inference — use a physical device or the cpu variant.
            abiFilters += "arm64-v8a"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // CMake stub kept for future JNI work — not used by MediaPipe integration.
    // Uncomment if you add custom C++ ops:
    // externalNativeBuild {
    //     cmake {
    //         path = file("CMakeLists.txt")
    //         version = "3.22.1"
    //     }
    // }
}

dependencies {
    implementation(libs.coroutines.android)
    implementation(libs.timber)

    // MediaPipe Tasks GenAI — on-device Gemma inference via LiteRT backend.
    // https://developers.google.com/mediapipe/solutions/genai/llm_inference/android
    implementation(libs.mediapipe.tasks.genai)

    testImplementation(libs.junit4)
    testImplementation(libs.coroutines.test)
}
