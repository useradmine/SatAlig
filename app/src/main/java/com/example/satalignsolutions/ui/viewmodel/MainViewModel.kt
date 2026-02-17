package com.example.satalignsolutions.ui.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.satalignsolutions.data.model.AlignmentData
import com.example.satalignsolutions.data.model.Satellite
import com.example.satalignsolutions.domain.repository.AlignmentRepository
import com.example.satalignsolutions.domain.repository.SatelliteRepository
import com.example.satalignsolutions.service.LocationService
import com.example.satalignsolutions.service.OrientationData
import com.example.satalignsolutions.service.SensorService
import com.example.satalignsolutions.util.AlignmentParameters
import com.example.satalignsolutions.util.SatelliteCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * ViewModel for Main alignment screen
 * Manages location, sensor data, and alignment calculations
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val satelliteRepository: SatelliteRepository,
    private val alignmentRepository: AlignmentRepository,
    private val locationService: LocationService,
    private val sensorService: SensorService
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var currentLocation: Location? = null
    private var targetSatellite: Satellite? = null
    private var targetAzimuth: Double = 0.0
    private var targetElevation: Double = 0.0

    /**
     * Select a satellite for alignment
     */
    fun selectSatellite(satellite: Satellite) {
        targetSatellite = satellite
        _uiState.update {
            it.copy(
                selectedSatelliteName = satellite.name,
                satelliteLongitude = satellite.longitude,
                targetParameters = null,
                alignmentStatus = AlignmentStatus.IDLE
            )
        }

        // Recalculate if we have location
        currentLocation?.let { location ->
            calculateTargetParameters(location.latitude, location.longitude, satellite.longitude)
        }
    }

    /**
     * Start receiving location updates
     */
    fun startLocationUpdates() {
        if (!locationService.hasLocationPermission()) {
            _uiState.update { it.copy(error = "Permission de localisation requise") }
            return
        }

        _uiState.update { it.copy(isLoadingLocation = true) }

        viewModelScope.launch {
            try {
                // Get initial location
                val initialLocation = locationService.getCurrentLocation()
                initialLocation?.let { updateLocation(it) }

                // Start continuous updates
                locationService.getLocationUpdates().collect { location ->
                    updateLocation(location)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingLocation = false,
                        error = "Erreur de localisation: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Update current location and recalculate
     */
    private fun updateLocation(location: Location) {
        currentLocation = location

        targetSatellite?.let { satellite ->
            calculateTargetParameters(location.latitude, location.longitude, satellite.longitude)
        }

        _uiState.update {
            it.copy(
                currentLatitude = location.latitude,
                currentLongitude = location.longitude,
                isLoadingLocation = false
            )
        }
    }

    /**
     * Calculate target alignment parameters
     */
    private fun calculateTargetParameters(lat: Double, lon: Double, satLon: Double) {
        val params = SatelliteCalculator.calculateAllParameters(lat, lon, satLon)
        targetAzimuth = params.azimuth
        targetElevation = params.elevation

        _uiState.update {
            it.copy(
                targetParameters = params,
                lnbSkew = params.lnbSkew
            )
        }
    }

    /**
     * Start receiving sensor updates for real-time alignment
     */
    fun startSensorUpdates() {
        if (!sensorService.hasRequiredSensors()) {
            _uiState.update { it.copy(error = "Capteurs non disponibles") }
            return
        }

        viewModelScope.launch {
            sensorService.getOrientationUpdates().collect { orientation ->
                updateOrientation(orientation)
            }
        }
    }

    /**
     * Update orientation and calculate signal quality
     */
    private fun updateOrientation(orientation: OrientationData) {
        val currentAzimuth = orientation.azimuth.toDouble()
        val currentElevation = orientation.pitch.toDouble() + 90 // Adjust for phone orientation

        // Calculate signal quality based on alignment accuracy
        val signalQuality = if (targetSatellite != null && currentLocation != null) {
            SatelliteCalculator.calculateSignalQuality(
                currentAzimuth,
                targetAzimuth,
                currentElevation,
                targetElevation
            )
        } else {
            0
        }

        // Determine alignment status
        val alignmentStatus = when {
            signalQuality >= 80 -> AlignmentStatus.ALIGNED
            signalQuality >= 50 -> AlignmentStatus.CLOSE
            else -> AlignmentStatus.FAR
        }

        _uiState.update {
            it.copy(
                currentAzimuth = currentAzimuth,
                currentElevation = currentElevation,
                signalQuality = signalQuality,
                alignmentStatus = alignmentStatus
            )
        }
    }

    /**
     * Save current alignment to history
     */
    fun saveCurrentAlignment() {
        val satellite = targetSatellite ?: return
        val location = currentLocation ?: return

        val alignment = AlignmentData(
            id = UUID.randomUUID().toString(),
            satelliteId = satellite.id,
            satelliteName = satellite.name,
            userLatitude = location.latitude,
            userLongitude = location.longitude,
            azimuth = targetAzimuth,
            elevation = targetElevation,
            lnbSkew = _uiState.value.lnbSkew,
            signalQuality = _uiState.value.signalQuality,
            isAligned = _uiState.value.alignmentStatus == AlignmentStatus.ALIGNED
        )

        viewModelScope.launch {
            alignmentRepository.saveAlignment(alignment)
                .onSuccess {
                    _uiState.update {
                        it.copy(saveSuccess = true, error = null)
                    }
                    // Reset success flag after delay
                    kotlinx.coroutines.delay(2000)
                    _uiState.update { it.copy(saveSuccess = false) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(error = "Erreur de sauvegarde: ${error.message}")
                    }
                }
        }
    }

    /**
     * Check if alignment is close to target
     */
    fun isAlignmentGood(): Boolean {
        return _uiState.value.alignmentStatus == AlignmentStatus.ALIGNED ||
               _uiState.value.alignmentStatus == AlignmentStatus.CLOSE
    }

    /**
     * Get alignment hint message
     */
    fun getAlignmentHint(): String {
        return when (_uiState.value.alignmentStatus) {
            AlignmentStatus.ALIGNED -> "Satellite Aligné!"
            AlignmentStatus.CLOSE -> "Proche! Ajustez légèrement"
            AlignmentStatus.FAR -> "Alignement en cours..."
            AlignmentStatus.IDLE -> "Sélectionnez un satellite"
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }
}

/**
 * UI State for Main screen
 */
data class MainUiState(
    val selectedSatelliteName: String? = null,
    val satelliteLongitude: Double? = null,
    val currentLatitude: Double? = null,
    val currentLongitude: Double? = null,
    val targetParameters: AlignmentParameters? = null,
    val lnbSkew: Double = 0.0,
    val currentAzimuth: Double = 0.0,
    val currentElevation: Double = 0.0,
    val signalQuality: Int = 0,
    val alignmentStatus: AlignmentStatus = AlignmentStatus.IDLE,
    val isLoadingLocation: Boolean = false,
    val isLoadingSensors: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

/**
 * Alignment status enum
 */
enum class AlignmentStatus {
    IDLE,
    FAR,
    CLOSE,
    ALIGNED
}
