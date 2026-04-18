package dev.novanest.android_edge_agent.data

import dev.novanest.android_edge_agent.viewmodel.ModelLoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelStateHolder @Inject constructor() {
    private val _state = MutableStateFlow(ModelLoadState.IDLE)
    val state: StateFlow<ModelLoadState> = _state.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun update(state: ModelLoadState, error: String? = null) {
        _state.value = state
        _error.value = error
    }
}
