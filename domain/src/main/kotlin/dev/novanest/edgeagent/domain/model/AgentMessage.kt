package dev.novanest.edgeagent.domain.model

sealed class AgentMessage {
    abstract val id: String
    abstract val timestamp: Long

    data class UserMessage(
        override val id: String,
        override val timestamp: Long,
        val text: String,
    ) : AgentMessage()

    data class AssistantMessage(
        override val id: String,
        override val timestamp: Long,
        val text: String,
    ) : AgentMessage()

    data class ThinkingStep(
        override val id: String,
        override val timestamp: Long,
        val step: String,
    ) : AgentMessage()

    data class ToolCall(
        override val id: String,
        override val timestamp: Long,
        val toolName: String,
        val input: String,
    ) : AgentMessage()

    data class ToolResultMessage(
        override val id: String,
        override val timestamp: Long,
        val toolName: String,
        val result: String,
        val isSuccess: Boolean,
    ) : AgentMessage()

    data class ErrorMessage(
        override val id: String,
        override val timestamp: Long,
        val error: String,
    ) : AgentMessage()
}
