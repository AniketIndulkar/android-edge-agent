package dev.novanest.edgeagent.data.tool

import dev.novanest.edgeagent.domain.model.ConversationTurn
import dev.novanest.edgeagent.domain.model.ToolDefinitionMeta
import dev.novanest.edgeagent.domain.model.ToolParameter
import dev.novanest.edgeagent.domain.model.ToolResult
import dev.novanest.edgeagent.domain.repository.LlmRepository
import dev.novanest.edgeagent.domain.tool.ToolDefinition
import kotlinx.coroutines.flow.toList
import javax.inject.Inject

/**
 * Summarises a block of text by calling the on-device LLM with a summarisation prompt.
 * Input JSON: {"text": "Long text to summarise..."}
 */
class SummariseTool @Inject constructor(
    private val llmRepository: LlmRepository,
) : ToolDefinition {

    override val meta = ToolDefinitionMeta(
        name = "summarise",
        description = "Summarise a block of text using the on-device LLM. Input: {\"text\": \"...\"}",
        parameters = listOf(
            ToolParameter(name = "text", description = "Text to summarise", type = "string"),
        ),
    )

    override suspend fun execute(input: String): ToolResult = runCatching {
        val text = extractText(input)
        val prompt = "Summarise the following text concisely in 3 sentences:\n\n$text\n\nSummary:"
        val tokens = llmRepository.generate(prompt, emptyList<ConversationTurn>()).toList()
        ToolResult.Success(tokens.joinToString("").trim())
    }.getOrElse { e -> ToolResult.Failure("SummariseTool error: ${e.message}") }

    private fun extractText(json: String): String =
        Regex(""""text"\s*:\s*"((?:[^"\\]|\\.)*)"""").find(json)?.groupValues?.get(1)
            ?: throw IllegalArgumentException("Missing 'text' field in input: $json")
}
