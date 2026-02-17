package com.example.satalignsolutions.domain.repository

import com.example.satalignsolutions.data.model.AlignmentData
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for alignment history operations
 */
interface AlignmentRepository {
    suspend fun saveAlignment(alignment: AlignmentData): Result<Unit>
    fun getAllAlignments(): Flow<List<AlignmentData>>
    fun getAlignmentsBySatellite(satelliteId: String): Flow<List<AlignmentData>>
    suspend fun deleteAlignment(alignmentId: String): Result<Unit>
    suspend fun clearHistory(): Result<Unit>
}