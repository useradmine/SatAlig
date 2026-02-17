package com.example.satalignsolutions.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data class representing a Satellite entity
 * Includes predefined satellites for the SatFinderPro application
 */
@Parcelize
data class Satellite(
    val id: String,
    val name: String,
    val longitude: Double, // Satellite orbital position (positive = East, negative = West)
    val band: SatelliteBand,
    val frequency: Double, // GHz
    val polarization: Polarization,
    val symbolRate: Int? = null,
    val fec: String? = null,
    val country: String? = null,
    val region: String? = null,
    val isFavorite: Boolean = false
) : Parcelable {

    /**
     * Get formatted longitude with direction indicator
     */
    fun getFormattedLongitude(): String {
        return if (longitude >= 0) {
            "${longitude}°E"
        } else {
            "${kotlin.math.abs(longitude)}°W"
        }
    }

    companion object {
        // ============================================
        // SATELLITES FROM CAHIER DES CHARGES
        // ============================================

        /**
         * Nilesat 201 at 7°W
         * Coverage: Middle East, North Africa
         */
        val NILESAT_201 = Satellite(
            id = "nilesat-201",
            name = "Nilesat 201",
            longitude = -7.0, // 7°W
            band = SatelliteBand.KU_BAND,
            frequency = 11.8,
            polarization = Polarization.HORIZONTAL,
            country = "Egypt",
            region = "MENA",
            symbolRate = 27500,
            fec = "5/6"
        )

        /**
         * Nilesat 301 at 7°W (same orbital position)
         */
        val NILESAT_301 = Satellite(
            id = "nilesat-301",
            name = "Nilesat 301",
            longitude = -7.0, // 7°W
            band = SatelliteBand.KU_BAND,
            frequency = 12.2,
            polarization = Polarization.VERTICAL,
            country = "Egypt",
            region = "MENA",
            symbolRate = 27500,
            fec = "5/6"
        )

        /**
         * Astra 1 at 19.2°E
         * Coverage: Europe
         */
        val ASTRA_19_2E = Satellite(
            id = "astra-19.2e",
            name = "Astra 19.2°E",
            longitude = 19.2, // 19.2°E
            band = SatelliteBand.KU_BAND,
            frequency = 11.2,
            polarization = Polarization.VERTICAL,
            country = "Luxembourg",
            region = "Europe",
            symbolRate = 22000,
            fec = "5/6"
        )

        /**
         * Eutelsat 7A at 7°E
         * Coverage: Europe, Middle East, Africa
         */
        val EUTELSAT_7E = Satellite(
            id = "eutelsat-7e",
            name = "Eutelsat 7°E",
            longitude = 7.0, // 7°E
            band = SatelliteBand.KU_BAND,
            frequency = 11.4,
            polarization = Polarization.HORIZONTAL,
            country = "France",
            region = "Europe/MEA",
            symbolRate = 27500,
            fec = "3/4"
        )

        // ============================================
        // ADDITIONAL POPULAR SATELLITES
        // ============================================

        /**
         * Hotbird 13E at 13°E
         * Coverage: Europe, Middle East, North Africa
         */
        val HOTBIRD_13E = Satellite(
            id = "hotbird-13e",
            name = "Hotbird 13°E",
            longitude = 13.0, // 13°E
            band = SatelliteBand.KU_BAND,
            frequency = 11.0,
            polarization = Polarization.HORIZONTAL,
            country = "Italy",
            region = "Europe/MEA",
            symbolRate = 27500,
            fec = "3/4"
        )

        /**
         * Arabsat 5C at 20°E
         * Coverage: Middle East, Africa
         */
        val ARABSAT_20E = Satellite(
            id = "arabsat-20e",
            name = "Arabsat 20°E",
            longitude = 20.0, // 20°E
            band = SatelliteBand.KU_BAND,
            frequency = 12.5,
            polarization = Polarization.HORIZONTAL,
            country = "Saudi Arabia",
            region = "MENA",
            symbolRate = 27500,
            fec = "5/6"
        )

        /**
         * Badr 4/5/6 at 26°E
         * Coverage: Middle East, North Africa
         */
        val BADR_26E = Satellite(
            id = "badr-26e",
            name = "Badr 26°E",
            longitude = 26.0, // 26°E
            band = SatelliteBand.KU_BAND,
            frequency = 12.3,
            polarization = Polarization.VERTICAL,
            country = "Saudi Arabia",
            region = "MENA",
            symbolRate = 27500,
            fec = "5/6"
        )

        /**
         * Yahsat 1A at 52.5°E
         * Coverage: Middle East, Africa, Central Asia
         */
        val YAHSAT_52_5E = Satellite(
            id = "yahsat-52.5e",
            name = "Yahsat 52.5°E",
            longitude = 52.5, // 52.5°E
            band = SatelliteBand.KU_BAND,
            frequency = 11.8,
            polarization = Polarization.HORIZONTAL,
            country = "UAE",
            region = "MENA/Asia",
            symbolRate = 27500,
            fec = "5/6"
        )

        /**
         * Turksat 3A/4A at 42°E
         * Coverage: Turkey, Europe, Middle East
         */
        val TURKSAT_42E = Satellite(
            id = "turksat-42e",
            name = "Turksat 42°E",
            longitude = 42.0, // 42°E
            band = SatelliteBand.KU_BAND,
            frequency = 11.9,
            polarization = Polarization.VERTICAL,
            country = "Turkey",
            region = "Europe/MENA",
            symbolRate = 27500,
            fec = "3/4"
        )

        /**
         * Amos 17 at 17°E
         * Coverage: Europe, Africa
         */
        val AMOS_17E = Satellite(
            id = "amos-17e",
            name = "Amos 17°E",
            longitude = 17.0, // 17°E
            band = SatelliteBand.KU_BAND,
            frequency = 11.3,
            polarization = Polarization.HORIZONTAL,
            country = "Israel",
            region = "Europe/Africa",
            symbolRate = 30000,
            fec = "3/4"
        )

        /**
         * Eutelsat 8 West B at 8°W
         * Coverage: Africa, Middle East
         */
        val EUTELSAT_8W = Satellite(
            id = "eutelsat-8w",
            name = "Eutelsat 8°W",
            longitude = -8.0, // 8°W
            band = SatelliteBand.KU_BAND,
            frequency = 11.6,
            polarization = Polarization.VERTICAL,
            country = "France",
            region = "MEA",
            symbolRate = 27500,
            fec = "5/6"
        )

        /**
         * Get all predefined satellites
         */
        fun getAllSatellites(): List<Satellite> = listOf(
            NILESAT_201,
            NILESAT_301,
            ASTRA_19_2E,
            EUTELSAT_7E,
            HOTBIRD_13E,
            ARABSAT_20E,
            BADR_26E,
            YAHSAT_52_5E,
            TURKSAT_42E,
            AMOS_17E,
            EUTELSAT_8W
        )

        /**
         * Get satellites as specified in the cahier des charges
         * Nilesat (7°W), Astra (19.2°E), Eutelsat (7°E)
         */
        fun getRequiredSatellites(): List<Satellite> = listOf(
            NILESAT_201,
            ASTRA_19_2E,
            EUTELSAT_7E
        )

        /**
         * Get popular satellites (kept for backward compatibility)
         */
        fun getPopularSatellites(): List<Satellite> = getRequiredSatellites()
    }
}

/**
 * Enum representing satellite frequency bands
 */
enum class SatelliteBand {
    C_BAND,    // 4-8 GHz
    KU_BAND,   // 12-18 GHz
    KA_BAND    // 26.5-40 GHz
}

/**
 * Enum representing polarization types
 */
enum class Polarization {
    HORIZONTAL,
    VERTICAL,
    CIRCULAR_LEFT,
    CIRCULAR_RIGHT
}
