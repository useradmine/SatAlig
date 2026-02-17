package com.example.satalignsolutions.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.satalignsolutions.data.model.Satellite
import com.example.satalignsolutions.domain.repository.SatelliteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Satellite Selection screen
 */
@HiltViewModel
class SatelliteSelectionViewModel @Inject constructor(
    private val satelliteRepository: SatelliteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SatelliteSelectionUiState())
    val uiState: StateFlow<SatelliteSelectionUiState> = _uiState.asStateFlow()

    init {
        loadSatellites()
    }

    private fun loadSatellites() {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            satelliteRepository.getSatellites()
                .onSuccess { satellites ->
                    _uiState.update {
                        it.copy(
                            satellites = satellites,
                            filteredSatellites = satellites,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Erreur de chargement"
                        )
                    }
                }
        }
    }

    fun searchSatellites(query: String) {
        val currentSatellites = _uiState.value.satellites
        val filtered = if (query.isBlank()) {
            currentSatellites
        } else {
            currentSatellites.filter { satellite ->
                satellite.name.contains(query, ignoreCase = true) ||
                satellite.country?.contains(query, ignoreCase = true) == true ||
                satellite.region?.contains(query, ignoreCase = true) == true
            }
        }
        _uiState.update { it.copy(filteredSatellites = filtered, searchQuery = query) }
    }

    fun selectSatellite(satellite: Satellite) {
        _uiState.update { it.copy(selectedSatellite = satellite) }
    }

    fun toggleFavorite(satelliteId: String) {
        viewModelScope.launch {
            val isFavorite = _uiState.value.satellites.find { it.id == satelliteId }?.isFavorite ?: false

            if (isFavorite) {
                satelliteRepository.removeFromFavorites(satelliteId)
            } else {
                satelliteRepository.addToFavorites(satelliteId)
            }

            // Reload satellites to reflect changes
            loadSatellites()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

/**
 * UI State for Satellite Selection screen
 */
data class SatelliteSelectionUiState(
    val satellites: List<Satellite> = emptyList(),
    val filteredSatellites: List<Satellite> = emptyList(),
    val selectedSatellite: Satellite? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)
