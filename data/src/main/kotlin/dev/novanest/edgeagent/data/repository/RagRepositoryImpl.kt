package dev.novanest.edgeagent.data.repository

import dev.novanest.edgeagent.domain.model.Memory
import dev.novanest.edgeagent.domain.repository.RagRepository
import dev.novanest.edgeagent.llmengine.EmbeddingEngine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory RAG store with cosine-similarity top-K search. Survives for the process lifetime
 * only — on cold start the list is empty.
 *
 * For persistence, swap this for an ObjectBox-backed implementation with @HnswIndex on the
 * embedding field. See https://docs.objectbox.io/ann-vector-search.
 */
@Singleton
class RagRepositoryImpl @Inject constructor(
    private val embeddingEngine: EmbeddingEngine,
) : RagRepository {

    private val mutex = Mutex()
    private val memories = mutableListOf<Memory>()

    override suspend fun embed(text: String): FloatArray = embeddingEngine.embed(text)

    override suspend fun search(query: FloatArray, topK: Int): List<Memory> = mutex.withLock {
        if (memories.isEmpty()) return emptyList()
        // Blank-query special case: an empty embedding yields zero similarity for every item, so
        // return the most recent memories instead — that's what the Memory viewer screen needs.
        if (query.isEmpty() || query.all { it == 0f }) {
            return memories.sortedByDescending { it.timestamp }.take(topK)
        }
        memories
            .map { it to cosineSimilarity(query, it.embedding) }
            .sortedByDescending { it.second }
            .take(topK)
            .map { it.first }
    }

    override suspend fun store(memory: Memory) = mutex.withLock {
        memories += memory
        Unit
    }

    override suspend fun clearAll() = mutex.withLock {
        memories.clear()
    }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size || a.isEmpty()) return 0f
        var dot = 0f
        var magA = 0f
        var magB = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
            magA += a[i] * a[i]
            magB += b[i] * b[i]
        }
        val denom = kotlin.math.sqrt(magA) * kotlin.math.sqrt(magB)
        return if (denom == 0f) 0f else dot / denom
    }
}
