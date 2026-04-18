package dev.novanest.edgeagent.domain.usecase

import dev.novanest.edgeagent.domain.model.Memory
import dev.novanest.edgeagent.domain.repository.RagRepository

class SearchMemoryUseCase(private val ragRepository: RagRepository) {
    suspend operator fun invoke(query: String, topK: Int = 10): List<Memory> {
        val embedding = ragRepository.embed(query)
        return ragRepository.search(embedding, topK)
    }
}
