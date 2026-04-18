package dev.novanest.edgeagent.data.tool

import android.content.ContentResolver
import android.provider.ContactsContract
import dev.novanest.edgeagent.domain.model.ToolDefinitionMeta
import dev.novanest.edgeagent.domain.model.ToolParameter
import dev.novanest.edgeagent.domain.model.ToolResult
import dev.novanest.edgeagent.domain.tool.ToolDefinition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Queries the device's ContactsContract and returns matching contacts as JSON.
 * Requires READ_CONTACTS permission declared in the manifest.
 * Input JSON: {"name": "Alice"} — partial name match, case-insensitive.
 */
class ContactsTool @Inject constructor(
    private val contentResolver: ContentResolver,
) : ToolDefinition {

    override val meta = ToolDefinitionMeta(
        name = "search_contacts",
        description = "Search device contacts by name. Returns name and phone. Input: {\"name\": \"Alice\"}",
        parameters = listOf(
            ToolParameter(name = "name", description = "Partial contact name to search for", type = "string"),
        ),
    )

    override suspend fun execute(input: String): ToolResult = withContext(Dispatchers.IO) {
        runCatching {
            val searchName = extractName(input)
            val results = mutableListOf<String>()
            val cursor = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                ),
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
                arrayOf("%$searchName%"),
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC",
            )
            cursor?.use {
                val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val phoneIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (it.moveToNext() && results.size < MAX_RESULTS) {
                    results += """{"name":"${it.getString(nameIdx)}","phone":"${it.getString(phoneIdx)}"}"""
                }
            }
            if (results.isEmpty()) {
                ToolResult.Success("No contacts found matching '$searchName'.")
            } else {
                ToolResult.Success("[${results.joinToString(",")}]")
            }
        }.getOrElse { e -> ToolResult.Failure("ContactsTool error: ${e.message}") }
    }

    private fun extractName(json: String): String =
        Regex(""""name"\s*:\s*"([^"]+)"""").find(json)?.groupValues?.get(1)
            ?: throw IllegalArgumentException("Missing 'name' field in input: $json")

    companion object {
        private const val MAX_RESULTS = 10
    }
}
