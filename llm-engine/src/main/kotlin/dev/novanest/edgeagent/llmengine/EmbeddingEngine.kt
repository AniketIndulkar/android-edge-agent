package dev.novanest.edgeagent.llmengine

import timber.log.Timber

/**
 * Generates 768-dimensional text embedding vectors for semantic memory search.
 *
 * Current state: STUB — returns a zero vector so the codebase compiles and runs.
 *
 * Integration steps:
 * 1. Add MediaPipe Tasks dependency:
 *    com.google.mediapipe:tasks-text:<version>
 *    Reference: https://developers.google.com/ai-edge/mediapipe/solutions/text/text_embedder/android
 * 2. Replace [embed] body with:
 *    val embedder = TextEmbedder.createFromFile(context, modelPath)
 *    val result = embedder.embed(TextEmbedderInputs.builder(text).build())
 *    return result.embeddingResult().embeddings()[0].floatEmbedding().toFloatArray()
 * 3. Normalise the output vector (L2 norm) for cosine-similarity search in ObjectBox HNSW.
 * 4. The embedding dimension (768) must match the @HnswIndex(dimensions = 768) annotation
 *    on the MemoryEntity vector field in :data.
 */
class EmbeddingEngine {

    private val embeddingDimension = 768

    /**
     * Embed [text] into a [embeddingDimension]-dimensional float vector.
     * Returns a zero vector (stub) until the MediaPipe TextEmbedder is integrated.
     */
    suspend fun embed(text: String): FloatArray {
        Timber.d("EmbeddingEngine: stub embed for text length=${text.length}")
        // TODO: Replace with MediaPipe TextEmbedder inference.
        return FloatArray(embeddingDimension) { 0f }
    }
}
