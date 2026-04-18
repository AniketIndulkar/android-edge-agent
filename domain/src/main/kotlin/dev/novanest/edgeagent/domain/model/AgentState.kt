package dev.novanest.edgeagent.domain.model

sealed class AgentState {
    /** No active processing — waiting for user input. */
    data object Idle : AgentState()

    /** LLM is generating a reasoning step. */
    data class Thinking(val step: String) : AgentState()

    /** A tool has been selected and is being invoked. */
    data class CallingTool(val toolName: String, val input: String) : AgentState()

    /** A tool returned a result (success or failure). */
    data class ToolResultReceived(val toolName: String, val result: String, val isSuccess: Boolean) : AgentState()

    /** LLM is streaming the final answer token-by-token. */
    data class Responding(val token: String) : AgentState()

    /** The full agent turn is complete. */
    data object Complete : AgentState()

    /** An unrecoverable error occurred during processing. */
    data class Error(val message: String) : AgentState()
}
