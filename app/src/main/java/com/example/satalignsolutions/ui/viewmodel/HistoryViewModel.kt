package com.example.satalignsolutions.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.satalignsolutions.data.model.AlignmentData
import com.example.satalignsolutions.domain.repository.AlignmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for History screen
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val alignmentRepository: AlignmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            alignmentRepository.getAllAlignments()
                .collect { alignments ->
                    _uiState.update {
                        it.copy(
                            alignments = alignments,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun deleteAlignment(alignmentId: String) {
        viewModelScope.launch {
            alignmentRepository.deleteAlignment(alignmentId)
                .onSuccess {
                    // Item will be removed automatically through Flow collection
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(error = error.message ?: "Erreur de suppression")
                    }
                }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            alignmentRepository.clearHistory()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            alignments = emptyList(),
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            error = error.message ?: "Erreur de suppression",
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

/**
 * UI State for History screen
 */
data class HistoryUiState(
    val alignments: List<AlignmentData> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
