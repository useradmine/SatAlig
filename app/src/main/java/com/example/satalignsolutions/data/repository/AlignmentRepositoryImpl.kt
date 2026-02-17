package com.example.satalignsolutions.data.repository

import com.example.satalignsolutions.data.local.dao.AlignmentHistoryDao
import com.example.satalignsolutions.data.model.AlignmentData
import com.example.satalignsolutions.data.model.toEntity
import com.example.satalignsolutions.data.model.toModel
import com.example.satalignsolutions.domain.repository.AlignmentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of AlignmentRepository using Room Database
 */
@Singleton
class AlignmentRepositoryImpl @Inject constructor(
    private val alignmentHistoryDao: AlignmentHistoryDao
) : AlignmentRepository {

    override suspend fun saveAlignment(alignment: AlignmentData): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                alignmentHistoryDao.insertAlignment(alignment.toEntity())
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override fun getAllAlignments(): Flow<List<AlignmentData>> {
        return alignmentHistoryDao.getAllAlignments()
            .map { entities ->
                entities.map { it.toModel() }
            }
    }

    override fun getAlignmentsBySatellite(satelliteId: String): Flow<List<AlignmentData>> {
        return alignmentHistoryDao.getAlignmentsBySatellite(satelliteId)
            .map { entities ->
                entities.map { it.toModel() }
            }
    }

    override suspend fun deleteAlignment(alignmentId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                alignmentHistoryDao.deleteAlignmentById(alignmentId)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun clearHistory(): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                alignmentHistoryDao.deleteAllAlignments()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
