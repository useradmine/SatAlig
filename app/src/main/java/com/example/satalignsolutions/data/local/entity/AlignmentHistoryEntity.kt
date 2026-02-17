package com.example.satalignsolutions.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for alignment history
 */
@Entity(tableName = "alignment_history")
data class AlignmentHistoryEntity(
    @PrimaryKey
    val id: String,
    val satelliteId: String,
    val satelliteName: String,
    val userLatitude: Double,
    val userLongitude: Double,
    val azimuth: Double,
    val elevation: Double,
    val lnbSkew: Double,
    val signalQuality: Int,
    val isAligned: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
