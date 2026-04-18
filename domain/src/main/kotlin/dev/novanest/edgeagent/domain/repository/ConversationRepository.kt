package dev.novanest.edgeagent.domain.repository

import dev.novanest.edgeagent.domain.model.ConversationTurn
import kotlinx.coroutines.flow.Flow

interface ConversationRepository {
    /** Reactive stream of all conversation turns, ordered by timestamp ascending. */
    fun observeAll(): Flow<List<ConversationTurn>>

    /** One-shot snapshot of the full history (used by AgentOrchestrator at turn start). */
    suspend fun getAll(): List<ConversationTurn>

    suspend fun save(turn: ConversationTurn)

    suspend fun clearAll()
}
