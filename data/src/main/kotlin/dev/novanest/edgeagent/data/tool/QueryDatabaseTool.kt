package dev.novanest.edgeagent.data.tool

import androidx.room.RoomDatabase
import dev.novanest.edgeagent.data.local.db.AgentDatabase
import dev.novanest.edgeagent.domain.model.ToolDefinitionMeta
import dev.novanest.edgeagent.domain.model.ToolParameter
import dev.novanest.edgeagent.domain.model.ToolResult
import dev.novanest.edgeagent.domain.tool.ToolDefinition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Runs a read-only raw SQL query on the Room database.
 * Only SELECT statements are permitted — any other statement is rejected.
 * Input JSON: {"query": "SELECT * FROM conversation_turns LIMIT 5"}
 */
class QueryDatabaseTool @Inject constructor(
    private val database: AgentDatabase,
) : ToolDefinition {

    override val meta = ToolDefinitionMeta(
        name = "query_database",
        description = "Run a read-only SQL SELECT on the local conversation database.",
        parameters = listOf(
            ToolParameter(name = "query", description = "SQL SELECT statement", type = "string"),
        ),
    )

    override suspend fun execute(input: String): ToolResult = withContext(Dispatchers.IO) {
        runCatching {
            val sql = extractQuery(input)
            require(sql.trimStart().uppercase().startsWith("SELECT")) {
                "Only SELECT statements are permitted."
            }
            val cursor = database.openHelper.readableDatabase.query(sql)
            val result = buildString {
                val cols = (0 until cursor.columnCount).map { cursor.getColumnName(it) }
                appendLine(cols.joinToString(" | "))
                while (cursor.moveToNext()) {
                    appendLine(cols.indices.map { cursor.getString(it) ?: "NULL" }.joinToString(" | "))
                }
            }
            cursor.close()
            ToolResult.Success(result.ifBlank { "(no rows)" })
        }.getOrElse { e -> ToolResult.Failure("QueryDatabaseTool error: ${e.message}") }
    }

    private fun extractQuery(json: String): String =
        Regex(""""query"\s*:\s*"([^"]+)"""").find(json)?.groupValues?.get(1)
            ?: throw IllegalArgumentException("Missing 'query' field in input: $json")
}
