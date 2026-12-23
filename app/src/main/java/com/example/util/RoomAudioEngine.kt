package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural sound synthesizer implemented purely with Android AudioTrack.
 * Zero external audio files and zero localStorage/SharedPreferences —
 * sound preference is synced directly from Firebase Realtime Database.
 */
class RoomAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var audioUnlocked: Boolean = false

    @Volatile
    private var soundEnabled: Boolean = true

    private var activePlaybackJob: Job? = null

    private val doorTransitionPcm: ShortArray by lazy { synthesizeDoorSequence() }
    private val pageTurnPcm: ShortArray by lazy { synthesizePageTurn() }
    private val latchClickPcm: ShortArray by lazy { synthesizeSoftLatchClick() }

    fun isSoundEnabled(): Boolean = soundEnabled

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) {
            activePlaybackJob?.cancel()
            activePlaybackJob = null
        }
    }

    fun unlockAudio() {
        audioUnlocked = true
    }

    fun playDoorOpen(includePageTurn: Boolean = false) {
        if (!canPlay()) return
        val combined = if (includePageTurn) {
            mixOffset(doorTransitionPcm, pageTurnPcm, offsetSamples = (SAMPLE_RATE * 0.28).toInt())
        } else {
            doorTransitionPcm
        }
        playPcm(combined)
    }

    fun playPageTurn() {
        if (!canPlay()) return
        playPcm(pageTurnPcm)
    }

    fun playSoftToggleConfirm() {
        if (!canPlay()) return
        playPcm(latchClickPcm)
    }

    fun release() {
        activePlaybackJob?.cancel()
        scope.cancel()
    }

    private fun canPlay(): Boolean {
        if (!soundEnabled || !audioUnlocked) return false
        val ringer = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        return ringer == AudioManager.RINGER_MODE_NORMAL
    }

    private fun playPcm(samples: ShortArray) {
        activePlaybackJob?.cancel()
        activePlaybackJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val byteSize = samples.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(byteSize)

                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()

                val format = AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()

                track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.setVolume(MASTER_VOLUME)
                track.play()

                val durationMs = (samples.size * 1000L) / SAMPLE_RATE
                kotlinx.coroutines.delay(durationMs + 80L)
            } catch (_: Throwable) {
            } finally {
                try {
                    track?.stop()
                } catch (_: Throwable) {
                }
                try {
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun synthesizeDoorSequence(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.82).toInt()
        val out = FloatArray(totalSamples)
        val rng = Random(42)

        var lp1 = 0f
        var lp2 = 0f
        var roomLp = 0f
        var phase = 0.0

        val latchStart = 0
        val latchLen = (SAMPLE_RATE * 0.065).toInt()
        val creakStart = (SAMPLE_RATE * 0.055).toInt()
        val creakLen = (SAMPLE_RATE * 0.400).toInt()

        for (i in 0 until totalSamples) {
            val tSec = i.toFloat() / SAMPLE_RATE
            val white = (rng.nextFloat() * 2f) - 1f

            roomLp += 0.018f * (white - roomLp)
            val roomFade = when {
                tSec < 0.18f -> tSec / 0.18f
                else -> exp(-3.4f * (tSec - 0.18f))
            }
            var sample = roomLp * roomFade * 0.22f

            if (i in latchStart until (latchStart + latchLen)) {
                val lt = (i - latchStart).toFloat() / SAMPLE_RATE
                val env = exp(-85f * lt)
                val body = sin(2.0 * PI * 210.0 * lt).toFloat() * 0.55f +
                    sin(2.0 * PI * 540.0 * lt).toFloat() * 0.25f +
                    white * 0.22f
                sample += body * env * 0.48f
            }

            if (i in creakStart until (creakStart + creakLen)) {
                val ct = (i - creakStart).toFloat() / creakLen
                val env = sin(PI * ct.toDouble()).toFloat().let { it * it }
                val cutoffAlpha = 0.045f + 0.035f * sin(PI * ct.toDouble()).toFloat()
                lp1 += cutoffAlpha * (white - lp1)
                lp2 += (cutoffAlpha * 0.7f) * (lp1 - lp2)

                val freq = 108.0 + 36.0 * sin(PI * ct.toDouble()) + 9.0 * sin(PI * 5.0 * ct.toDouble())
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val subtleResonance = (sin(phase) * 0.45 + sin(phase * 2.0) * 0.18).toFloat()
                sample += (lp2 * 1.15f + subtleResonance * 0.18f) * env * 0.62f
            }

            out[i] = sample.coerceIn(-1f, 1f)
        }

        return floatToPcm16(out)
    }

    private fun synthesizePageTurn(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.22).toInt()
        val out = FloatArray(totalSamples)
        val rng = Random(108)

        var hpPrev = 0f
        var hpOut = 0f
        var lpOut = 0f

        for (i in 0 until totalSamples) {
            val u = i.toFloat() / totalSamples
            val white = (rng.nextFloat() * 2f) - 1f
            hpOut = 0.86f * (hpOut + white - hpPrev)
            hpPrev = white
            lpOut += 0.22f * (hpOut - lpOut)

            val env = sin(PI * u.toDouble()).toFloat() * exp(-1.8f * (u - 0.35f).coerceAtLeast(0f))
            out[i] = (lpOut * env * 0.68f).coerceIn(-1f, 1f)
        }

        return floatToPcm16(out)
    }

    private fun synthesizeSoftLatchClick(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.08).toInt()
        val out = FloatArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val env = exp(-70f * t)
            out[i] = (sin(2.0 * PI * 320.0 * t).toFloat() * env * 0.35f).coerceIn(-1f, 1f)
        }
        return floatToPcm16(out)
    }

    private fun mixOffset(base: ShortArray, overlay: ShortArray, offsetSamples: Int): ShortArray {
        val total = maxOf(base.size, offsetSamples + overlay.size)
        val mixed = ShortArray(total)
        for (i in 0 until total) {
            val a = if (i < base.size) base[i].toInt() else 0
            val b = if (i >= offsetSamples && (i - offsetSamples) < overlay.size) {
                overlay[i - offsetSamples].toInt()
            } else 0
            mixed[i] = (a + b).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return mixed
    }

    private fun floatToPcm16(samples: FloatArray): ShortArray {
        val pcm = ShortArray(samples.size)
        for (i in samples.indices) {
            pcm[i] = (samples[i] * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return pcm
    }

    companion object {
        private const val SAMPLE_RATE = 22050
        private const val MASTER_VOLUME = 0.15f
    }
}
