package com.example.satalignsolutions.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.time.Instant

/**
 * Data class representing an alignment session result
 */
@Parcelize
data class AlignmentData(
    val id: String,
    val satelliteId: String,
    val satelliteName: String,
    val userLatitude: Double,
    val userLongitude: Double,
    val azimuth: Double,
    val elevation: Double,
    val lnbSkew: Double,
    val signalQuality: Int, // 0-100
    val isAligned: Boolean,
    val timestamp: Long = System.currentTimeMillis()
) : Parcelable {
    
    fun getFormattedAzimuth(): String = "%.1f°".format(azimuth)
    fun getFormattedElevation(): String = "%.1f°".format(elevation)
    fun getFormattedSkew(): String = "%.1f°".format(lnbSkew)
    fun getFormattedSignal(): String = "$signalQuality%"
    
    fun getQualityColor(): SignalQuality = when (signalQuality) {
        in 80..100 -> SignalQuality.EXCELLENT
        in 60..79 -> SignalQuality.GOOD
        in 40..59 -> SignalQuality.FAIR
        in 20..39 -> SignalQuality.POOR
        else -> SignalQuality.NO_SIGNAL
    }
}

enum class SignalQuality(val label: String, val colorRes: Int) {
    EXCELLENT("Excellent", android.R.color.holo_green_dark),
    GOOD("Bon", android.R.color.holo_green_light),
    FAIR("Moyen", android.R.color.holo_orange_light),
    POOR("Faible", android.R.color.holo_orange_dark),
    NO_SIGNAL("Aucun signal", android.R.color.holo_red_dark)
}
