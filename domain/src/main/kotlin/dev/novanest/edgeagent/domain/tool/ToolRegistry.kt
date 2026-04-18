package dev.novanest.edgeagent.domain.tool

import dev.novanest.edgeagent.domain.model.ToolDefinitionMeta
import dev.novanest.edgeagent.domain.model.ToolResult

class ToolRegistry {
    private val tools = mutableMapOf<String, ToolDefinition>()

    fun register(tool: ToolDefinition) {
        tools[tool.meta.name] = tool
    }

    suspend fun dispatch(toolName: String, input: String): ToolResult {
        val tool = tools[toolName]
            ?: return ToolResult.Failure("Unknown tool: $toolName. Available: ${tools.keys.joinToString()}")
        return runCatching { tool.execute(input) }
            .getOrElse { e -> ToolResult.Failure("Tool '$toolName' threw: ${e.message}") }
    }

    fun getAll(): List<ToolDefinitionMeta> = tools.values.map { it.meta }

    fun isEnabled(toolName: String): Boolean = tools.containsKey(toolName)

    fun unregister(toolName: String) {
        tools.remove(toolName)
    }
}
