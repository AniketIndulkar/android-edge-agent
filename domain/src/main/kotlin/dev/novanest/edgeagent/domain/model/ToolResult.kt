package dev.novanest.edgeagent.domain.model

sealed class ToolResult {
    data class Success(val content: String) : ToolResult()
    data class Failure(val error: String) : ToolResult()
}
