package com.example.player

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class AudioSynthesizer {

    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val sampleRate = 44100
    private var isPlaying = false
    private var currentPattern = 1
    private var volume = 0.65f
    private var bassBoostFactor = 1.0f

    init {
        initAudioTrack()
    }

    private fun initAudioTrack() {
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = minBufferSize.coerceAtLeast(sampleRate * 2)

            audioTrack = AudioTrack.Builder()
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
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (e: Exception) {
            Log.e("AudioSynthesizer", "Error creating AudioTrack", e)
        }
    }

    fun start(melodyPattern: Int, bassBoost: Float = 0.8f) {
        currentPattern = melodyPattern
        bassBoostFactor = 1.0f + (bassBoost * 0.6f)
        if (isPlaying) return
        isPlaying = true

        synthJob?.cancel()
        synthJob = scope.launch {
            try {
                if (audioTrack == null || audioTrack?.state != AudioTrack.STATE_INITIALIZED) {
                    initAudioTrack()
                }
                audioTrack?.play()
                generateSynthLoop()
            } catch (e: Exception) {
                Log.e("AudioSynthesizer", "Error in playback loop", e)
            }
        }
    }

    fun pause() {
        isPlaying = false
        synthJob?.cancel()
        try {
            audioTrack?.pause()
            audioTrack?.flush()
        } catch (e: Exception) {
            Log.e("AudioSynthesizer", "Error pausing AudioTrack", e)
        }
    }

    fun stop() {
        isPlaying = false
        synthJob?.cancel()
        try {
            audioTrack?.stop()
            audioTrack?.flush()
        } catch (e: Exception) {
            Log.e("AudioSynthesizer", "Error stopping AudioTrack", e)
        }
    }

    fun updateParams(melodyPattern: Int, bassBoost: Float) {
        currentPattern = melodyPattern
        bassBoostFactor = 1.0f + (bassBoost * 0.6f)
    }

    private suspend fun generateSynthLoop() {
        val notes = when (currentPattern) {
            1 -> listOf(220.0, 261.63, 329.63, 392.0, 440.0, 329.63) // Synth A minor Pentatonic
            2 -> listOf(261.63, 329.63, 392.0, 493.88, 523.25, 392.0) // C Major 7 Lo-fi
            3 -> listOf(293.66, 369.99, 440.0, 587.33, 440.0, 369.99) // D Major Acoustic
            4 -> listOf(146.83, 174.61, 220.0, 293.66, 220.0, 174.61) // Deep Bass EDM (D2-D3)
            else -> listOf(196.0, 246.94, 293.66, 392.0, 293.66) // Warm G Folk
        }

        val stepDurationMs = 450
        val samplesPerStep = (sampleRate * (stepDurationMs / 1000.0)).toInt()
        val buffer = ShortArray(samplesPerStep * 2) // Stereo: L + R

        var stepIndex = 0
        var phaseMain = 0.0
        var phaseHarmonic = 0.0
        var phaseBass = 0.0

        while (isPlaying && scope.isActive) {
            val baseFreq = notes[stepIndex % notes.size]
            val bassFreq = baseFreq / 2.0
            val harmonicFreq = baseFreq * 1.5 // fifth harmonic

            for (i in 0 until samplesPerStep) {
                val t = i.toDouble() / samplesPerStep
                // Gentle ADSR Envelope (Attack - Decay)
                val envelope = when {
                    t < 0.1 -> t / 0.1
                    t > 0.7 -> (1.0 - t) / 0.3
                    else -> 1.0
                }

                phaseMain += 2.0 * PI * baseFreq / sampleRate
                phaseHarmonic += 2.0 * PI * harmonicFreq / sampleRate
                phaseBass += 2.0 * PI * bassFreq / sampleRate

                val mainWave = sin(phaseMain)
                val harmonicWave = sin(phaseHarmonic) * 0.3
                val bassWave = sin(phaseBass) * (0.5 * bassBoostFactor)

                val mixed = (mainWave + harmonicWave + bassWave) * envelope * volume * 0.28
                val sampleValue = (mixed * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()

                // Stereo panning subtle motion
                val panL = 0.85 + 0.15 * sin(phaseBass * 0.05)
                val panR = 0.85 - 0.15 * sin(phaseBass * 0.05)

                buffer[i * 2] = (sampleValue * panL).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                buffer[i * 2 + 1] = (sampleValue * panR).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }

            try {
                audioTrack?.write(buffer, 0, buffer.size)
            } catch (e: Exception) {
                break
            }

            stepIndex++
        }
    }

    fun release() {
        stop()
        try {
            audioTrack?.release()
            audioTrack = null
        } catch (e: Exception) {
            Log.e("AudioSynthesizer", "Error releasing AudioTrack", e)
        }
    }
}
