package dev.novanest.edgeagent.domain.usecase

import dev.novanest.edgeagent.domain.repository.ConversationRepository

class ClearConversationUseCase(private val conversationRepository: ConversationRepository) {
    suspend operator fun invoke() = conversationRepository.clearAll()
}
