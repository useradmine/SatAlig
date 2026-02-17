package com.example.satalignsolutions.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for User data
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val email: String,
    val password: String, // Hashed password
    val createdAt: Long = System.currentTimeMillis(),
    val isPremium: Boolean = false,
    val isMetric: Boolean = true,
    val darkMode: Boolean = true,
    val defaultLatitude: Double? = null,
    val defaultLongitude: Double? = null,
    val notificationsEnabled: Boolean = true
)
