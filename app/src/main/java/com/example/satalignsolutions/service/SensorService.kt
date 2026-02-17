package com.example.satalignsolutions.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Data class representing sensor readings for orientation
 */
data class OrientationData(
    val azimuth: Float,      // 0-360 degrees (0 = North)
    val pitch: Float,        // -90 to 90 degrees
    val roll: Float,         // -180 to 180 degrees
    val accuracy: Int        // Sensor accuracy
)

/**
 * Service for managing device sensors (compass, accelerometer, gyroscope)
 */
@Singleton
class SensorService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sensorManager: SensorManager
) {
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val rotationVector: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    private var accelerometerReading = FloatArray(3)
    private var magnetometerReading = FloatArray(3)

    /**
     * Check if the device has required sensors
     */
    fun hasRequiredSensors(): Boolean {
        return (accelerometer != null && magnetometer != null) || rotationVector != null
    }

    /**
     * Get compass/rotation updates as a Flow
     */
    fun getOrientationUpdates(): Flow<OrientationData> = callbackFlow {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        accelerometerReading = event.values.clone()
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        magnetometerReading = event.values.clone()
                    }
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        // Use rotation vector for more accurate orientation
                        val rotationMatrix = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)

                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(rotationMatrix, orientation)

                        val azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        val normalizedAzimuth = (azimuth + 360) % 360

                        launch {
                            send(
                                OrientationData(
                                    azimuth = normalizedAzimuth,
                                    pitch = Math.toDegrees(orientation[1].toDouble()).toFloat(),
                                    roll = Math.toDegrees(orientation[2].toDouble()).toFloat(),
                                    accuracy = event.accuracy
                                )
                            )
                        }
                    }
                }

                // Calculate orientation from accelerometer and magnetometer
                if (rotationVector == null &&
                    event.sensor.type == Sensor.TYPE_ACCELEROMETER ||
                    event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD
                ) {
                    val rotationMatrix = FloatArray(9)
                    val orientation = FloatArray(3)

                    if (SensorManager.getRotationMatrix(
                            rotationMatrix, null,
                            accelerometerReading, magnetometerReading
                        )
                    ) {
                        SensorManager.getOrientation(rotationMatrix, orientation)

                        // Convert azimuth to degrees and normalize to 0-360
                        var azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        azimuth = (azimuth + 360) % 360

                        // Apply low-pass filter to smooth the values
                        azimuth = lowPassFilter(azimuth, lastAzimuth)
                        lastAzimuth = azimuth

                        launch {
                            send(
                                OrientationData(
                                    azimuth = azimuth,
                                    pitch = Math.toDegrees(orientation[1].toDouble()).toFloat(),
                                    roll = Math.toDegrees(orientation[2].toDouble()).toFloat(),
                                    accuracy = event.accuracy
                                )
                            )
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Handle accuracy changes if needed
            }
        }

        // Register sensors
        rotationVector?.let {
            sensorManager.registerListener(
                listener, it,
                SensorManager.SENSOR_DELAY_GAME
            )
        } ?: run {
            accelerometer?.let {
                sensorManager.registerListener(
                    listener, it,
                    SensorManager.SENSOR_DELAY_GAME
                )
            }
            magnetometer?.let {
                sensorManager.registerListener(
                    listener, it,
                    SensorManager.SENSOR_DELAY_GAME
                )
            }
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }

    private var lastAzimuth: Float = 0f

    /**
     * Simple low-pass filter to smooth compass readings
     */
    private fun lowPassFilter(current: Float, last: Float, alpha: Float = 0.1f): Float {
        return last * (1 - alpha) + current * alpha
    }

    /**
     * Get inclination (elevation) angle from accelerometer
     */
    fun getInclinationUpdates(): Flow<Float> = callbackFlow {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    // Calculate pitch (elevation angle)
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]

                    // Calculate pitch angle from accelerometer
                    val pitch = Math.toDegrees(
                        atan2(z.toDouble(), kotlin.math.sqrt((x * x + y * y).toDouble()))
                    ).toFloat()

                    launch { send(pitch) }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        accelerometer?.let {
            sensorManager.registerListener(
                listener, it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
