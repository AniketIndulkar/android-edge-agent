package dev.novanest.edgeagent.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Macrobenchmark for app startup latency and inference throughput.
 *
 * TODO: Requires a physical device runner. This file is a placeholder.
 * Reference: https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview
 *
 * To run:
 * 1. Connect a physical device (emulators are not supported for accurate benchmarks).
 * 2. Build the benchmark variant: ./gradlew :benchmark:connectedBenchmarkAndroidTest
 * 3. Results are written to a JSON file under build/outputs/benchmark/.
 *
 * For inference latency benchmarking, add a custom [Metric] that measures:
 *   - Time-to-first-token (TTFT)
 *   - Tokens per second (throughput)
 * once GemmaInferenceEngine is wired to a real LiteRT-LM model.
 */
@RunWith(AndroidJUnit4::class)
class InferenceBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun startupCold() {
        benchmarkRule.measureRepeated(
            packageName = "dev.novanest.android_edge_agent",
            metrics = listOf(StartupTimingMetric()),
            compilationMode = CompilationMode.None(),
            startupMode = StartupMode.COLD,
            iterations = 5,
        ) {
            pressHome()
            startActivityAndWait()
        }
    }

    @Test
    fun startupWarm() {
        benchmarkRule.measureRepeated(
            packageName = "dev.novanest.android_edge_agent",
            metrics = listOf(StartupTimingMetric()),
            compilationMode = CompilationMode.Partial(),
            startupMode = StartupMode.WARM,
            iterations = 5,
        ) {
            pressHome()
            startActivityAndWait()
        }
    }
}
