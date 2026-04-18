package dev.novanest.edgeagent.data.tool

import android.content.ContentResolver
import android.net.Uri
import dev.novanest.edgeagent.domain.model.ToolDefinitionMeta
import dev.novanest.edgeagent.domain.model.ToolParameter
import dev.novanest.edgeagent.domain.model.ToolResult
import dev.novanest.edgeagent.domain.tool.ToolDefinition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Reads plain-text files from the device Downloads folder via ContentResolver.
 * Input JSON: {"uri": "content://..."}
 * Requires READ_EXTERNAL_STORAGE or scoped storage access depending on API level.
 */
class ReadFileTool @Inject constructor(
    private val contentResolver: ContentResolver,
) : ToolDefinition {

    override val meta = ToolDefinitionMeta(
        name = "read_file",
        description = "Read the text content of a file from Downloads. Input: {\"uri\": \"content://...\"}",
        parameters = listOf(
            ToolParameter(name = "uri", description = "Content URI of the file", type = "string"),
        ),
    )

    override suspend fun execute(input: String): ToolResult = withContext(Dispatchers.IO) {
        runCatching {
            val uri = Uri.parse(extractUri(input))
            val text = contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
                ?: return@runCatching ToolResult.Failure("Could not open file stream")
            ToolResult.Success(text.take(MAX_CHARS))
        }.getOrElse { e -> ToolResult.Failure("ReadFileTool error: ${e.message}") }
    }

    private fun extractUri(json: String): String =
        Regex(""""uri"\s*:\s*"([^"]+)"""").find(json)?.groupValues?.get(1)
            ?: throw IllegalArgumentException("Missing 'uri' field in input: $json")

    companion object {
        private const val MAX_CHARS = 8_000
    }
}
