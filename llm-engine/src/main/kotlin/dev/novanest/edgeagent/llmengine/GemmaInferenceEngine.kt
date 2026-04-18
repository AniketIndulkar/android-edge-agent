package dev.novanest.edgeagent.llmengine

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInference.LlmInferenceOptions
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import timber.log.Timber
import java.util.concurrent.Executors

/**
 * On-device Gemma inference engine using the MediaPipe Tasks GenAI LLM Inference API.
 *
 * Threading:
 * All MediaPipe calls run on a dedicated single-thread executor. This keeps inference off
 * the shared IO pool (preventing starvation) and serializes access to the native LlmInference
 * instance (MediaPipe is not safe to call concurrently from multiple threads).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GemmaInferenceEngine(private val context: Context) {

    private var llmInference: LlmInference? = null

    private val inferenceExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "gemma-inference").apply { isDaemon = true }
    }
    private val inferenceDispatcher = inferenceExecutor.asCoroutineDispatcher()

    fun init(modelPath: String, maxTokens: Int = 1024) {
        close()
        Timber.d("GemmaInferenceEngine: loading model from $modelPath")

        val options = LlmInferenceOptions.builder()
            .setModelPath(modelPath)
            .setMaxTokens(maxTokens)
            .build()

        llmInference = LlmInference.createFromOptions(context, options)
        Timber.i("GemmaInferenceEngine: model loaded successfully")
    }

    /**
     * Stream the model's response to [prompt] token by token.
     *
     * Runs entirely on the dedicated inference dispatcher. An unlimited buffer sits between
     * the native callback and the collector so that slow UI rendering never creates
     * backpressure on the model (which would stall token generation).
     *
     * @throws IllegalStateException if [init] has not been called yet.
     */
    fun generate(prompt: String): Flow<String> = callbackFlow {
        val inference = checkNotNull(llmInference) {
            "GemmaInferenceEngine is not initialised. Call init(modelPath) first."
        }

        Timber.d("GemmaInferenceEngine: generating response for prompt length=${prompt.length}")

        try {
            inference.generateResponseAsync(prompt) { partialResult: String, done: Boolean ->
                if (partialResult.isNotEmpty()) {
                    // Unlimited buffer below → trySend never drops and never blocks.
                    trySend(partialResult)
                }
                if (done) {
                    Timber.d("GemmaInferenceEngine: generation complete")
                    close()
                }
            }
        } catch (t: Throwable) {
            Timber.e(t, "GemmaInferenceEngine: generate failed")
            close(t)
            return@callbackFlow
        }

        // Suspends the inference-dispatcher coroutine until the model signals done,
        // or the collector cancels. MediaPipe 0.10.x has no public cancel for an
        // in-flight generation; if the user cancels, the native run finishes in the
        // background and its callbacks are silently dropped.
        awaitClose()
    }
        .buffer(capacity = Channel.UNLIMITED)
        .flowOn(inferenceDispatcher)

    fun close() {
        llmInference?.close()
        llmInference = null
        Timber.d("GemmaInferenceEngine: resources released")
    }
}
