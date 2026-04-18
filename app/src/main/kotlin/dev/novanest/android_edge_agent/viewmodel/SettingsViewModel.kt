package dev.novanest.android_edge_agent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.novanest.android_edge_agent.data.ModelPreferences
import dev.novanest.android_edge_agent.data.ModelStateHolder
import dev.novanest.edgeagent.domain.repository.RagRepository
import dev.novanest.edgeagent.domain.usecase.ClearConversationUseCase
import dev.novanest.edgeagent.llmengine.GemmaInferenceEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

enum class ModelLoadState { IDLE, LOADING, LOADED, ERROR }

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val inferenceEngine: GemmaInferenceEngine,
    private val ragRepository: RagRepository,
    private val clearConversationUseCase: ClearConversationUseCase,
    private val modelPreferences: ModelPreferences,
    private val modelStateHolder: ModelStateHolder,
) : ViewModel() {

    val modelLoadState: StateFlow<ModelLoadState> = modelStateHolder.state
    val errorMessage: StateFlow<String?> = modelStateHolder.error

    /** The last-saved model path, pre-populated in the Settings text field. */
    val savedModelPath: String? get() = modelPreferences.modelPath

    init {
        // Auto-load the model on app start if a path was previously saved (or default exists).
        if (modelStateHolder.state.value == ModelLoadState.IDLE) {
            val saved = modelPreferences.modelPath
            if (!saved.isNullOrBlank()) loadModel(saved)
        }
    }

    fun setModelPath(path: String) {
        if (path.isBlank()) return
        modelPreferences.modelPath = path
        loadModel(path)
    }

    private fun loadModel(path: String) {
        viewModelScope.launch(Dispatchers.IO) {
            modelStateHolder.update(ModelLoadState.LOADING)
            runCatching { inferenceEngine.init(path) }
                .onSuccess { modelStateHolder.update(ModelLoadState.LOADED) }
                .onFailure { e ->
                    Timber.e(e, "Failed to load model from $path")
                    modelStateHolder.update(ModelLoadState.ERROR, e.message ?: "Unknown error")
                }
        }
    }

    fun clearMemory() {
        viewModelScope.launch { ragRepository.clearAll() }
    }

    fun clearConversation() {
        viewModelScope.launch { clearConversationUseCase() }
    }
}
