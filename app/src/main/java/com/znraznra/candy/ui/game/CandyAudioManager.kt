package com.znraznra.candy.ui.game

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
 * Offline Audio Manager for Candy!
 * Synthesizes cozy whimsical music-box BGM and crisp candy SFX directly into tiny PCM buffers
 * so 512MB RAM devices get rich audio with zero MP3/WAV asset bloat.
 */
class CandyAudioManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var sfxEnabled: Boolean = true

    @Volatile
    var bgmEnabled: Boolean = true

    @Volatile
    private var appInForeground: Boolean = false

    private var bgmJob: Job? = null

    private val pentatonicHz = floatArrayOf(
        523.25f, // C5
        587.33f, // D5
        659.25f, // E5
        783.99f, // G5
        880.00f, // A5
        1046.50f, // C6
        1174.66f // D6
    )

    // Whimsical Pastel Macaron 3/4 waltz melody (Hz, 0f = gentle rest)
    private val waltzMelody = floatArrayOf(
        523.25f, 659.25f, 783.99f,   // C5 E5 G5
        659.25f, 783.99f, 1046.50f,  // E5 G5 C6
        880.00f, 783.99f, 659.25f,   // A5 G5 E5
        587.33f, 659.25f, 523.25f,   // D5 E5 C5
        698.46f, 880.00f, 1046.50f,  // F5 A5 C6
        783.99f, 659.25f, 587.33f,   // G5 E5 D5
        659.25f, 783.99f, 587.33f,   // E5 G5 D5
        523.25f, 0f, 0f              // C5 rest rest
    )

    // Warm accompanying bass-chord root per 3-beat measure
    private val waltzBass = floatArrayOf(
        261.63f, // C4
        261.63f, // C4
        220.00f, // A3
        196.00f, // G3
        174.61f, // F3
        196.00f, // G3
        196.00f, // G3
        261.63f  // C4
    )

    fun setForegroundState(inForeground: Boolean) {
        appInForeground = inForeground
        syncBgmPlayback()
    }

    fun updateBgmEnabled(enabled: Boolean) {
        bgmEnabled = enabled
        syncBgmPlayback()
    }

    fun syncBgmPlayback() {
        val shouldPlay = bgmEnabled && appInForeground
        if (shouldPlay && (bgmJob == null || bgmJob?.isActive != true)) {
            startBgmLoop()
        } else if (!shouldPlay) {
            stopBgmLoop()
        }
    }

    private fun startBgmLoop() {
        bgmJob?.cancel()
        bgmJob = scope.launch {
            val sampleRate = 22050
            val beatSamples = (sampleRate * 0.42f).toInt() // ~142 BPM gentle 3/4 waltz pulse
            val buffer = ShortArray(beatSamples)
            var track: AudioTrack? = null

            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(maxOf(minBuf, beatSamples * 2))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()
                var step = 0
                while (isActive && bgmEnabled && appInForeground) {
                    val noteHz = waltzMelody[step % waltzMelody.size]
                    val measureIdx = (step / 3) % waltzBass.size
                    val bassHz = if (step % 3 == 0) waltzBass[measureIdx] else 0f

                    for (i in 0 until beatSamples) {
                        val t = i.toFloat() / sampleRate
                        val melodySample = if (noteHz > 0f) {
                            val env = exp(-t * 5.2f) * (1f - exp(-t * 140f))
                            val bell = sin(2.0 * PI * noteHz * t).toFloat() +
                                0.22f * sin(2.0 * PI * (noteHz * 2.0f) * t).toFloat()
                            bell * env * 2000f
                        } else {
                            0f
                        }
                        val bassSample = if (bassHz > 0f) {
                            val bEnv = exp(-t * 2.8f) * (1f - exp(-t * 90f))
                            sin(2.0 * PI * bassHz * t).toFloat() * bEnv * 1150f
                        } else {
                            0f
                        }
                        buffer[i] = (melodySample + bassSample)
                            .toInt()
                            .coerceIn(-32767, 32767)
                            .toShort()
                    }
                    track.write(buffer, 0, beatSamples)
                    step++
                }
            } catch (_: Throwable) {
                // Gracefully ignore audio unavailability on headless/restricted environments
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun stopBgmLoop() {
        bgmJob?.cancel()
        bgmJob = null
    }

    fun playButtonTap() {
        if (!sfxEnabled) return
        playTone(freq = 680f, durationMs = 45, harmonic = false, gain = 5200f)
    }

    fun playSlide() {
        if (!sfxEnabled) return
        playTone(freq = 440f, durationMs = 34, harmonic = false, gain = 3600f)
    }

    fun playCrunch(clusterSize: Int, comboStreak: Int) {
        if (!sfxEnabled) return
        val noteIdx = (comboStreak.coerceAtLeast(0) + (clusterSize / 3)).coerceAtMost(pentatonicHz.lastIndex)
        val freq = pentatonicHz[noteIdx]
        playTone(freq = freq, durationMs = 95, harmonic = true, gain = 9000f)
    }

    fun playPowerBlast() {
        if (!sfxEnabled) return
        scope.launch {
            playToneSync(523.25f, 65, true, 8800f)
            playToneSync(783.99f, 75, true, 9000f)
            playToneSync(1046.50f, 125, true, 9200f)
        }
    }

    fun playVictory() {
        if (!sfxEnabled) return
        scope.launch {
            playToneSync(523.25f, 80, true, 8800f)
            playToneSync(659.25f, 80, true, 8800f)
            playToneSync(783.99f, 80, true, 9000f)
            playToneSync(1046.50f, 180, true, 9400f)
        }
    }

    fun playRewardClaim() {
        if (!sfxEnabled) return
        scope.launch {
            playToneSync(587.33f, 65, true, 8600f)
            playToneSync(783.99f, 65, true, 8800f)
            playToneSync(987.77f, 75, true, 9000f)
            playToneSync(1174.66f, 160, true, 9400f)
        }
    }

    fun release() {
        stopBgmLoop()
    }

    private fun playTone(freq: Float, durationMs: Int, harmonic: Boolean, gain: Float) {
        scope.launch {
            playToneSync(freq, durationMs, harmonic, gain)
        }
    }

    private fun playToneSync(freq: Float, durationMs: Int, harmonic: Boolean, gain: Float) {
        val sampleRate = 22050
        val sampleCount = (sampleRate * durationMs) / 1000
        if (sampleCount <= 0) return

        val pcm = ShortArray(sampleCount)
        for (i in 0 until sampleCount) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 14f) * (1f - exp(-t * 180f))
            val base = sin(2.0 * PI * freq * t).toFloat()
            val overtone = if (harmonic) 0.28f * sin(2.0 * PI * (freq * 1.5f) * t).toFloat() else 0f
            pcm[i] = ((base + overtone) * env * gain).toInt().coerceIn(-32767, 32767).toShort()
        }

        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferBytes = maxOf(minBuf, pcm.size * 2)
            track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 15L)
        } catch (_: Throwable) {
            // Gracefully ignore audio unavailability
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
