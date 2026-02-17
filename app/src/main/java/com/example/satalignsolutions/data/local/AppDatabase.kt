package com.example.satalignsolutions.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.satalignsolutions.data.local.dao.AlignmentHistoryDao
import com.example.satalignsolutions.data.local.dao.UserDao
import com.example.satalignsolutions.data.local.entity.AlignmentHistoryEntity
import com.example.satalignsolutions.data.local.entity.UserEntity

/**
 * Room Database for SatAlign application
 */
@Database(
    entities = [UserEntity::class, AlignmentHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun alignmentHistoryDao(): AlignmentHistoryDao

    companion object {
        const val DATABASE_NAME = "satalign_database"
    }
}
