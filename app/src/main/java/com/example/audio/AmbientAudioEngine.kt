package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Self-contained ambient night-sky music synthesizer.
 *
 * TO REPLACE WITH YOUR OWN AUDIO FILE LATER:
 * 1. Drop your track as `app/src/main/res/raw/ambient_music.mp3`.
 * 2. Replace the AudioTrack loop below with Android's `MediaPlayer.create(context, R.raw.ambient_music)`
 *    with `isLooping = true`, keeping the same `start()`, `togglePlayPause()`, `toggleMute()`, and `release()` API.
 */
class AmbientAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var audioJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var isMuted = false

    @Volatile
    private var isPlaying = false

    fun start() {
        if (isPlaying) return
        isPlaying = true
        if (audioJob?.isActive == true) return
        audioJob = scope.launch {
            runSynthLoop()
        }
    }

    fun pause() {
        isPlaying = false
    }

    fun resume() {
        isPlaying = true
        if (audioJob?.isActive != true) {
            audioJob = scope.launch { runSynthLoop() }
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun release() {
        isPlaying = false
        audioJob?.cancel()
        audioJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null
    }

    private fun runSynthLoop() {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(sampleRate / 2)

        val track = try {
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
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Exception) {
            return
        }

        audioTrack = track
        track.play()

        // Gentle pentatonic moonlit arpeggio progression (Fmaj7 - Dm7 - Bbmaj7 - Csus4 feel)
        val chords = arrayOf(
            doubleArrayOf(174.61, 220.00, 261.63, 329.63, 523.25),
            doubleArrayOf(146.83, 174.61, 220.00, 261.63, 440.00),
            doubleArrayOf(116.54, 174.61, 233.08, 293.66, 392.00),
            doubleArrayOf(130.81, 196.00, 261.63, 329.63, 392.00)
        )

        val chunkFrames = 1024
        val buffer = ShortArray(chunkFrames)
        var sampleIndex = 0L
        val noteLenSamples = (sampleRate * 1.15).toLong()

        try {
            while (scope.isActive) {
                val activeGain = if (isPlaying && !isMuted) 1.0 else 0.0
                for (i in 0 until chunkFrames) {
                    if (activeGain == 0.0) {
                        buffer[i] = 0
                    } else {
                        val step = sampleIndex / noteLenSamples
                        val chordIdx = ((step / 4) % chords.size).toInt()
                        val chord = chords[chordIdx]
                        val melodyIdx = ((step * 3) % chord.size).toInt()
                        val posInNote = (sampleIndex % noteLenSamples).toDouble() / sampleRate.toDouble()
                        val t = sampleIndex.toDouble() / sampleRate.toDouble()

                        // Soft warm drone pad
                        val pad1 = sin(2.0 * PI * chord[0] * t) * 0.22
                        val pad2 = sin(2.0 * PI * chord[1] * t) * 0.14
                        val pad3 = sin(2.0 * PI * chord[2] * t) * 0.10

                        // Delicate bell/music-box chime with smooth attack & exponential decay
                        val env = (1.0 - exp(-posInNote * 28.0)) * exp(-posInNote * 2.1)
                        val melodyFreq = chord[melodyIdx]
                        val chime = (sin(2.0 * PI * melodyFreq * t) + 0.25 * sin(4.0 * PI * melodyFreq * t)) * env * 0.30

                        val sample = (pad1 + pad2 + pad3 + chime) * 0.24
                        val clamped = sample.coerceIn(-0.95, 0.95)
                        buffer[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                    }
                    sampleIndex++
                }
                track.write(buffer, 0, chunkFrames)
            }
        } catch (_: Exception) {
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Exception) {
            }
        }
    }
}
