package com.example.satalignsolutions.domain.repository

import com.example.satalignsolutions.data.model.Satellite
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for satellite operations
 */
interface SatelliteRepository {
    suspend fun getSatellites(): Result<List<Satellite>>
    suspend fun searchSatellites(query: String): Result<List<Satellite>>
    fun getFavoriteSatellites(): Flow<List<Satellite>>
    suspend fun addToFavorites(satelliteId: String): Result<Unit>
    suspend fun removeFromFavorites(satelliteId: String): Result<Unit>
    suspend fun getSatelliteById(id: String): Result<Satellite>
}