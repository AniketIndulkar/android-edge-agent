package dev.novanest.edgeagent.domain.orchestrator

import dev.novanest.edgeagent.domain.model.AgentState
import dev.novanest.edgeagent.domain.model.ConversationTurn
import dev.novanest.edgeagent.domain.model.Memory
import dev.novanest.edgeagent.domain.model.ToolResult
import dev.novanest.edgeagent.domain.repository.ConversationRepository
import dev.novanest.edgeagent.domain.repository.LlmRepository
import dev.novanest.edgeagent.domain.repository.RagRepository
import dev.novanest.edgeagent.domain.tool.ToolRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.util.UUID

/**
 * ReAct-style agent loop.
 *
 * Per iteration, the LLM's streamed output is split into two phases by the `Final Answer:`
 * marker:
 *   - Pre-marker tokens are buffered and surfaced as AgentState.Thinking (reasoning shown
 *     above the chat bubble).
 *   - Post-marker tokens stream live as AgentState.Responding (rendered in the bubble).
 * A TOOL:/INPUT: block before any Final Answer triggers tool dispatch and a follow-up
 * iteration. If neither marker appears, the whole output is treated as the answer on
 * completion — keeps the loop robust to models that don't strictly follow the format.
 */
class AgentOrchestrator(
    private val llmRepository: LlmRepository,
    private val ragRepository: RagRepository,
    private val toolRegistry: ToolRegistry,
    private val conversationRepository: ConversationRepository,
) {
    private val maxReactIterations = 5

    companion object {
        private val FINAL_ANSWER_REGEX = Regex("""(?i)final\s*answer:\s*""")
        // Push a reasoning snapshot at most this often to avoid recomposition storms.
        private const val REASONING_UPDATE_INTERVAL_MS = 120L
    }

    fun process(userInput: String): Flow<AgentState> = flow {
        emit(AgentState.Thinking("Retrieving memories…"))

        val queryEmbedding = ragRepository.embed(userInput)
        val memories = ragRepository.search(queryEmbedding, topK = 3)
        val history = conversationRepository.getAll()

        val availableTools = toolRegistry.getAll()
            .joinToString("\n") { "- ${it.name}: ${it.description}" }

        var prompt = buildReActPrompt(userInput, memories, history, availableTools)
        val responseBuilder = StringBuilder()

        for (iteration in 0 until maxReactIterations) {
            emit(AgentState.Thinking("Reasoning… (step ${iteration + 1})"))

            val buffer = StringBuilder()
            var answerMode = false
            var answerStart = -1
            var lastReasoningEmit = 0L

            llmRepository.generate(prompt, history).collect { token ->
                buffer.append(token)

                if (answerMode) {
                    // Every subsequent token belongs to the final answer — stream it.
                    emit(AgentState.Responding(token))
                    return@collect
                }

                val full = buffer.toString()
                val marker = FINAL_ANSWER_REGEX.find(full)
                if (marker != null) {
                    answerMode = true
                    answerStart = marker.range.last + 1
                    val reasoning = full.substring(0, marker.range.first).trim()
                    if (reasoning.isNotBlank()) {
                        emit(AgentState.Thinking(reasoning))
                    }
                    val answerSoFar = full.substring(answerStart)
                    if (answerSoFar.isNotEmpty()) {
                        emit(AgentState.Responding(answerSoFar))
                    }
                } else {
                    // Still reasoning — throttle updates so UI doesn't re-render per token.
                    val now = System.currentTimeMillis()
                    if (now - lastReasoningEmit >= REASONING_UPDATE_INTERVAL_MS) {
                        lastReasoningEmit = now
                        emit(AgentState.Thinking(full.trim()))
                    }
                }
            }

            val output = buffer.toString()
            val toolCall = if (!answerMode) parseToolCall(output) else null

            if (toolCall != null) {
                val (toolName, toolInput) = toolCall
                emit(AgentState.CallingTool(toolName, toolInput))

                val result = toolRegistry.dispatch(toolName, toolInput)
                val observation = when (result) {
                    is ToolResult.Success -> result.content
                    is ToolResult.Failure -> "ERROR: ${result.error}"
                }
                emit(AgentState.ToolResultReceived(toolName, observation, result is ToolResult.Success))

                prompt = "$prompt\n$output\nObservation: $observation\nThought:"
                continue
            }

            val answer = if (answerMode) {
                output.substring(answerStart).trim()
            } else {
                // Model produced no Final Answer marker and no tool call — treat the entire
                // output as the answer. Emit it as a single Responding chunk so the UI shows it.
                val fallback = output.trim()
                if (fallback.isNotBlank()) emit(AgentState.Responding(fallback))
                fallback
            }
            responseBuilder.append(answer)
            break
        }

        val finalText = responseBuilder.toString().trim()
        persistTurn(userInput, finalText)

        if (finalText.isNotBlank()) {
            val embedding = ragRepository.embed(finalText)
            ragRepository.store(
                Memory(
                    id = UUID.randomUUID().toString(),
                    content = finalText,
                    embedding = embedding,
                    timestamp = System.currentTimeMillis(),
                    source = "assistant",
                )
            )
        }

        emit(AgentState.Complete)
    }.flowOn(Dispatchers.IO)

    private suspend fun persistTurn(userInput: String, response: String) {
        val now = System.currentTimeMillis()
        conversationRepository.save(
            ConversationTurn(
                id = UUID.randomUUID().toString(),
                role = ConversationTurn.Role.USER,
                content = userInput,
                timestamp = now,
            )
        )
        if (response.isNotBlank()) {
            conversationRepository.save(
                ConversationTurn(
                    id = UUID.randomUUID().toString(),
                    role = ConversationTurn.Role.ASSISTANT,
                    content = response,
                    timestamp = now + 1,
                )
            )
        }
    }

    private fun buildReActPrompt(
        userInput: String,
        memories: List<Memory>,
        history: List<ConversationTurn>,
        availableTools: String,
    ): String = buildString {
        appendLine("You are an intelligent AI assistant running fully on-device.")
        appendLine("You can use tools to answer questions. Think step by step.")
        appendLine("Format: write your reasoning after 'Thought:', then either call a tool")
        appendLine("(TOOL: <name>\\nINPUT: <json>) or give 'Final Answer: <your reply>'.")
        appendLine()
        if (memories.isNotEmpty()) {
            appendLine("Relevant memories:")
            memories.forEach { appendLine("- ${it.content}") }
            appendLine()
        }
        if (history.isNotEmpty()) {
            appendLine("Conversation history:")
            history.takeLast(10).forEach { turn ->
                appendLine("${turn.role.name}: ${turn.content}")
            }
            appendLine()
        }
        if (availableTools.isNotBlank()) {
            appendLine("Available tools:")
            appendLine(availableTools)
            appendLine()
        }
        appendLine("User: $userInput")
        appendLine("Thought:")
    }

    private fun parseToolCall(text: String): Pair<String, String>? {
        val toolMatch = Regex("""(?i)TOOL:\s*(\w+)""").find(text) ?: return null
        val inputMatch = Regex("""(?i)INPUT:\s*(.+)""").find(text) ?: return null
        return toolMatch.groupValues[1].trim() to inputMatch.groupValues[1].trim()
    }
}
