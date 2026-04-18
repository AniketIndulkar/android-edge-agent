package dev.novanest.edgeagent.domain.model

data class ConversationTurn(
    val id: String,
    val role: Role,
    val content: String,
    val timestamp: Long,
    val toolCallJson: String? = null,
) {
    enum class Role { USER, ASSISTANT, SYSTEM }
}
