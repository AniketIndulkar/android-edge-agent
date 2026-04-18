package dev.novanest.edgeagent.domain.model

data class ToolParameter(
    val name: String,
    val description: String,
    val type: String,
    val required: Boolean = true,
)

data class ToolDefinitionMeta(
    val name: String,
    val description: String,
    val parameters: List<ToolParameter>,
)
