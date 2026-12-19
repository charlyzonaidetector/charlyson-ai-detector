package com.example.forensic

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Plays ONLY a smooth, lush, futuristic sci-fi movie-soundtrack MELODY
 * (zero beeps, zero ticks, zero laser chirps) synthesized in 44.1 kHz stereo PCM.
 *
 * Progression (8.0s seamless loop):
 *   Dm9 -> Bbmaj7 -> Fmaj9 -> Cmaj7/A
 * Layers:
 *   1. Velvety wide-stereo celestial synth pad
 *   2. Deep smooth sustained sub-bass / cello foundation
 *   3. Soaring legato sci-fi melody with subtle vibrato & concert-hall stereo echo
 */
class RobotScanSoundPlayer {

    companion object {
        private const val SAMPLE_RATE = 44_100
        private const val CHANNELS = 2
        private const val PLAYBACK_GAIN = 0.85f
        private const val LOOP_DURATION_MS = 8_000
    }

    private val isPlaying = AtomicBoolean(false)

    @Volatile
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var playbackThread: Thread? = null

    private val melodyPcm: ShortArray by lazy { buildSciFiMelodyLoop() }

    fun startLooping() {
        if (isPlaying.getAndSet(true)) return

        val thread = Thread({
            val samples = melodyPcm
            val byteSize = samples.size * 2
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(8192)

                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()

                val format = AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()

                track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(maxOf(minBuf, byteSize))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.setVolume(PLAYBACK_GAIN)
                val frameCount = samples.size / CHANNELS
                track.setLoopPoints(0, frameCount, -1)

                if (!isPlaying.get()) {
                    track.release()
                    return@Thread
                }

                audioTrack = track
                track.play()

                while (isPlaying.get()) {
                    Thread.sleep(60L)
                }
            } catch (_: InterruptedException) {
                // Normal stop when scanning ends or user mutes
            } catch (_: Throwable) {
                // Gracefully ignore audio unavailability
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Throwable) {
                }
                if (audioTrack === track) {
                    audioTrack = null
                }
                isPlaying.set(false)
            }
        }, "SciFiMelodySoundThread").apply {
            isDaemon = true
        }
        playbackThread = thread
        thread.start()
    }

    fun stop() {
        isPlaying.set(false)
        val thread = playbackThread
        playbackThread = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
        } catch (_: Throwable) {
        }
        thread?.interrupt()
    }

    fun release() {
        stop()
    }

    private fun buildSciFiMelodyLoop(): ShortArray {
        val frames = (SAMPLE_RATE * LOOP_DURATION_MS) / 1000
        val left = DoubleArray(frames)
        val right = DoubleArray(frames)

        // 1. Lush warm cinematic chord pads (Dm9 -> Bbmaj7 -> Fmaj9 -> C/A)
        data class PadChord(val startMs: Int, val durMs: Int, val bassHz: Double, val tonesHz: List<Double>)
        val chords = listOf(
            // Dm9: D2 bass, F3 - A3 - C4 - E4
            PadChord(0, 2500, 73.42, listOf(174.61, 220.00, 261.63, 329.63)),
            // Bbmaj7: Bb1 bass, D3 - F3 - A3 - D4
            PadChord(2000, 2500, 58.27, listOf(146.83, 174.61, 220.00, 293.66)),
            // Fmaj9: F2 bass, A3 - C4 - E4 - G4
            PadChord(4000, 2500, 87.31, listOf(220.00, 261.63, 329.63, 392.00)),
            // Cmaj7/A gentle floating cadence: A1/C2 bass, G3 - B3 - E4 - C5
            PadChord(6000, 2500, 65.41, listOf(196.00, 246.94, 329.63, 261.63))
        )
        for (chord in chords) {
            mixWarmSubDrone(left, right, chord.startMs, chord.durMs, chord.bassHz, amp = 0.28)
            mixCelestialPadChord(left, right, chord.startMs, chord.durMs, chord.tonesHz, amp = 0.085)
        }

        // 2. Smooth soaring sci-fi soundtrack melody (legato singing notes, zero beeps)
        data class MelodyNote(
            val startMs: Int,
            val durMs: Int,
            val freqHz: Double,
            val pan: Double,
            val amp: Double
        )
        val melody = listOf(
            // Phrase 1 over Dm9 — contemplative rise
            MelodyNote(120, 980, 440.00, -0.22, 0.24),    // A4
            MelodyNote(950, 1080, 523.25, 0.16, 0.25),    // C5

            // Phrase 2 over Bbmaj7 — emotional soaring lift
            MelodyNote(1950, 920, 587.33, 0.25, 0.27),    // D5
            MelodyNote(2780, 1280, 440.00, -0.18, 0.24),  // A4

            // Phrase 3 over Fmaj9 — bright celestial climax
            MelodyNote(3960, 840, 523.25, -0.10, 0.26),   // C5
            MelodyNote(4680, 820, 659.25, 0.28, 0.29),    // E5
            MelodyNote(5380, 840, 698.46, 0.12, 0.30),    // F5 peak

            // Phrase 4 over Cmaj7 — graceful floating return to Dm9
            MelodyNote(6080, 940, 659.25, -0.24, 0.27),   // E5
            MelodyNote(6880, 760, 523.25, 0.18, 0.24),    // C5
            MelodyNote(7480, 1020, 392.00, 0.0, 0.22)     // G4 (wraps smoothly into A4)
        )
        for (note in melody) {
            mixLegatoMelodyNote(left, right, note.startMs, note.durMs, note.freqHz, note.pan, note.amp)
        }

        // 3. Ethereal shimmering counter-melody (soft high octave choir/glass halo)
        val haloNotes = listOf(
            MelodyNote(500, 1800, 659.25, 0.45, 0.065),   // E5
            MelodyNote(2400, 1800, 587.33, -0.45, 0.065), // D5
            MelodyNote(4400, 1900, 783.99, 0.40, 0.065),  // G5
            MelodyNote(6300, 1900, 587.33, -0.40, 0.060)  // D5
        )
        for (halo in haloNotes) {
            mixGlassHaloNote(left, right, halo.startMs, halo.durMs, halo.freqHz, halo.pan, halo.amp)
        }

        // 4. Lush circular stereo concert-hall reverb / diffuse multi-tap echo
        val outLeft = left.copyOf()
        val outRight = right.copyOf()
        val taps = listOf(
            Triple(290, 0.22, -1),
            Triple(470, 0.18, 1),
            Triple(730, 0.14, -1),
            Triple(1090, 0.10, 1)
        )
        for ((delayMs, gain, swap) in taps) {
            val delayFrames = (SAMPLE_RATE * delayMs) / 1000
            for (i in 0 until frames) {
                val src = (i - delayFrames + frames) % frames
                if (swap < 0) {
                    outLeft[i] += right[src] * gain
                    outRight[i] += left[src] * gain
                } else {
                    outLeft[i] += left[src] * gain
                    outRight[i] += right[src] * gain
                }
            }
        }

        // 5. Gentle analog-style soft limiter for warm, full, powerful, clip-free output
        val interleaved = ShortArray(frames * CHANNELS)
        for (i in 0 until frames) {
            val l = tanh(outLeft[i] * 1.25) * 0.90
            val r = tanh(outRight[i] * 1.25) * 0.90
            interleaved[i * 2] = (l.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()
            interleaved[i * 2 + 1] = (r.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()
        }
        return interleaved
    }

    /** Deep, velvety sustained cello/sub-bass drone with slow crossfaded edges (no thump or pulse). */
    private fun mixWarmSubDrone(
        left: DoubleArray,
        right: DoubleArray,
        startMs: Int,
        durationMs: Int,
        freqHz: Double,
        amp: Double
    ) {
        val frames = left.size
        val start = (SAMPLE_RATE * startMs) / 1000
        val count = (SAMPLE_RATE * durationMs) / 1000
        var phase = 0.0

        for (i in 0 until count) {
            val idx = (start + i) % frames
            val t = i.toDouble() / count
            phase += 2.0 * PI * freqHz / SAMPLE_RATE

            // Smooth raised-cosine envelope so overlapping chords glide like strings
            val env = sin(PI * t)
            val s = (sin(phase) + 0.30 * sin(phase * 2.0) + 0.10 * sin(phase * 3.0)) * env * amp
            left[idx] += s
            right[idx] += s
        }
    }

    /** Wide stereo celestial synth strings pad with gentle detune warmth. */
    private fun mixCelestialPadChord(
        left: DoubleArray,
        right: DoubleArray,
        startMs: Int,
        durationMs: Int,
        tonesHz: List<Double>,
        amp: Double
    ) {
        val frames = left.size
        val start = (SAMPLE_RATE * startMs) / 1000
        val count = (SAMPLE_RATE * durationMs) / 1000

        tonesHz.forEachIndexed { toneIndex, baseHz ->
            var phaseL = 0.0
            var phaseR = 0.0
            val detune = 0.0032 + (toneIndex * 0.0005)
            val panSpread = if (toneIndex % 2 == 0) 1.0 else -1.0

            for (i in 0 until count) {
                val idx = (start + i) % frames
                val t = i.toDouble() / count
                val env = sin(PI * t).let { it * it * 0.30 + it * 0.70 }

                phaseL += 2.0 * PI * (baseHz * (1.0 - detune * panSpread)) / SAMPLE_RATE
                phaseR += 2.0 * PI * (baseHz * (1.0 + detune * panSpread)) / SAMPLE_RATE

                // Warm rounded harmonic blend — silky and cinematic, never buzzy
                val waveL = sin(phaseL) + 0.28 * sin(phaseL * 2.0) + 0.08 * sin(phaseL * 3.0)
                val waveR = sin(phaseR) + 0.28 * sin(phaseR * 2.0) + 0.08 * sin(phaseR * 3.0)

                left[idx] += waveL * env * amp
                right[idx] += waveR * env * amp
            }
        }
    }

    /** Smooth singing sci-fi melody voice with gentle vibrato and silky legato swell. */
    private fun mixLegatoMelodyNote(
        left: DoubleArray,
        right: DoubleArray,
        startMs: Int,
        durationMs: Int,
        freqHz: Double,
        pan: Double,
        amp: Double
    ) {
        val frames = left.size
        val start = (SAMPLE_RATE * startMs) / 1000
        val count = (SAMPLE_RATE * durationMs) / 1000
        var phaseMain = 0.0
        var phaseDetune = 0.0

        val panAngle = (pan.coerceIn(-1.0, 1.0) + 1.0) * (PI / 4.0)
        val gainL = cos(panAngle)
        val gainR = sin(panAngle)

        for (i in 0 until count) {
            val idx = (start + i) % frames
            val t = i.toDouble() / count
            val timeSec = i.toDouble() / SAMPLE_RATE

            // Gentle delayed vibrato like a real cinematic solo instrument
            val vibDepth = ((t - 0.18) / 0.35).coerceIn(0.0, 1.0) * 0.0042
            val vibrato = 1.0 + vibDepth * sin(2.0 * PI * 5.2 * timeSec)

            phaseMain += 2.0 * PI * (freqHz * vibrato) / SAMPLE_RATE
            phaseDetune += 2.0 * PI * (freqHz * 1.0028 * vibrato) / SAMPLE_RATE

            // Silky legato attack (18%) and long graceful release (30%)
            val attack = sin((t / 0.22).coerceIn(0.0, 1.0) * (PI / 2.0))
            val release = cos(((t - 0.48) / 0.52).coerceIn(0.0, 1.0) * (PI / 2.0))
            val env = attack * release

            val voice = 0.62 * sin(phaseMain) +
                0.28 * sin(phaseDetune) +
                0.18 * sin(phaseMain * 2.0) +
                0.06 * sin(phaseMain * 3.0) +
                0.08 * sin(phaseMain * 0.5)

            val s = voice * env * amp
            left[idx] += s * gainL
            right[idx] += s * gainR
        }
    }

    /** Soft airy celestial bell/glass harmonic halo (no sharp attack). */
    private fun mixGlassHaloNote(
        left: DoubleArray,
        right: DoubleArray,
        startMs: Int,
        durationMs: Int,
        freqHz: Double,
        pan: Double,
        amp: Double
    ) {
        val frames = left.size
        val start = (SAMPLE_RATE * startMs) / 1000
        val count = (SAMPLE_RATE * durationMs) / 1000
        var phase = 0.0

        val panAngle = (pan.coerceIn(-1.0, 1.0) + 1.0) * (PI / 4.0)
        val gainL = cos(panAngle)
        val gainR = sin(panAngle)

        for (i in 0 until count) {
            val idx = (start + i) % frames
            val t = i.toDouble() / count
            phase += 2.0 * PI * freqHz / SAMPLE_RATE
            val env = sin(PI * t)
            val s = (sin(phase) + 0.14 * sin(phase * 2.0)) * env * amp
            left[idx] += s * gainL
            right[idx] += s * gainR
        }
    }
}
