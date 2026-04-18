package dev.novanest.edgeagent.domain.repository

import dev.novanest.edgeagent.domain.model.ConversationTurn
import kotlinx.coroutines.flow.Flow

interface LlmRepository {
    /**
     * Generate a token stream for the given prompt and conversation history.
     * Each emitted String is one or more tokens from the model.
     *
     * TODO: When LiteRT-LM is integrated, wire this to GemmaInferenceEngine.generate().
     * Reference: https://developers.google.com/ai-edge/litert/models/gemma
     */
    fun generate(prompt: String, history: List<ConversationTurn>): Flow<String>
}
