package com.example.satalignsolutions.data.model

import com.example.satalignsolutions.data.local.entity.AlignmentHistoryEntity
import com.example.satalignsolutions.data.local.entity.UserEntity
import java.security.MessageDigest

/**
 * Extension functions to convert between Domain Models and Room Entities
 */

// User conversions
fun User.toEntity(password: String): UserEntity {
    return UserEntity(
        id = id,
        name = name,
        email = email,
        password = password.toHash(),
        createdAt = createdAt,
        isPremium = isPremium,
        isMetric = preferences.isMetric,
        darkMode = preferences.darkMode,
        defaultLatitude = preferences.defaultLocation?.latitude,
        defaultLongitude = preferences.defaultLocation?.longitude,
        notificationsEnabled = preferences.notificationsEnabled
    )
}

fun UserEntity.toModel(): User {
    return User(
        id = id,
        email = email,
        name = name,
        createdAt = createdAt,
        isPremium = isPremium,
        preferences = UserPreferences(
            isMetric = isMetric,
            darkMode = darkMode,
            defaultLocation = if (defaultLatitude != null && defaultLongitude != null) {
                GeoLocation(
                    latitude = defaultLatitude,
                    longitude = defaultLongitude,
                    altitude = 0.0
                )
            } else null,
            notificationsEnabled = notificationsEnabled
        )
    )
}

// AlignmentData conversions
fun AlignmentData.toEntity(): AlignmentHistoryEntity {
    return AlignmentHistoryEntity(
        id = id,
        satelliteId = satelliteId,
        satelliteName = satelliteName,
        userLatitude = userLatitude,
        userLongitude = userLongitude,
        azimuth = azimuth,
        elevation = elevation,
        lnbSkew = lnbSkew,
        signalQuality = signalQuality,
        isAligned = isAligned,
        timestamp = timestamp
    )
}

fun AlignmentHistoryEntity.toModel(): AlignmentData {
    return AlignmentData(
        id = id,
        satelliteId = satelliteId,
        satelliteName = satelliteName,
        userLatitude = userLatitude,
        userLongitude = userLongitude,
        azimuth = azimuth,
        elevation = elevation,
        lnbSkew = lnbSkew,
        signalQuality = signalQuality,
        isAligned = isAligned,
        timestamp = timestamp
    )
}

// Helper function to hash password (simple SHA-256)
private fun String.toHash(): String {
    return MessageDigest.getInstance("SHA-256")
        .digest(toByteArray())
        .fold(StringBuilder()) { sb, it -> sb.append("%02x".format(it)) }
        .toString()
}
