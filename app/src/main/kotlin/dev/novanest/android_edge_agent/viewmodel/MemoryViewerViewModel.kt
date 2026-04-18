package dev.novanest.android_edge_agent.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.novanest.edgeagent.domain.model.Memory
import dev.novanest.edgeagent.domain.usecase.SearchMemoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemoryViewerViewModel @Inject constructor(
    private val searchMemoryUseCase: SearchMemoryUseCase,
) : ViewModel() {

    private val _memories = mutableStateOf<List<Memory>>(emptyList())
    val memories: State<List<Memory>> = _memories

    init {
        loadMemories()
    }

    private fun loadMemories() {
        viewModelScope.launch {
            _memories.value = searchMemoryUseCase(query = "", topK = 50)
        }
    }
}
