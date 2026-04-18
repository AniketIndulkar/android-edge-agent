package dev.novanest.android_edge_agent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.novanest.android_edge_agent.data.ModelStateHolder
import dev.novanest.edgeagent.domain.model.AgentMessage
import dev.novanest.edgeagent.domain.model.AgentState
import dev.novanest.edgeagent.domain.tool.ToolRegistry
import dev.novanest.edgeagent.domain.usecase.ClearConversationUseCase
import dev.novanest.edgeagent.domain.usecase.SendMessageUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

data class AgentUiState(
    val messages: List<AgentMessage> = emptyList(),
    val isThinking: Boolean = false,
    val thinkingStep: String? = null,
    val streamingResponse: String = "",
    val error: String? = null,
)

@HiltViewModel
class AgentViewModel @Inject constructor(
    private val sendMessageUseCase: SendMessageUseCase,
    private val clearConversationUseCase: ClearConversationUseCase,
    modelStateHolder: ModelStateHolder,
    toolRegistry: ToolRegistry,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgentUiState())
    val uiState: StateFlow<AgentUiState> = _uiState.asStateFlow()

    val modelLoadState: StateFlow<ModelLoadState> = modelStateHolder.state

    val availableTools: List<String> = toolRegistry.getAll().map { it.name }

    private var activeJob: Job? = null

    fun stopGeneration() {
        activeJob?.cancel()
        activeJob = null
        _uiState.update {
            it.copy(isThinking = false, thinkingStep = null, streamingResponse = "")
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        activeJob?.cancel()

        val userMessage = AgentMessage.UserMessage(
            id = UUID.randomUUID().toString(),
            timestamp = System.currentTimeMillis(),
            text = text,
        )
        appendMessage(userMessage)
        _uiState.update {
            it.copy(
                isThinking = true,
                thinkingStep = "Retrieving memories…",
                streamingResponse = "",
                error = null,
            )
        }

        // Throttle streaming-response UI updates to ~20Hz. Without this, every token causes
        // a full Compose recomposition of the growing Text composable, which becomes
        // expensive for long responses and creates perceptible UI jank.
        val streamingUpdateIntervalMs = 50L
        var lastStreamingUpdate = 0L
        val accumulated = StringBuilder()

        // Reasoning shown in the transient thinking indicator. When the model transitions
        // into a final answer (first Responding token) or calls a tool, flush this into a
        // persistent ThinkingStep message above the answer bubble so the user can review it.
        var pendingReasoning: String? = null
        val presetStatusLabels = setOf("Retrieving memories…")
        fun flushReasoning() {
            val r = pendingReasoning?.takeIf { it.isNotBlank() && it !in presetStatusLabels }
                ?: return
            appendMessage(
                AgentMessage.ThinkingStep(
                    id = UUID.randomUUID().toString(),
                    timestamp = System.currentTimeMillis(),
                    step = r,
                )
            )
            pendingReasoning = null
        }

        // Launch the collector on Main.immediate: state writes happen on the UI thread (cheap
        // for StateFlow + Compose), and the upstream orchestrator already runs on IO via its
        // own flowOn. A buffer decouples the IO producer from the Main consumer so fast
        // token emission never waits on recomposition.
        activeJob = viewModelScope.launch(Dispatchers.Main.immediate) {
            sendMessageUseCase(text)
                .buffer() // decouple producer from consumer
                .catch { e ->
                    Timber.e(e, "AgentOrchestrator error")
                    appendMessage(
                        AgentMessage.ErrorMessage(
                            id = UUID.randomUUID().toString(),
                            timestamp = System.currentTimeMillis(),
                            error = e.message ?: "Unknown error",
                        )
                    )
                    _uiState.update {
                        it.copy(
                            isThinking = false,
                            thinkingStep = null,
                            streamingResponse = "",
                        )
                    }
                }
                .collect { state ->
                    when (state) {
                        is AgentState.Thinking -> {
                            // Track the latest reasoning text — it gets promoted to a
                            // persistent ThinkingStep once the answer or a tool call starts.
                            pendingReasoning = state.step
                            _uiState.update {
                                it.copy(isThinking = true, thinkingStep = state.step, error = null)
                            }
                        }
                        is AgentState.CallingTool -> {
                            flushReasoning()
                            _uiState.update { it.copy(thinkingStep = "Calling ${state.toolName}…") }
                            appendMessage(
                                AgentMessage.ToolCall(
                                    id = UUID.randomUUID().toString(),
                                    timestamp = System.currentTimeMillis(),
                                    toolName = state.toolName,
                                    input = state.input,
                                )
                            )
                        }
                        is AgentState.ToolResultReceived -> {
                            appendMessage(
                                AgentMessage.ToolResultMessage(
                                    id = UUID.randomUUID().toString(),
                                    timestamp = System.currentTimeMillis(),
                                    toolName = state.toolName,
                                    result = state.result,
                                    isSuccess = state.isSuccess,
                                )
                            )
                        }
                        is AgentState.Responding -> {
                            if (accumulated.isEmpty()) flushReasoning()
                            accumulated.append(state.token)
                            val now = System.currentTimeMillis()
                            if (now - lastStreamingUpdate >= streamingUpdateIntervalMs) {
                                lastStreamingUpdate = now
                                val snapshot = accumulated.toString()
                                _uiState.update {
                                    it.copy(
                                        isThinking = false,
                                        thinkingStep = null,
                                        streamingResponse = snapshot,
                                    )
                                }
                            }
                        }
                        is AgentState.Complete -> {
                            flushReasoning()
                            val finalText = accumulated.toString()
                            if (finalText.isNotBlank()) {
                                appendMessage(
                                    AgentMessage.AssistantMessage(
                                        id = UUID.randomUUID().toString(),
                                        timestamp = System.currentTimeMillis(),
                                        text = finalText,
                                    )
                                )
                            }
                            _uiState.update {
                                it.copy(
                                    isThinking = false,
                                    thinkingStep = null,
                                    streamingResponse = "",
                                )
                            }
                            accumulated.clear()
                            lastStreamingUpdate = 0L
                        }
                        is AgentState.Error -> {
                            appendMessage(
                                AgentMessage.ErrorMessage(
                                    id = UUID.randomUUID().toString(),
                                    timestamp = System.currentTimeMillis(),
                                    error = state.message,
                                )
                            )
                            _uiState.update {
                                it.copy(
                                    isThinking = false,
                                    thinkingStep = null,
                                    streamingResponse = "",
                                )
                            }
                        }
                        AgentState.Idle -> Unit
                    }
                }
        }
    }

    fun clearConversation() {
        viewModelScope.launch {
            clearConversationUseCase()
            _uiState.update { AgentUiState() }
        }
    }

    private fun appendMessage(message: AgentMessage) {
        _uiState.update { it.copy(messages = it.messages + message) }
    }
}
