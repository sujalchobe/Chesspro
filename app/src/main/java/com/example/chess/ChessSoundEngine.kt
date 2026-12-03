package com.example.chess

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundPackPreset(val id: String, val displayName: String) {
    WOOD_CLASSIC("wood_classic", "Wood Classic"),
    TOURNAMENT_CRISP("tournament_crisp", "Tournament Crisp"),
    SOFT_STUDIO("soft_studio", "Soft Studio"),
    SILENT("silent", "Silent");

    companion object {
        fun fromId(id: String): SoundPackPreset = entries.firstOrNull { it.id == id } ?: WOOD_CLASSIC
    }
}

enum class ChessSoundEvent {
    MOVE,
    CAPTURE,
    CASTLE,
    CHECK,
    BRILLIANT,
    ILLEGAL
}

/**
 * 100% local zero-asset PCM acoustic chess sound synthesizer.
 * Produces tactile wooden piece placement, crisp captures, double-clack castling,
 * check chimes, and harmonic brilliant cues with zero external audio files.
 */
class ChessSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    fun play(event: ChessSoundEvent, packId: String) {
        val pack = SoundPackPreset.fromId(packId)
        if (pack == SoundPackPreset.SILENT) return
        scope.launch {
            runCatching {
                val samples = synthesize(event, pack)
                playPcm(samples)
            }
        }
    }

    private fun synthesize(event: ChessSoundEvent, pack: SoundPackPreset): ShortArray {
        val pitchScale = when (pack) {
            SoundPackPreset.WOOD_CLASSIC -> 1.0
            SoundPackPreset.TOURNAMENT_CRISP -> 1.24
            SoundPackPreset.SOFT_STUDIO -> 0.82
            SoundPackPreset.SILENT -> 1.0
        }
        val gain = when (pack) {
            SoundPackPreset.SOFT_STUDIO -> 0.42
            SoundPackPreset.TOURNAMENT_CRISP -> 0.65
            else -> 0.58
        }

        return when (event) {
            ChessSoundEvent.MOVE -> woodThock(durationMs = 70, baseFreq = 185.0 * pitchScale, noiseAmt = 0.34, gain = gain)
            ChessSoundEvent.CAPTURE -> woodThock(durationMs = 95, baseFreq = 260.0 * pitchScale, noiseAmt = 0.58, gain = gain * 1.12)
            ChessSoundEvent.CASTLE -> {
                val first = woodThock(durationMs = 60, baseFreq = 180.0 * pitchScale, noiseAmt = 0.32, gain = gain)
                val gap = ShortArray((sampleRate * 0.045).toInt())
                val second = woodThock(durationMs = 65, baseFreq = 225.0 * pitchScale, noiseAmt = 0.36, gain = gain)
                first + gap + second
            }
            ChessSoundEvent.CHECK -> chimeTone(
                durationMs = 175,
                freqs = doubleArrayOf(587.33 * pitchScale, 880.0 * pitchScale),
                gain = gain * 0.88
            )
            ChessSoundEvent.BRILLIANT -> chimeTone(
                durationMs = 240,
                freqs = doubleArrayOf(523.25 * pitchScale, 659.25 * pitchScale, 783.99 * pitchScale),
                gain = gain * 0.85
            )
            ChessSoundEvent.ILLEGAL -> chimeTone(
                durationMs = 110,
                freqs = doubleArrayOf(155.0, 142.0),
                gain = gain * 0.6
            )
        }
    }

    private fun woodThock(durationMs: Int, baseFreq: Double, noiseAmt: Double, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val buf = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 48.0)
            val body = sin(2.0 * PI * baseFreq * t) * 0.65 + sin(2.0 * PI * (baseFreq * 2.1) * t) * 0.25
            val click = (Random.nextDouble(-1.0, 1.0)) * exp(-t * 140.0) * noiseAmt
            val sample = ((body * env + click) * gain).coerceIn(-0.95, 0.95)
            buf[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return buf
    }

    private fun chimeTone(durationMs: Int, freqs: DoubleArray, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val buf = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.008).coerceAtMost(1.0)
            val decay = exp(-t * 16.0)
            var sum = 0.0
            for (f in freqs) sum += sin(2.0 * PI * f * t)
            val sample = ((sum / freqs.size) * attack * decay * gain).coerceIn(-0.95, 0.95)
            buf[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return buf
    }

    private fun playPcm(samples: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(samples.size * 2)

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
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        val sleepMs = ((samples.size.toLong() * 1000L) / sampleRate) + 40L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }
}
