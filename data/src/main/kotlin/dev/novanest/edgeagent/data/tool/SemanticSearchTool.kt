package dev.novanest.edgeagent.data.tool

import dev.novanest.edgeagent.domain.model.ToolDefinitionMeta
import dev.novanest.edgeagent.domain.model.ToolParameter
import dev.novanest.edgeagent.domain.model.ToolResult
import dev.novanest.edgeagent.domain.repository.RagRepository
import dev.novanest.edgeagent.domain.tool.ToolDefinition
import javax.inject.Inject

/**
 * Performs semantic search over the agent's vector memory store.
 * Input JSON: {"query": "what did we discuss about budgets?", "topK": 3}
 */
class SemanticSearchTool @Inject constructor(
    private val ragRepository: RagRepository,
) : ToolDefinition {

    override val meta = ToolDefinitionMeta(
        name = "semantic_search",
        description = "Search past memories by semantic similarity. Input: {\"query\": \"...\", \"topK\": 3}",
        parameters = listOf(
            ToolParameter(name = "query", description = "Natural language search query", type = "string"),
            ToolParameter(name = "topK", description = "Max results to return", type = "integer", required = false),
        ),
    )

    override suspend fun execute(input: String): ToolResult = runCatching {
        val query = extractString(input, "query")
        val topK = extractInt(input, "topK") ?: 3
        val embedding = ragRepository.embed(query)
        val results = ragRepository.search(embedding, topK)
        if (results.isEmpty()) {
            ToolResult.Success("No relevant memories found.")
        } else {
            ToolResult.Success(results.joinToString("\n---\n") { it.content })
        }
    }.getOrElse { e -> ToolResult.Failure("SemanticSearchTool error: ${e.message}") }

    private fun extractString(json: String, key: String): String =
        Regex(""""$key"\s*:\s*"([^"]+)"""").find(json)?.groupValues?.get(1)
            ?: throw IllegalArgumentException("Missing '$key' field")

    private fun extractInt(json: String, key: String): Int? =
        Regex(""""$key"\s*:\s*(\d+)""").find(json)?.groupValues?.get(1)?.toIntOrNull()
}
