package com.example.satalignsolutions.util

import kotlin.math.*

/**
 * Utility class for calculating satellite alignment angles
 * Uses trigonometric formulas to calculate azimuth, elevation, and LNB skew
 */
object SatelliteCalculator {

    private const val EARTH_RADIUS_KM = 6371.0
    private const val GEOSTATIONARY_ALTITUDE_KM = 35786.0

    /**
     * Calculates the azimuth angle (direction to point the dish)
     * @param observerLat Observer latitude in degrees
     * @param observerLon Observer longitude in degrees
     * @param satelliteLon Satellite longitude in degrees
     * @return Azimuth angle in degrees (0-360, where 0 is North)
     */
    fun calculateAzimuth(observerLat: Double, observerLon: Double, satelliteLon: Double): Double {
        val latRad = Math.toRadians(observerLat)
        val deltaLonRad = Math.toRadians(satelliteLon - observerLon)

        // Calculate azimuth using spherical trigonometry
        val y = sin(deltaLonRad)
        val x = cos(latRad) * tan(Math.toRadians(0.0)) - sin(latRad) * cos(deltaLonRad)

        // For geostationary satellites at equator (latitude = 0)
        val azimuthRad = atan2(-sin(deltaLonRad), -tan(latRad) * cos(deltaLonRad))

        var azimuth = Math.toDegrees(azimuthRad)

        // Convert to 0-360 degrees (North = 0, East = 90, South = 180, West = 270)
        azimuth = (azimuth + 360) % 360

        // Magnetic declination adjustment (simplified - should use proper magnetic model)
        return azimuth
    }

    /**
     * Calculates the elevation angle (up/down tilt of the dish)
     * @param observerLat Observer latitude in degrees
     * @param observerLon Observer longitude in degrees
     * @param satelliteLon Satellite longitude in degrees
     * @return Elevation angle in degrees (0-90, where 90 is directly overhead)
     */
    fun calculateElevation(observerLat: Double, observerLon: Double, satelliteLon: Double): Double {
        val latRad = Math.toRadians(observerLat)
        val deltaLonRad = Math.toRadians(satelliteLon - observerLon)

        // Calculate the central angle between observer and satellite ground point
        val centralAngle = acos(cos(latRad) * cos(deltaLonRad))

        // Calculate elevation using the angle to the satellite
        val earthRadius = EARTH_RADIUS_KM
        val satelliteRadius = EARTH_RADIUS_KM + GEOSTATIONARY_ALTITUDE_KM

        // Elevation angle formula
        val elevationRad = atan(
            (satelliteRadius * cos(centralAngle) - earthRadius) /
            (satelliteRadius * sin(centralAngle))
        )

        return Math.toDegrees(elevationRad).coerceIn(0.0, 90.0)
    }

    /**
     * Calculates the LNB skew/polarization angle
     * This is the rotation needed for the LNB to match satellite polarization
     * @param observerLat Observer latitude in degrees
     * @param satelliteLon Satellite longitude in degrees
     * @return Skew angle in degrees (-90 to 90)
     */
    fun calculateLnbSkew(observerLat: Double, satelliteLon: Double): Double {
        val latRad = Math.toRadians(observerLat)
        val deltaLonRad = Math.toRadians(satelliteLon)

        // Skew calculation for geostationary satellite
        val skewRad = atan2(sin(deltaLonRad), tan(latRad))
        val skew = Math.toDegrees(skewRad)

        // Adjust for southern hemisphere
        return if (observerLat < 0) {
            -skew.coerceIn(-90.0, 90.0)
        } else {
            skew.coerceIn(-90.0, 90.0)
        }
    }

    /**
     * Calculates all alignment parameters at once
     * @param observerLat Observer latitude in degrees
     * @param observerLon Observer longitude in degrees
     * @param satelliteLon Satellite longitude in degrees
     * @return AlignmentParameters containing azimuth, elevation, and skew
     */
    fun calculateAllParameters(
        observerLat: Double,
        observerLon: Double,
        satelliteLon: Double
    ): AlignmentParameters {
        return AlignmentParameters(
            azimuth = calculateAzimuth(observerLat, observerLon, satelliteLon),
            elevation = calculateElevation(observerLat, observerLon, satelliteLon),
            lnbSkew = calculateLnbSkew(observerLat, satelliteLon)
        )
    }

    /**
     * Calculates signal quality based on alignment accuracy
     * @param currentAzimuth Current azimuth reading
     * @param targetAzimuth Target azimuth
     * @param currentElevation Current elevation reading
     * @param targetElevation Target elevation
     * @return Signal quality percentage (0-100)
     */
    fun calculateSignalQuality(
        currentAzimuth: Double,
        targetAzimuth: Double,
        currentElevation: Double,
        targetElevation: Double
    ): Int {
        val azimuthDiff = abs(currentAzimuth - targetAzimuth)
        val elevationDiff = abs(currentElevation - targetElevation)

        // Calculate quality based on how close we are to target
        // Within 2 degrees = excellent, within 5 = good, etc.
        val azimuthQuality = when {
            azimuthDiff <= 2.0 -> 100
            azimuthDiff <= 5.0 -> 80
            azimuthDiff <= 10.0 -> 60
            azimuthDiff <= 20.0 -> 40
            else -> 20
        }

        val elevationQuality = when {
            elevationDiff <= 1.0 -> 100
            elevationDiff <= 3.0 -> 80
            elevationDiff <= 5.0 -> 60
            elevationDiff <= 10.0 -> 40
            else -> 20
        }

        return ((azimuthQuality + elevationQuality) / 2).coerceIn(0, 100)
    }

    /**
     * Formats angle for display
     */
    fun formatAngle(angle: Double): String {
        return "%.1f°".format(angle)
    }
}

/**
 * Data class containing alignment parameters
 */
data class AlignmentParameters(
    val azimuth: Double,
    val elevation: Double,
    val lnbSkew: Double
)
