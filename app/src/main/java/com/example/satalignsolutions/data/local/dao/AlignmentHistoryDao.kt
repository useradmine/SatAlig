package com.example.satalignsolutions.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.satalignsolutions.data.local.entity.AlignmentHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for Alignment History entity
 */
@Dao
interface AlignmentHistoryDao {

    @Query("SELECT * FROM alignment_history ORDER BY timestamp DESC")
    fun getAllAlignments(): Flow<List<AlignmentHistoryEntity>>

    @Query("SELECT * FROM alignment_history WHERE satelliteId = :satelliteId ORDER BY timestamp DESC")
    fun getAlignmentsBySatellite(satelliteId: String): Flow<List<AlignmentHistoryEntity>>

    @Query("SELECT * FROM alignment_history WHERE id = :alignmentId LIMIT 1")
    suspend fun getAlignmentById(alignmentId: String): AlignmentHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlignment(alignment: AlignmentHistoryEntity): Long

    @Delete
    suspend fun deleteAlignment(alignment: AlignmentHistoryEntity): Int

    @Query("DELETE FROM alignment_history WHERE id = :alignmentId")
    suspend fun deleteAlignmentById(alignmentId: String): Int

    @Query("DELETE FROM alignment_history")
    suspend fun deleteAllAlignments(): Int

    @Query("SELECT COUNT(*) FROM alignment_history")
    suspend fun getAlignmentCount(): Int

    @Query("SELECT * FROM alignment_history ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentAlignments(limit: Int): List<AlignmentHistoryEntity>
}
