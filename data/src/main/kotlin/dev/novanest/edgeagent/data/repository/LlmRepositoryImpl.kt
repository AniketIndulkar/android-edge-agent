package dev.novanest.edgeagent.data.repository

import dev.novanest.edgeagent.domain.model.ConversationTurn
import dev.novanest.edgeagent.domain.repository.LlmRepository
import dev.novanest.edgeagent.llmengine.GemmaInferenceEngine
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Routes LLM generation requests to GemmaInferenceEngine (LiteRT-LM stub).
 *
 * Integration checklist:
 * 1. Load a Gemma .bin model file from internal storage via AppModule.
 * 2. Call engine.init(modelPath) during app startup (or lazily on first request).
 * 3. The flow returned by engine.generate() will emit real tokens once LiteRT-LM is wired.
 * Reference: https://developers.google.com/ai-edge/litert/models/gemma
 */
class LlmRepositoryImpl @Inject constructor(
    private val engine: GemmaInferenceEngine,
) : LlmRepository {

    override fun generate(prompt: String, history: List<ConversationTurn>): Flow<String> =
        engine.generate(prompt)
}
