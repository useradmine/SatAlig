package com.example.satalignsolutions.data.repository

import com.example.satalignsolutions.data.model.Satellite
import com.example.satalignsolutions.domain.repository.SatelliteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SatelliteRepositoryImpl @Inject constructor() : SatelliteRepository {

    private val satellites = mutableListOf<Satellite>()
    private val favorites = mutableSetOf<String>()

    init {
        // Initialize with all available satellites (including Nilesat, Astra, Eutelsat)
        satellites.addAll(Satellite.getAllSatellites())
    }

    override suspend fun getSatellites(): Result<List<Satellite>> {
        return withContext(Dispatchers.IO) {
            Result.success(satellites)
        }
    }

    override suspend fun searchSatellites(query: String): Result<List<Satellite>> {
        return withContext(Dispatchers.IO) {
            val filtered = satellites.filter { satellite ->
                satellite.name.contains(query, ignoreCase = true) ||
                satellite.country?.contains(query, ignoreCase = true) == true
            }
            Result.success(filtered)
        }
    }

    override fun getFavoriteSatellites(): Flow<List<Satellite>> = flow {
        emit(satellites.filter { it.id in favorites })
    }.flowOn(Dispatchers.IO)

    override suspend fun addToFavorites(satelliteId: String): Result<Unit> {
        return try {
            favorites.add(satelliteId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeFromFavorites(satelliteId: String): Result<Unit> {
        return try {
            favorites.remove(satelliteId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSatelliteById(id: String): Result<Satellite> {
        return withContext(Dispatchers.IO) {
            satellites.find { it.id == id }?.let {
                Result.success(it)
            } ?: Result.failure(Exception("Satellite not found"))
        }
    }
}
