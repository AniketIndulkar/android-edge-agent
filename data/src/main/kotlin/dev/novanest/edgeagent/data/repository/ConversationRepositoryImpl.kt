package dev.novanest.edgeagent.data.repository

import dev.novanest.edgeagent.data.local.dao.ConversationDao
import dev.novanest.edgeagent.data.local.entity.ConversationTurnEntity
import dev.novanest.edgeagent.domain.model.ConversationTurn
import dev.novanest.edgeagent.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ConversationRepositoryImpl @Inject constructor(
    private val dao: ConversationDao,
) : ConversationRepository {

    override fun observeAll(): Flow<List<ConversationTurn>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getAll(): List<ConversationTurn> =
        dao.getAll().map { it.toDomain() }

    override suspend fun save(turn: ConversationTurn) =
        dao.insert(turn.toEntity())

    override suspend fun clearAll() =
        dao.deleteAll()

    private fun ConversationTurnEntity.toDomain() = ConversationTurn(
        id = id,
        role = ConversationTurn.Role.valueOf(role),
        content = content,
        timestamp = timestamp,
        toolCallJson = toolCallJson,
    )

    private fun ConversationTurn.toEntity() = ConversationTurnEntity(
        id = id,
        role = role.name,
        content = content,
        timestamp = timestamp,
        toolCallJson = toolCallJson,
    )
}
