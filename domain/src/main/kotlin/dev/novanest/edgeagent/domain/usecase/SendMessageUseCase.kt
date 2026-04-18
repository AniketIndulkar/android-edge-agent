package dev.novanest.edgeagent.domain.usecase

import dev.novanest.edgeagent.domain.model.AgentState
import dev.novanest.edgeagent.domain.orchestrator.AgentOrchestrator
import kotlinx.coroutines.flow.Flow

class SendMessageUseCase(private val orchestrator: AgentOrchestrator) {
    operator fun invoke(userInput: String): Flow<AgentState> =
        orchestrator.process(userInput.trim())
}
