package dev.novanest.edgeagent.domain.model

data class Memory(
    val id: String,
    val content: String,
    /** 768-dimensional embedding vector from EmbeddingEngine (Gemma embeddings). */
    val embedding: FloatArray,
    val timestamp: Long,
    val source: String = "conversation",
) {
    // FloatArray requires custom equals/hashCode for correct data class behaviour.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Memory) return false
        return id == other.id && content == other.content && embedding.contentEquals(other.embedding)
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + content.hashCode()
        result = 31 * result + embedding.contentHashCode()
        return result
    }
}
