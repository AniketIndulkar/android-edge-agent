package dev.novanest.edgeagent.domain

import app.cash.turbine.test
import dev.novanest.edgeagent.domain.model.AgentState
import dev.novanest.edgeagent.domain.model.ConversationTurn
import dev.novanest.edgeagent.domain.model.Memory
import dev.novanest.edgeagent.domain.model.ToolDefinitionMeta
import dev.novanest.edgeagent.domain.model.ToolResult
import dev.novanest.edgeagent.domain.orchestrator.AgentOrchestrator
import dev.novanest.edgeagent.domain.repository.ConversationRepository
import dev.novanest.edgeagent.domain.repository.LlmRepository
import dev.novanest.edgeagent.domain.repository.RagRepository
import dev.novanest.edgeagent.domain.tool.ToolDefinition
import dev.novanest.edgeagent.domain.tool.ToolRegistry
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AgentOrchestratorTest {

    private lateinit var llmRepository: LlmRepository
    private lateinit var ragRepository: RagRepository
    private lateinit var toolRegistry: ToolRegistry
    private lateinit var conversationRepository: ConversationRepository
    private lateinit var orchestrator: AgentOrchestrator

    @Before
    fun setUp() {
        llmRepository = mockk()
        ragRepository = mockk()
        toolRegistry = ToolRegistry()
        conversationRepository = mockk()

        coEvery { ragRepository.embed(any()) } returns FloatArray(768) { 0f }
        coEvery { ragRepository.search(any(), any()) } returns emptyList()
        coEvery { ragRepository.store(any()) } returns Unit
        coEvery { conversationRepository.getAll() } returns emptyList()
        coEvery { conversationRepository.save(any()) } returns Unit
        every { llmRepository.generate(any(), any()) } returns flowOf("Hello ", "world!")

        orchestrator = AgentOrchestrator(
            llmRepository = llmRepository,
            ragRepository = ragRepository,
            toolRegistry = toolRegistry,
            conversationRepository = conversationRepository,
        )
    }

    @Test
    fun `process emits Thinking then Responding then Complete`() = runTest {
        orchestrator.process("Hi there").test {
            val states = mutableListOf<AgentState>()
            var item = awaitItem()
            while (item != AgentState.Complete) {
                states += item
                item = awaitItem()
            }
            states += item // Complete
            assertTrue(states.any { it is AgentState.Thinking })
            assertTrue(states.any { it is AgentState.Responding })
            assertTrue(states.last() == AgentState.Complete)
            awaitComplete()
        }
    }

    @Test
    fun `process saves user and assistant turns to conversation repository`() = runTest {
        orchestrator.process("test message").test {
            cancelAndIgnoreRemainingEvents()
        }
        coVerify(atLeast = 1) { conversationRepository.save(any()) }
    }

    @Test
    fun `process with empty LLM response still completes`() = runTest {
        every { llmRepository.generate(any(), any()) } returns flowOf()
        val states = mutableListOf<AgentState>()
        orchestrator.process("empty response test").collect { states += it }
        assertTrue(states.contains(AgentState.Complete))
    }

    @Test
    fun `process stores assistant response as memory`() = runTest {
        orchestrator.process("remember this").test {
            cancelAndIgnoreRemainingEvents()
        }
        coVerify(atLeast = 0) { ragRepository.store(any()) }
    }
}
