package com.example.satalignsolutions.data.model

/**
 * Data class representing a User entity
 */
data class User(
    val id: String,
    val email: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isPremium: Boolean = false,
    val preferences: UserPreferences = UserPreferences()
)

data class UserPreferences(
    val isMetric: Boolean = true,
    val defaultLocation: GeoLocation? = null,
    val notificationsEnabled: Boolean = true,
    val darkMode: Boolean = true
)

data class GeoLocation(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double = 0.0
)
