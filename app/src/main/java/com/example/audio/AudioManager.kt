package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.SaveManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

class AudioManager(private val context: Context, private val saveManager: SaveManager) {

    private val audioScope = CoroutineScope(Dispatchers.IO)
    private val sampleRate = 22050

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun playTone(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Float = 0.5f,
        type: String = "sine"
    ) {
        if (!saveManager.isSoundEnabled()) return

        audioScope.launch {
            try {
                val numSamples = (sampleRate * durationMs / 1000.0).toInt()
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / numSamples
                    val freq = startFreq + (endFreq - startFreq) * t
                    val period = sampleRate / freq
                    val sampleVal = when (type) {
                        "square" -> if ((i % period) < period / 2) 1.0 else -1.0
                        "saw" -> (2.0 * ((i % period) / period)) - 1.0
                        else -> sin(2.0 * Math.PI * i * freq / sampleRate)
                    }
                    val env = 1.0 - t // linear fade out
                    val valShort = (sampleVal * env * volume * Short.MAX_VALUE).toInt()
                    buffer[i] = valShort.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()

                // Release track after playback completes
                Thread.sleep(durationMs.toLong() + 50)
                track.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun playJump() {
        playTone(300.0, 700.0, 120, 0.4f, "square")
    }

    fun playCoin() {
        playTone(987.77, 1318.51, 150, 0.5f, "sine") // B5 to E6
        vibrate(30)
    }

    fun playHit() {
        playTone(180.0, 60.0, 200, 0.6f, "saw")
        vibrate(100)
    }

    fun playDefeatEnemy() {
        playTone(500.0, 150.0, 160, 0.5f, "square")
        vibrate(50)
    }

    fun playCheckpoint() {
        audioScope.launch {
            playTone(440.0, 440.0, 80, 0.4f, "sine")
            Thread.sleep(90)
            playTone(554.37, 554.37, 80, 0.4f, "sine")
            Thread.sleep(90)
            playTone(659.25, 659.25, 120, 0.5f, "sine")
        }
        vibrate(60)
    }

    fun playPowerUp() {
        audioScope.launch {
            playTone(300.0, 900.0, 250, 0.5f, "sine")
        }
        vibrate(70)
    }

    fun playButtonClick() {
        playTone(800.0, 1000.0, 40, 0.3f, "sine")
    }

    fun playVictory() {
        audioScope.launch {
            playTone(523.25, 523.25, 100, 0.5f, "sine") // C5
            Thread.sleep(110)
            playTone(659.25, 659.25, 100, 0.5f, "sine") // E5
            Thread.sleep(110)
            playTone(783.99, 783.99, 100, 0.5f, "sine") // G5
            Thread.sleep(110)
            playTone(1046.50, 1046.50, 250, 0.6f, "sine") // C6
        }
        vibrate(120)
    }

    private fun vibrate(ms: Long) {
        if (!saveManager.isVibrationEnabled()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(android.os.VibrationEffect.createOneShot(ms, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
