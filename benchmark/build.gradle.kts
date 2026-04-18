plugins {
    alias(libs.plugins.android.test)
}

android {
    namespace = "dev.novanest.edgeagent.benchmark"
    compileSdk = 35

    defaultConfig {
        minSdk = 28
        targetSdk = 35
        testInstrumentationRunner = "androidx.benchmark.junit4.AndroidBenchmarkRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Benchmarks must run against the :app module in profileable mode.
    targetProjectPath = ":app"

    buildTypes {
        create("benchmark") {
            isDebuggable = false
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }
}

dependencies {
    implementation(libs.androidx.junit)
    implementation(libs.androidx.test.runner)
    // https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview
    implementation(libs.androidx.benchmark.macro.junit4)
}
