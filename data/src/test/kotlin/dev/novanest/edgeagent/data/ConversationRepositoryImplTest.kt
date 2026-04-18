package dev.novanest.edgeagent.data

import dev.novanest.edgeagent.data.local.dao.ConversationDao
import dev.novanest.edgeagent.data.local.entity.ConversationTurnEntity
import dev.novanest.edgeagent.data.repository.ConversationRepositoryImpl
import dev.novanest.edgeagent.domain.model.ConversationTurn
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ConversationRepositoryImplTest {

    private lateinit var dao: ConversationDao
    private lateinit var repository: ConversationRepositoryImpl

    @Before
    fun setUp() {
        dao = mockk()
        repository = ConversationRepositoryImpl(dao)
    }

    @Test
    fun `observeAll maps entities to domain models`() = runTest {
        val entity = ConversationTurnEntity(
            id = "id1",
            role = "USER",
            content = "Hello",
            timestamp = 1000L,
            toolCallJson = null,
        )
        every { dao.observeAll() } returns flowOf(listOf(entity))

        val turns = repository.observeAll().first()
        assertEquals(1, turns.size)
        assertEquals("id1", turns[0].id)
        assertEquals(ConversationTurn.Role.USER, turns[0].role)
        assertEquals("Hello", turns[0].content)
    }

    @Test
    fun `getAll returns mapped domain models`() = runTest {
        coEvery { dao.getAll() } returns listOf(
            ConversationTurnEntity("id2", "ASSISTANT", "Hi!", 2000L, null),
        )
        val turns = repository.getAll()
        assertEquals(1, turns.size)
        assertEquals(ConversationTurn.Role.ASSISTANT, turns[0].role)
    }

    @Test
    fun `save inserts entity via dao`() = runTest {
        coEvery { dao.insert(any()) } returns Unit
        val turn = ConversationTurn(
            id = "id3",
            role = ConversationTurn.Role.USER,
            content = "Test",
            timestamp = 3000L,
        )
        repository.save(turn)
        coVerify { dao.insert(match { it.id == "id3" && it.role == "USER" }) }
    }

    @Test
    fun `clearAll delegates to dao deleteAll`() = runTest {
        coEvery { dao.deleteAll() } returns Unit
        repository.clearAll()
        coVerify { dao.deleteAll() }
    }

    @Test
    fun `observeAll with empty list returns empty`() = runTest {
        every { dao.observeAll() } returns flowOf(emptyList())
        val turns = repository.observeAll().first()
        assertEquals(0, turns.size)
    }
}
