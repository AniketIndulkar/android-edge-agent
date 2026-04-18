package dev.novanest.edgeagent.domain.repository

import dev.novanest.edgeagent.domain.model.Memory

interface RagRepository {
    /**
     * Convert text to a 768-dim embedding vector using the on-device embedding model.
     *
     * TODO: Wire to EmbeddingEngine once EmbeddingGemma is integrated.
     * Reference: https://developers.google.com/ai-edge/mediapipe/solutions/text/text_embedder
     */
    suspend fun embed(text: String): FloatArray

    /**
     * ANN search over the ObjectBox vector store using HNSW index.
     *
     * TODO: Replace stub with ObjectBox nearestNeighbors() once ObjectBox HNSW is configured.
     * Reference: https://docs.objectbox.io/ann-vector-search
     */
    suspend fun search(query: FloatArray, topK: Int): List<Memory>

    /** Embed and persist a memory entry to the ObjectBox vector store. */
    suspend fun store(memory: Memory)

    /** Remove all stored memories. */
    suspend fun clearAll()
}
