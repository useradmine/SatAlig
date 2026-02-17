package com.example.satalignsolutions.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sound and vibration manager for the application
 * Provides audio feedback for various events
 */
@Singleton
class SoundManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var toneGenerator: ToneGenerator? = null
    private var mediaPlayer: MediaPlayer? = null
    private val vibrator: Vibrator? = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    init {
        // Initialize tone generator for system sounds
        toneGenerator = try {
            ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION, 100)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Play sound when satellite is aligned
     */
    fun playAlignmentSuccessSound() {
        playTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500)
        vibrate(longArrayOf(0, 200, 100, 200))
    }

    /**
     * Play sound when alignment is close
     */
    fun playAlignmentCloseSound() {
        playTone(ToneGenerator.TONE_PROP_BEEP, 150)
        vibrate(longArrayOf(0, 100))
    }

    /**
     * Play sound when alignment is far
     */
    fun playAlignmentFarSound() {
        playTone(ToneGenerator.TONE_SUP_CONGESTION, 100)
        vibrate(longArrayOf(0, 50))
    }

    /**
     * Play success sound for actions (save, login, etc.)
     */
    fun playSuccessSound() {
        playTone(ToneGenerator.TONE_CDMA_CALLDROP_LITE, 300)
        vibrate(longArrayOf(0, 150))
    }

    /**
     * Play error sound
     */
    fun playErrorSound() {
        playTone(ToneGenerator.TONE_SUP_ERROR, 400)
        vibrate(longArrayOf(0, 300))
    }

    /**
     * Play click sound for buttons
     */
    fun playClickSound() {
        playTone(ToneGenerator.TONE_PROP_ACK, 50)
    }

    /**
     * Play notification sound
     */
    fun playNotificationSound() {
        try {
            val notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(context, notificationUri)
            ringtone?.play()
        } catch (e: Exception) {
            playTone(ToneGenerator.TONE_PROP_BEEP, 200)
        }
    }

    /**
     * Play continuous alignment beep with variable rate based on signal quality
     */
    fun playAlignmentBeep(signalQuality: Int) {
        when {
            signalQuality >= 80 -> playAlignmentSuccessSound()
            signalQuality >= 50 -> playAlignmentCloseSound()
            signalQuality > 0 -> playAlignmentFarSound()
        }
    }

    /**
     * Play tone using ToneGenerator
     */
    private fun playTone(toneType: Int, durationMs: Int) {
        try {
            toneGenerator?.startTone(toneType, durationMs)
        } catch (e: Exception) {
            // Ignore tone generation errors
        }
    }

    /**
     * Vibrate device with custom pattern
     */
    private fun vibrate(pattern: LongArray) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createWaveform(pattern, -1)
                vibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, -1)
            }
        } catch (e: Exception) {
            // Ignore vibration errors
        }
    }

    /**
     * Release resources
     */
    fun release() {
        toneGenerator?.release()
        toneGenerator = null
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
