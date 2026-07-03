package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.util.Log
import kotlinx.coroutines.*
import kotlin.math.sin
import kotlin.math.exp
import kotlin.random.Random

enum class SoundType {
    TIBETAN_BOWL,
    GENTLE_CHIME,
    SOFT_GONG,
    OCEAN_DING,
    NONE
}

enum class AmbientType {
    RAIN,
    WIND,
    NONE
}

class AudioEngine {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var ambientJob: Job? = null
    private var ambientTrack: AudioTrack? = null
    private var isAmbientPlaying = false

    private val sampleRate = 44100

    // Pre-generated sound effects mapping
    private val pregeneratedTracks = mutableMapOf<SoundType, ShortArray>()

    init {
        // Pre-generate short sound effects to minimize playing latency
        pregenerateSounds()
    }

    private fun pregenerateSounds() {
        pregeneratedTracks[SoundType.TIBETAN_BOWL] = generateBowl(duration = 4.0)
        pregeneratedTracks[SoundType.GENTLE_CHIME] = generateChime(duration = 2.0)
        pregeneratedTracks[SoundType.SOFT_GONG] = generateGong(duration = 4.5)
        pregeneratedTracks[SoundType.OCEAN_DING] = generateOceanDing(duration = 3.0)
    }

    /**
     * Plays the requested sound effect on a background thread.
     */
    fun playPhaseSound(type: SoundType) {
        if (type == SoundType.NONE) return
        val samples = pregeneratedTracks[type] ?: return

        scope.launch {
            try {
                val sizeInBytes = samples.size * 2
                val audioTrack = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(sizeInBytes)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()
                } else {
                    @Suppress("DEPRECATION")
                    AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        sizeInBytes,
                        AudioTrack.MODE_STATIC
                    )
                }

                audioTrack.write(samples, 0, samples.size)
                audioTrack.play()

                // Wait for the track to finish playing before releasing it
                val durationMs = (samples.size * 1000L) / sampleRate
                delay(durationMs + 100)
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                Log.e("AudioEngine", "Error playing sound effect: ${e.message}", e)
            }
        }
    }

    /**
     * Starts continuous background ambient sound loop.
     */
    fun startAmbient(type: AmbientType) {
        stopAmbient()
        if (type == AmbientType.NONE) return

        isAmbientPlaying = true
        ambientJob = scope.launch(Dispatchers.IO) {
            try {
                val bufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ) * 2

                val track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(bufferSize)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()
                } else {
                    @Suppress("DEPRECATION")
                    AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufferSize,
                        AudioTrack.MODE_STREAM
                    )
                }

                ambientTrack = track
                track.play()

                val buffer = ShortArray(bufferSize / 2)
                var phase = 0.0
                var lastNoiseVal = 0.0f

                while (isActive && isAmbientPlaying) {
                    when (type) {
                        AmbientType.RAIN -> {
                            // Rain is synthesized using white noise with low-pass filtering
                            // giving a gentle, relaxing patter/shhh sound.
                            for (i in buffer.indices) {
                                val whiteNoise = (Random.nextFloat() * 2f - 1f)
                                // Simple low-pass filter
                                lastNoiseVal = 0.85f * lastNoiseVal + 0.15f * whiteNoise
                                buffer[i] = (lastNoiseVal * 4000).toInt().coerceIn(-32768, 32767).toShort()
                            }
                        }
                        AmbientType.WIND -> {
                            // Wind is low-pass filtered noise with amplitude modulation (slow sine wave)
                            // and subtle pitch/frequency filter changes.
                            for (i in buffer.indices) {
                                phase += 1.0 / sampleRate
                                // Wind amplitude modulation (slow wave, 6s period)
                                val windMod = 0.6f + 0.4f * sin(2.0 * Math.PI * phase / 6.0).toFloat()
                                val whiteNoise = (Random.nextFloat() * 2f - 1f)
                                
                                // Dynamic low pass filter cutoff depending on the wind gust
                                val filterCoeff = 0.05f + 0.05f * windMod
                                lastNoiseVal = (1f - filterCoeff) * lastNoiseVal + filterCoeff * whiteNoise
                                buffer[i] = (lastNoiseVal * windMod * 3500).toInt().coerceIn(-32768, 32767).toShort()
                            }
                        }
                        AmbientType.NONE -> break
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (e: Exception) {
                Log.e("AudioEngine", "Error in ambient loop: ${e.message}", e)
            } finally {
                try {
                    ambientTrack?.stop()
                    ambientTrack?.release()
                } catch (ignored: Exception) {}
                ambientTrack = null
            }
        }
    }

    fun stopAmbient() {
        isAmbientPlaying = false
        ambientJob?.cancel()
        ambientJob = null
        try {
            ambientTrack?.stop()
            ambientTrack?.release()
        } catch (ignored: Exception) {}
        ambientTrack = null
    }

    fun release() {
        stopAmbient()
        scope.cancel()
    }

    // Synthesis helper methods:
    private fun generateBowl(duration: Double): ShortArray {
        val totalSamples = (sampleRate * duration).toInt()
        val data = ShortArray(totalSamples)
        val f0 = 140.0 // Fundamental frequency

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val envelope = exp(-0.7 * t) // slow decay

            // Tibetan bowl has rich harmonics and warm sub-frequencies
            val s0 = sin(2.0 * Math.PI * f0 * t) * 0.6
            val s1 = sin(2.0 * Math.PI * (f0 * 2.01) * t) * 0.3 // minor frequency beating
            val s2 = sin(2.0 * Math.PI * (f0 * 3.03) * t) * 0.15
            val s3 = sin(2.0 * Math.PI * (f0 * 4.07) * t) * 0.08

            val total = (s0 + s1 + s2 + s3) * envelope
            data[i] = (total * 25000).toInt().coerceIn(-32768, 32767).toShort()
        }
        return data
    }

    private fun generateChime(duration: Double): ShortArray {
        val totalSamples = (sampleRate * duration).toInt()
        val data = ShortArray(totalSamples)
        val f0 = 987.77 // High clean note (B5)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val envelope = exp(-3.0 * t) // fast decay

            val s0 = sin(2.0 * Math.PI * f0 * t) * 0.6
            val s1 = sin(2.0 * Math.PI * (f0 * 2.0) * t) * 0.3
            val s2 = sin(2.0 * Math.PI * (f0 * 2.99) * t) * 0.15

            val total = (s0 + s1 + s2) * envelope
            data[i] = (total * 22000).toInt().coerceIn(-32768, 32767).toShort()
        }
        return data
    }

    private fun generateGong(duration: Double): ShortArray {
        val totalSamples = (sampleRate * duration).toInt()
        val data = ShortArray(totalSamples)
        val f0 = 75.0 // Deep resonant base

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val envelope = exp(-0.6 * t)

            // Deep vibrating gong sounds
            val s0 = sin(2.0 * Math.PI * f0 * t) * 0.6
            val s1 = sin(2.0 * Math.PI * (f0 * 1.5) * t) * 0.3
            val s2 = sin(2.0 * Math.PI * (f0 * 2.02) * t) * 0.2
            val s3 = sin(2.0 * Math.PI * (f0 * 3.05) * t) * 0.1
            // Ringing high metallic tone
            val sMetal = sin(2.0 * Math.PI * 450.0 * t) * 0.05 * exp(-4.0 * t)

            val total = (s0 + s1 + s2 + s3 + sMetal) * envelope
            data[i] = (total * 25000).toInt().coerceIn(-32768, 32767).toShort()
        }
        return data
    }

    private fun generateOceanDing(duration: Double): ShortArray {
        val totalSamples = (sampleRate * duration).toInt()
        val data = ShortArray(totalSamples)
        val f0 = 554.37 // C#5 crystal chime

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val envelope = exp(-1.5 * t)

            val s0 = sin(2.0 * Math.PI * f0 * t) * 0.7
            val s1 = sin(2.0 * Math.PI * (f0 * 1.61) * t) * 0.25 // complex bell-like ratio
            val s2 = sin(2.0 * Math.PI * (f0 * 2.44) * t) * 0.1

            val total = (s0 + s1 + s2) * envelope
            data[i] = (total * 22000).toInt().coerceIn(-32768, 32767).toShort()
        }
        return data
    }
}
