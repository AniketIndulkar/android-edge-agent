package dev.novanest.edgeagent.domain.tool

import dev.novanest.edgeagent.domain.model.ToolDefinitionMeta
import dev.novanest.edgeagent.domain.model.ToolResult

/**
 * Contract for all tools available to the agent.
 *
 * Implementations live in :data (device tools) or :llm-engine (model-based tools).
 * Each tool is registered with ToolRegistry at app startup via DomainModule.
 *
 * To add a new tool:
 * 1. Create a class implementing ToolDefinition in :data/tool/
 * 2. Register it in DomainModule.provideToolRegistry()
 */
interface ToolDefinition {
    val meta: ToolDefinitionMeta

    /**
     * Execute the tool with the given JSON-encoded input string.
     * Must be safe to call from any coroutine context — do IO on Dispatchers.IO.
     */
    suspend fun execute(input: String): ToolResult
}
