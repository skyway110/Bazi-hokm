package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import com.example.model.AudioSettings
import com.example.model.MusicPlaylist
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Polyphonic streaming Persian Audio Engine using AudioTrack MODE_STREAM.
 * Synthesizes warm, layered, acoustic-feeling Iranian compositions with:
 * - Multi-voice overlapping Santoor / Tar plucked strings (double-course chorus)
 * - Soft breathy Ney / Kamancheh expressive melody line with gentle vibrato
 * - Continuous warm Tanbur / drone fifth pad for harmonic depth
 * - Authentic Tombak percussion (Tom bass + Bak rim) in Persian meters (6/8, 4/4, 3/4)
 * - Lush multi-tap courtyard/hall delay reverb tail
 * - 5 genuinely distinct multi-section (A / B / C) playlists with subtle phrasing variation
 * Plus crisp card sound effects, tea-glass/fountain ambience, and optional Persian TTS.
 */
class PersianAudioEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var settings = AudioSettings()
    private var musicJob: Job? = null
    private var ambienceJob: Job? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val sampleRate = 22050

    // --- Real-time polyphonic voice models ---
    private enum class VoiceType { SANTOOR, TAR, NEY, TOMBAK_TOM, TOMBAK_BAK, CHIME }

    private class Voice(
        val type: VoiceType,
        val freq: Double,
        val durationSamples: Int,
        val gain: Float,
        val panBias: Float = 0f // subtle harmonic brightness variation
    ) {
        var age = 0
        var phase = 0.0
        var phase2 = 0.0
        var lastNoise = 0.0
        var noiseLp = 0.0
        val vibPhaseOffset = Random.nextDouble(0.0, PI * 2.0)

        fun isFinished(): Boolean = age >= durationSamples

        fun nextSample(sr: Int): Float {
            if (age >= durationSamples) return 0f
            val t = age.toDouble() / sr
            val dt = 1.0 / sr
            age++

            return when (type) {
                VoiceType.SANTOOR -> {
                    val attack = (t / 0.0045).coerceAtMost(1.0)
                    val env = attack * exp(-t * 2.75)
                    phase += 2.0 * PI * freq * dt
                    // Classic Santoor double-string shimmering chorus
                    phase2 += 2.0 * PI * (freq * 1.0032) * dt
                    val brightDecay = exp(-t * 5.2)
                    var s = sin(phase) * 0.50 + sin(phase2) * 0.30
                    s += sin(phase * 2.0) * 0.24 * (0.35 + 0.65 * brightDecay)
                    s += sin(phase * 3.0) * 0.12 * brightDecay
                    s += sin(phase * 4.0) * 0.04 * exp(-t * 9.0)
                    // Soft felt/wood hammer transient
                    if (t < 0.012) {
                        val n = Random.nextDouble(-1.0, 1.0)
                        s += n * 0.18 * exp(-t * 280.0)
                    }
                    (s * env * gain).toFloat()
                }

                VoiceType.TAR -> {
                    val attack = (t / 0.0035).coerceAtMost(1.0)
                    val env = attack * exp(-t * 2.05)
                    // Tiny expressive pitch bend on pluck (mezrab feel)
                    val bend = 1.0 + 0.006 * exp(-t * 22.0)
                    val vib = 1.0 + if (t > 0.18) 0.0035 * sin(2.0 * PI * 4.8 * t + vibPhaseOffset) else 0.0
                    phase += 2.0 * PI * freq * bend * vib * dt
                    val brightDecay = exp(-t * 4.1)
                    var s = sin(phase) * 0.56
                    s += sin(phase * 2.0) * 0.32 * (0.25 + 0.75 * brightDecay)
                    s += sin(phase * 3.0) * 0.16 * brightDecay
                    s += sin(phase * 4.0) * 0.08 * exp(-t * 7.5)
                    if (t < 0.014) {
                        val n = Random.nextDouble(-1.0, 1.0)
                        noiseLp = noiseLp * 0.4 + n * 0.6
                        s += noiseLp * 0.26 * exp(-t * 210.0)
                    }
                    (s * env * gain).toFloat()
                }

                VoiceType.NEY -> {
                    val norm = t / (durationSamples.toDouble() / sr)
                    val attack = (t / 0.16).coerceAtMost(1.0)
                    val release = ((1.0 - norm) / 0.22).coerceIn(0.0, 1.0)
                    val env = attack * release
                    val vib = 1.0 + 0.0065 * sin(2.0 * PI * 5.1 * t + vibPhaseOffset) * (t / 0.25).coerceAtMost(1.0)
                    phase += 2.0 * PI * freq * vib * dt
                    val n = Random.nextDouble(-1.0, 1.0)
                    noiseLp = noiseLp * 0.86 + n * 0.14
                    val breath = (n - noiseLp * 0.45) * 0.065 * env
                    var s = sin(phase) * 0.68 + sin(phase * 2.0) * 0.18 + sin(phase * 3.0) * 0.05
                    s += breath
                    (s * env * gain).toFloat()
                }

                VoiceType.TOMBAK_TOM -> {
                    val pitchEnv = 1.0 + 0.65 * exp(-t * 32.0)
                    phase += 2.0 * PI * freq * pitchEnv * dt
                    val env = (t / 0.003).coerceAtMost(1.0) * exp(-t * 11.5)
                    val body = sin(phase) * 0.85 + sin(phase * 1.58) * 0.18 * exp(-t * 26.0)
                    (body * env * gain).toFloat()
                }

                VoiceType.TOMBAK_BAK -> {
                    val n = Random.nextDouble(-1.0, 1.0)
                    val hp = n - lastNoise * 0.55
                    lastNoise = n
                    phase += 2.0 * PI * (freq * (1.0 + 0.12 * exp(-t * 60.0))) * dt
                    val env = exp(-t * 42.0)
                    val body = sin(phase) * 0.48 + hp * 0.45
                    (body * env * gain).toFloat()
                }

                VoiceType.CHIME -> {
                    val env = (t / 0.004).coerceAtMost(1.0) * exp(-t * 1.6)
                    phase += 2.0 * PI * freq * dt
                    phase2 += 2.0 * PI * (freq * 2.756) * dt
                    val s = sin(phase) * 0.65 + sin(phase2) * 0.22 * exp(-t * 3.5)
                    (s * env * gain).toFloat()
                }
            }
        }
    }

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.forLanguageTag("fa-IR"))
                    ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                    tts?.setSpeechRate(0.95f)
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
        }
    }

    fun updateSettings(newSettings: AudioSettings) {
        val playlistChanged = settings.playlist != newSettings.playlist
        val musicShouldPlay = !newSettings.masterMuted && !newSettings.musicMuted &&
            newSettings.masterVolume > 0.01f && newSettings.musicVolume > 0.01f
        val ambienceShouldPlay = !newSettings.masterMuted && !newSettings.ambienceMuted &&
            newSettings.masterVolume > 0.01f && newSettings.ambienceVolume > 0.01f
        settings = newSettings

        if (playlistChanged && musicShouldPlay) {
            restartMusic()
        } else if (musicShouldPlay && musicJob?.isActive != true) {
            startMusic()
        } else if (!musicShouldPlay) {
            stopMusic()
        }

        if (ambienceShouldPlay && ambienceJob?.isActive != true) {
            startAmbience()
        } else if (!ambienceShouldPlay) {
            stopAmbience()
        }
    }

    fun startIfEnabled() {
        updateSettings(settings)
    }

    fun pauseLoops() {
        stopMusic()
        stopAmbience()
    }

    fun release() {
        pauseLoops()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        }
    }

    private fun effectiveVolume(channelVolume: Float, channelMuted: Boolean): Float {
        if (settings.masterMuted || channelMuted) return 0f
        return (settings.masterVolume * channelVolume).coerceIn(0f, 1f)
    }

    private fun restartMusic() {
        stopMusic()
        startMusic()
    }

    // --- Musical Composition Definitions ---

    private data class StepEvent(
        val melodyIdx: Int = -1,      // -1 = rest, >=0 index into scale
        val octaveShift: Int = 0,     // -1, 0, +1
        val voiceType: VoiceType = VoiceType.SANTOOR,
        val durBeats: Float = 1.6f,
        val velocity: Float = 0.85f,
        val harmonyIdx: Int = -1,     // optional second chordal/counter note
        val graceIdx: Int = -1,       // optional quick Persian ornament
        val neyIdx: Int = -1,         // optional Ney sustaining note
        val tombak: Int = 0           // 0 = none, 1 = TOM, 2 = BAK, 3 = soft tap
    )

    private data class PlaylistScore(
        val scaleHz: List<Double>,
        val droneRootHz: Double,
        val beatDurationSec: Double,
        val droneLevel: Float,
        val reverbMix: Float,
        val sections: List<List<StepEvent>>
    )

    private fun buildScore(playlist: MusicPlaylist): PlaylistScore {
        return when (playlist) {
            // Dastgah-e Shur in D (D, Eb-, F, G, A, Bb, C, D) — rich noble Iranian classical
            MusicPlaylist.CLASSICAL -> {
                val s = listOf(293.66, 319.50, 349.23, 392.00, 440.00, 466.16, 523.25, 587.33, 639.00, 698.46)
                val secA = listOf(
                    StepEvent(0, voiceType = VoiceType.TAR, durBeats = 2.6f, harmonyIdx = 4, tombak = 1, velocity = 0.82f),
                    StepEvent(2, voiceType = VoiceType.SANTOOR, durBeats = 1.5f, velocity = 0.65f),
                    StepEvent(3, voiceType = VoiceType.SANTOOR, durBeats = 1.8f, graceIdx = 2, tombak = 2, velocity = 0.78f),
                    StepEvent(4, voiceType = VoiceType.TAR, durBeats = 2.8f, neyIdx = 4, tombak = 1, velocity = 0.88f),
                    StepEvent(3, voiceType = VoiceType.SANTOOR, durBeats = 1.4f, velocity = 0.62f),
                    StepEvent(2, voiceType = VoiceType.SANTOOR, durBeats = 1.6f, tombak = 3, velocity = 0.70f),
                    StepEvent(1, voiceType = VoiceType.TAR, durBeats = 2.0f, graceIdx = 2, velocity = 0.74f),
                    StepEvent(0, voiceType = VoiceType.SANTOOR, durBeats = 3.2f, harmonyIdx = 4, tombak = 1, velocity = 0.80f),
                    StepEvent(-1, tombak = 3),
                    StepEvent(3, voiceType = VoiceType.SANTOOR, durBeats = 1.8f, velocity = 0.72f),
                    StepEvent(4, voiceType = VoiceType.SANTOOR, durBeats = 1.8f, graceIdx = 5, tombak = 2, velocity = 0.80f),
                    StepEvent(5, voiceType = VoiceType.TAR, durBeats = 2.5f, harmonyIdx = 2, tombak = 1, velocity = 0.85f),
                    StepEvent(4, voiceType = VoiceType.SANTOOR, durBeats = 1.5f, velocity = 0.68f),
                    StepEvent(3, voiceType = VoiceType.SANTOOR, durBeats = 1.8f, tombak = 2, velocity = 0.74f),
                    StepEvent(2, voiceType = VoiceType.TAR, durBeats = 2.2f, graceIdx = 1, velocity = 0.76f),
                    StepEvent(0, voiceType = VoiceType.SANTOOR, durBeats = 3.8f, harmonyIdx = 4, neyIdx = 0, tombak = 1, velocity = 0.86f)
                )
                val secB = listOf(
                    StepEvent(4, voiceType = VoiceType.TAR, durBeats = 2.4f, neyIdx = 7, tombak = 1, velocity = 0.88f),
                    StepEvent(6, voiceType = VoiceType.SANTOOR, durBeats = 1.6f, velocity = 0.74f),
                    StepEvent(7, voiceType = VoiceType.SANTOOR, durBeats = 2.4f, graceIdx = 6, tombak = 2, velocity = 0.90f),
                    StepEvent(6, voiceType = VoiceType.TAR, durBeats = 1.6f, velocity = 0.70f),
                    StepEvent(5, voiceType = VoiceType.SANTOOR, durBeats = 2.0f, harmonyIdx = 2, tombak = 1, velocity = 0.78f),
                    StepEvent(4, voiceType = VoiceType.SANTOOR, durBeats = 1.8f, graceIdx = 5, tombak = 3, velocity = 0.76f),
                    StepEvent(3, voiceType = VoiceType.TAR, durBeats = 2.0f, velocity = 0.72f),
                    StepEvent(4, voiceType = VoiceType.SANTOOR, durBeats = 2.8f, harmonyIdx = 0, tombak = 1, velocity = 0.84f),
                    StepEvent(7, voiceType = VoiceType.SANTOOR, durBeats = 1.6f, graceIdx = 8, velocity = 0.80f),
                    StepEvent(6, voiceType = VoiceType.SANTOOR, durBeats = 1.6f, tombak = 2, velocity = 0.72f),
                    StepEvent(4, voiceType = VoiceType.TAR, durBeats = 2.2f, neyIdx = 4, tombak = 1, velocity = 0.82f),
                    StepEvent(3, voiceType = VoiceType.SANTOOR, durBeats = 1.6f, velocity = 0.66f),
                    StepEvent(2, voiceType = VoiceType.SANTOOR, durBeats = 1.8f, graceIdx = 3, tombak = 2, velocity = 0.72f),
                    StepEvent(1, voiceType = VoiceType.TAR, durBeats = 2.0f, velocity = 0.68f),
                    StepEvent(0, voiceType = VoiceType.SANTOOR, durBeats = 3.5f, harmonyIdx = 4, tombak = 1, velocity = 0.84f),
                    StepEvent(-1)
                )
                PlaylistScore(s, 146.83, 0.43, 0.14f, 0.34f, listOf(secA, secB, secA))
            }

            // Joyful Iranian 6/8 Reng / Gathering (Bayat-e Esfahan in G minor/major color)
            MusicPlaylist.GATHERING -> {
                val s = listOf(293.66, 329.63, 349.23, 392.00, 440.00, 466.16, 554.37, 587.33, 659.25)
                val secA = listOf(
                    StepEvent(3, durBeats = 1.5f, harmonyIdx = 0, tombak = 1, velocity = 0.90f),
                    StepEvent(4, durBeats = 1.0f, velocity = 0.68f),
                    StepEvent(5, durBeats = 1.5f, tombak = 2, velocity = 0.84f),
                    StepEvent(7, durBeats = 1.6f, harmonyIdx = 3, tombak = 1, velocity = 0.92f),
                    StepEvent(5, durBeats = 1.0f, velocity = 0.70f),
                    StepEvent(4, durBeats = 1.4f, tombak = 2, velocity = 0.78f),
                    StepEvent(3, durBeats = 1.5f, graceIdx = 4, tombak = 1, velocity = 0.86f),
                    StepEvent(2, durBeats = 1.0f, velocity = 0.68f),
                    StepEvent(1, durBeats = 1.4f, tombak = 2, velocity = 0.76f),
                    StepEvent(0, durBeats = 2.2f, harmonyIdx = 3, tombak = 1, velocity = 0.88f),
                    StepEvent(-1, tombak = 3),
                    StepEvent(2, durBeats = 1.2f, tombak = 2, velocity = 0.76f),
                    StepEvent(3, durBeats = 1.5f, tombak = 1, velocity = 0.84f),
                    StepEvent(5, durBeats = 1.0f, velocity = 0.72f),
                    StepEvent(6, durBeats = 1.5f, graceIdx = 5, tombak = 2, velocity = 0.88f),
                    StepEvent(7, durBeats = 2.2f, harmonyIdx = 3, tombak = 1, velocity = 0.94f),
                    StepEvent(-1, tombak = 3),
                    StepEvent(4, durBeats = 1.2f, tombak = 2, velocity = 0.74f)
                )
                val secB = listOf(
                    StepEvent(7, voiceType = VoiceType.TAR, durBeats = 1.5f, harmonyIdx = 4, tombak = 1, velocity = 0.90f),
                    StepEvent(8, durBeats = 1.0f, velocity = 0.78f),
                    StepEvent(7, durBeats = 1.4f, tombak = 2, velocity = 0.82f),
                    StepEvent(6, durBeats = 1.5f, tombak = 1, velocity = 0.86f),
                    StepEvent(5, durBeats = 1.0f, velocity = 0.70f),
                    StepEvent(4, durBeats = 1.4f, tombak = 2, velocity = 0.78f),
                    StepEvent(5, durBeats = 1.5f, graceIdx = 6, tombak = 1, velocity = 0.84f),
                    StepEvent(4, durBeats = 1.0f, velocity = 0.68f),
                    StepEvent(3, durBeats = 1.6f, harmonyIdx = 0, tombak = 2, velocity = 0.86f),
                    StepEvent(4, durBeats = 1.5f, tombak = 1, velocity = 0.82f),
                    StepEvent(2, durBeats = 1.0f, velocity = 0.68f),
                    StepEvent(1, durBeats = 1.4f, tombak = 2, velocity = 0.76f),
                    StepEvent(0, durBeats = 2.5f, harmonyIdx = 3, tombak = 1, velocity = 0.92f),
                    StepEvent(-1, tombak = 3),
                    StepEvent(3, durBeats = 1.3f, tombak = 2, velocity = 0.78f),
                    StepEvent(4, durBeats = 1.5f, tombak = 1, velocity = 0.82f),
                    StepEvent(3, durBeats = 1.0f, velocity = 0.66f),
                    StepEvent(3, durBeats = 2.4f, harmonyIdx = 0, tombak = 1, velocity = 0.88f)
                )
                PlaylistScore(s, 196.00, 0.275, 0.10f, 0.28f, listOf(secA, secB, secA))
            }

            // Relaxing Dastgah-e Mahour (warm major-sweetness, Ney + gentle Setar arpeggio)
            MusicPlaylist.RELAXING -> {
                val s = listOf(261.63, 293.66, 329.63, 349.23, 392.00, 440.00, 493.88, 523.25, 587.33)
                val secA = listOf(
                    StepEvent(0, durBeats = 3.2f, harmonyIdx = 4, neyIdx = 2, velocity = 0.62f),
                    StepEvent(2, durBeats = 2.4f, velocity = 0.50f),
                    StepEvent(4, durBeats = 3.0f, harmonyIdx = 7, velocity = 0.60f),
                    StepEvent(5, durBeats = 2.6f, neyIdx = 4, velocity = 0.54f),
                    StepEvent(4, durBeats = 2.2f, velocity = 0.48f),
                    StepEvent(2, durBeats = 2.8f, harmonyIdx = 0, velocity = 0.56f),
                    StepEvent(1, durBeats = 2.4f, neyIdx = 1, velocity = 0.50f),
                    StepEvent(0, durBeats = 4.0f, harmonyIdx = 4, velocity = 0.62f),
                    StepEvent(-1),
                    StepEvent(4, durBeats = 2.8f, harmonyIdx = 2, neyIdx = 7, velocity = 0.60f),
                    StepEvent(5, durBeats = 2.2f, velocity = 0.50f),
                    StepEvent(7, durBeats = 3.2f, harmonyIdx = 4, velocity = 0.64f),
                    StepEvent(8, durBeats = 2.6f, neyIdx = 5, velocity = 0.56f),
                    StepEvent(7, durBeats = 2.4f, velocity = 0.48f),
                    StepEvent(4, durBeats = 2.8f, harmonyIdx = 2, velocity = 0.54f),
                    StepEvent(2, durBeats = 4.2f, harmonyIdx = 0, neyIdx = 0, velocity = 0.58f)
                )
                val secB = listOf(
                    StepEvent(5, durBeats = 3.0f, harmonyIdx = 0, neyIdx = 5, velocity = 0.58f),
                    StepEvent(4, durBeats = 2.2f, velocity = 0.48f),
                    StepEvent(3, durBeats = 2.6f, harmonyIdx = 7, velocity = 0.54f),
                    StepEvent(2, durBeats = 3.2f, neyIdx = 4, velocity = 0.58f),
                    StepEvent(1, durBeats = 2.4f, harmonyIdx = 4, velocity = 0.48f),
                    StepEvent(2, durBeats = 2.6f, velocity = 0.50f),
                    StepEvent(4, durBeats = 3.0f, harmonyIdx = 7, neyIdx = 2, velocity = 0.56f),
                    StepEvent(0, durBeats = 4.2f, harmonyIdx = 4, velocity = 0.60f)
                )
                PlaylistScore(s, 130.81, 0.54, 0.16f, 0.42f, listOf(secA, secB))
            }

            // Poetic Yalda Night Nocturne (Homayoun-inspired deeply nostalgic melody)
            MusicPlaylist.YALDA -> {
                val s = listOf(220.00, 238.00, 277.18, 293.66, 329.63, 349.23, 415.30, 440.00, 493.88, 523.25)
                val secA = listOf(
                    StepEvent(0, voiceType = VoiceType.TAR, durBeats = 3.5f, harmonyIdx = 4, neyIdx = 4, velocity = 0.78f),
                    StepEvent(2, durBeats = 2.2f, velocity = 0.60f),
                    StepEvent(3, voiceType = VoiceType.TAR, durBeats = 2.6f, graceIdx = 4, tombak = 3, velocity = 0.74f),
                    StepEvent(4, durBeats = 3.6f, harmonyIdx = 7, neyIdx = 7, velocity = 0.80f),
                    StepEvent(5, durBeats = 2.2f, velocity = 0.62f),
                    StepEvent(4, voiceType = VoiceType.TAR, durBeats = 2.6f, graceIdx = 3, velocity = 0.72f),
                    StepEvent(3, durBeats = 2.4f, harmonyIdx = 0, tombak = 3, velocity = 0.68f),
                    StepEvent(2, durBeats = 3.2f, neyIdx = 2, velocity = 0.70f),
                    StepEvent(1, voiceType = VoiceType.TAR, durBeats = 2.4f, velocity = 0.64f),
                    StepEvent(0, durBeats = 4.2f, harmonyIdx = 4, neyIdx = 0, tombak = 1, velocity = 0.76f),
                    StepEvent(-1),
                    StepEvent(4, durBeats = 2.4f, graceIdx = 5, velocity = 0.68f),
                    StepEvent(6, voiceType = VoiceType.TAR, durBeats = 2.8f, harmonyIdx = 3, neyIdx = 7, velocity = 0.78f),
                    StepEvent(7, durBeats = 3.5f, harmonyIdx = 4, velocity = 0.82f),
                    StepEvent(5, durBeats = 2.2f, velocity = 0.62f),
                    StepEvent(4, durBeats = 4.0f, harmonyIdx = 0, tombak = 1, velocity = 0.74f)
                )
                PlaylistScore(s, 110.00, 0.49, 0.17f, 0.44f, listOf(secA))
            }

            // Persian Garden Dawn (airy Dashti, wind chimes & soft flowing phrases)
            MusicPlaylist.GARDEN_AMBIENCE -> {
                val s = listOf(329.63, 369.99, 392.00, 440.00, 493.88, 523.25, 587.33, 659.25)
                val secA = listOf(
                    StepEvent(0, voiceType = VoiceType.CHIME, durBeats = 4.0f, neyIdx = 2, velocity = 0.55f),
                    StepEvent(-1),
                    StepEvent(2, durBeats = 3.2f, harmonyIdx = 4, velocity = 0.48f),
                    StepEvent(3, voiceType = VoiceType.CHIME, durBeats = 3.8f, neyIdx = 4, velocity = 0.52f),
                    StepEvent(-1),
                    StepEvent(4, durBeats = 3.0f, velocity = 0.46f),
                    StepEvent(6, voiceType = VoiceType.CHIME, durBeats = 4.2f, harmonyIdx = 2, neyIdx = 6, velocity = 0.56f),
                    StepEvent(-1),
                    StepEvent(4, durBeats = 3.0f, velocity = 0.44f),
                    StepEvent(2, voiceType = VoiceType.CHIME, durBeats = 3.6f, harmonyIdx = 0, neyIdx = 0, velocity = 0.50f),
                    StepEvent(1, durBeats = 2.8f, velocity = 0.40f),
                    StepEvent(0, voiceType = VoiceType.CHIME, durBeats = 4.5f, harmonyIdx = 4, velocity = 0.54f)
                )
                PlaylistScore(s, 164.81, 0.58, 0.13f, 0.46f, listOf(secA))
            }
        }
    }

    private fun startMusic() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleRate / 2)
            val chunkSize = 1024
            val pcmOut = ShortArray(chunkSize)

            // Multi-tap hall reverb circular buffer (~0.45s tail)
            val delayLen = (sampleRate * 0.45).toInt()
            val delayBuf = FloatArray(delayLen)
            var delayIdx = 0
            val tap1 = (sampleRate * 0.115).toInt()
            val tap2 = (sampleRate * 0.235).toInt()
            val tap3 = (sampleRate * 0.370).toInt()

            val voices = mutableListOf<Voice>()
            var activePlaylist = settings.playlist
            var score = buildScore(activePlaylist)
            var sectionIdx = 0
            var stepIdx = 0
            var repeatCycle = 0
            var samplesUntilNextBeat = 0L
            var dronePhase1 = 0.0
            var dronePhase2 = 0.0
            var droneLfoPhase = 0.0
            var smoothVol = 0f

            val track = try {
                AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                return@launch
            }

            try {
                track.play()
                while (isActive) {
                    val targetVol = effectiveVolume(settings.musicVolume, settings.musicMuted)
                    if (targetVol < 0.005f && smoothVol < 0.005f) {
                        delay(150)
                        continue
                    }

                    // Hot-swap playlist seamlessly if changed
                    if (settings.playlist != activePlaylist) {
                        activePlaylist = settings.playlist
                        score = buildScore(activePlaylist)
                        sectionIdx = 0
                        stepIdx = 0
                        repeatCycle = 0
                        samplesUntilNextBeat = 0L
                    }

                    for (i in 0 until chunkSize) {
                        // Smooth gain ramp (zero pops/clicks)
                        smoothVol += (targetVol - smoothVol) * 0.0012f

                        // Trigger next musical event
                        if (samplesUntilNextBeat <= 0L) {
                            val sec = score.sections[sectionIdx % score.sections.size]
                            val ev = sec[stepIdx % sec.size]
                            val beatSamples = (score.beatDurationSec * sampleRate).toInt()
                            val octaveMul = 2.0.pow(ev.octaveShift.toDouble())
                            // Gentle sparkling octave uplift on alternate repeats for rich Santoor variety
                            val repeatOct = if (repeatCycle % 2 == 1 && ev.voiceType == VoiceType.SANTOOR && stepIdx % 4 == 0 && ev.melodyIdx <= 4) 2.0 else 1.0
                            val humanVel = (0.90f + Random.nextFloat() * 0.18f) * ev.velocity

                            if (ev.melodyIdx in score.scaleHz.indices && voices.size < 18) {
                                val f = score.scaleHz[ev.melodyIdx] * octaveMul * repeatOct
                                voices.add(
                                    Voice(
                                        type = ev.voiceType,
                                        freq = f,
                                        durationSamples = (ev.durBeats * beatSamples).toInt().coerceAtLeast(1800),
                                        gain = 0.24f * humanVel
                                    )
                                )
                            }
                            // Subtle Persian ornament/grace note
                            if (ev.graceIdx in score.scaleHz.indices && Random.nextFloat() < 0.72f && voices.size < 18) {
                                voices.add(
                                    Voice(
                                        type = VoiceType.SANTOOR,
                                        freq = score.scaleHz[ev.graceIdx],
                                        durationSamples = (0.35 * sampleRate).toInt(),
                                        gain = 0.09f * humanVel
                                    )
                                )
                            }
                            // Harmonic fifth / chordal accompaniment
                            if (ev.harmonyIdx in score.scaleHz.indices && voices.size < 18) {
                                voices.add(
                                    Voice(
                                        type = VoiceType.SANTOOR,
                                        freq = score.scaleHz[ev.harmonyIdx] * 0.5,
                                        durationSamples = (ev.durBeats * 1.3f * beatSamples).toInt().coerceAtLeast(2400),
                                        gain = 0.11f * humanVel
                                    )
                                )
                            }
                            // Expressive breathy Ney counter-melody
                            if (ev.neyIdx in score.scaleHz.indices && voices.size < 18) {
                                voices.add(
                                    Voice(
                                        type = VoiceType.NEY,
                                        freq = score.scaleHz[ev.neyIdx],
                                        durationSamples = (ev.durBeats * 1.9f * beatSamples).toInt().coerceAtLeast(sampleRate),
                                        gain = 0.13f * humanVel
                                    )
                                )
                            }
                            // Authentic Tombak percussion
                            when (ev.tombak) {
                                1 -> voices.add(Voice(VoiceType.TOMBAK_TOM, 96.0, (0.28 * sampleRate).toInt(), 0.20f))
                                2 -> voices.add(Voice(VoiceType.TOMBAK_BAK, 285.0, (0.14 * sampleRate).toInt(), 0.14f))
                                3 -> voices.add(Voice(VoiceType.TOMBAK_BAK, 240.0, (0.11 * sampleRate).toInt(), 0.07f))
                            }

                            samplesUntilNextBeat = beatSamples.toLong()
                            stepIdx++
                            if (stepIdx >= sec.size) {
                                stepIdx = 0
                                sectionIdx++
                                if (sectionIdx >= score.sections.size) {
                                    sectionIdx = 0
                                    repeatCycle++
                                }
                            }
                        }
                        samplesUntilNextBeat--

                        // Warm breathing Tanbur drone (tonic + fifth)
                        droneLfoPhase += 2.0 * PI * 0.14 / sampleRate
                        val droneBreath = 0.72 + 0.28 * sin(droneLfoPhase)
                        dronePhase1 += 2.0 * PI * score.droneRootHz / sampleRate
                        dronePhase2 += 2.0 * PI * (score.droneRootHz * 1.498) / sampleRate // just-like fifth
                        val drone = ((sin(dronePhase1) * 0.58 + sin(dronePhase1 * 2.0) * 0.12 + sin(dronePhase2) * 0.34) *
                            droneBreath * score.droneLevel).toFloat()

                        // Mix active polyphonic voices
                        var dry = drone
                        var vIdx = voices.size - 1
                        while (vIdx >= 0) {
                            val v = voices[vIdx]
                            dry += v.nextSample(sampleRate)
                            if (v.isFinished()) {
                                voices.removeAt(vIdx)
                            }
                            vIdx--
                        }

                        // Multi-tap courtyard hall delay reverb
                        val r1 = delayBuf[(delayIdx + delayLen - tap1) % delayLen]
                        val r2 = delayBuf[(delayIdx + delayLen - tap2) % delayLen]
                        val r3 = delayBuf[(delayIdx + delayLen - tap3) % delayLen]
                        val wet = (r1 * 0.50f + r2 * 0.32f + r3 * 0.18f)
                        delayBuf[delayIdx] = dry + wet * 0.38f
                        delayIdx = (delayIdx + 1) % delayLen

                        // Warm soft-clipping limiter (analog tape warmth, zero digital harshness)
                        val mixed = tanh((dry + wet * score.reverbMix).toDouble() * 1.15).toFloat() * smoothVol * 0.76f
                        pcmOut[i] = (mixed * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    track.write(pcmOut, 0, chunkSize)
                }
            } catch (_: Throwable) {
                // Gracefully ignore in environments without audio output
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun startAmbience() {
        if (ambienceJob?.isActive == true) return
        ambienceJob = scope.launch {
            while (isActive) {
                val vol = effectiveVolume(settings.ambienceVolume, settings.ambienceMuted)
                if (vol < 0.01f) {
                    delay(600)
                    continue
                }
                val pcm = when (settings.playlist) {
                    MusicPlaylist.GARDEN_AMBIENCE -> synthesizeWaterChime(vol * 0.16f)
                    else -> synthesizeSoftTeaClink(vol * 0.09f)
                }
                playPcm(pcm)
                delay(Random.nextLong(6500L, 12500L))
            }
        }
    }

    private fun stopAmbience() {
        ambienceJob?.cancel()
        ambienceJob = null
    }

    // --- Sound Effects ---

    fun playUiClick() {
        val vol = effectiveVolume(settings.uiVolume, settings.uiMuted)
        if (vol < 0.01f) return
        scope.launch {
            val pcm = synthesizeTone(580.0, 0.045f, vol * 0.20f, decay = 38.0)
            playPcm(pcm)
        }
    }

    fun playCardSelect() {
        val vol = effectiveVolume(settings.cardSfxVolume, settings.cardSfxMuted)
        if (vol < 0.01f) return
        scope.launch {
            playPcm(synthesizeCardSnap(vol * 0.30f, pitch = 1.25f, durationSec = 0.055f))
        }
    }

    fun playCardPlace() {
        val vol = effectiveVolume(settings.cardSfxVolume, settings.cardSfxMuted)
        if (vol < 0.01f) return
        scope.launch {
            playPcm(synthesizeCardSnap(vol * 0.50f, pitch = 0.9f, durationSec = 0.095f))
        }
    }

    fun playCardDeal() {
        val vol = effectiveVolume(settings.cardSfxVolume, settings.cardSfxMuted)
        if (vol < 0.01f) return
        scope.launch {
            playPcm(synthesizeCardSwoosh(vol * 0.34f, durationSec = 0.08f))
        }
    }

    fun playCardShuffle() {
        val vol = effectiveVolume(settings.cardSfxVolume, settings.cardSfxMuted)
        if (vol < 0.01f) return
        scope.launch {
            repeat(5) {
                playPcm(synthesizeCardSwoosh(vol * 0.28f, durationSec = 0.05f))
                delay(48)
            }
        }
    }

    fun playTrickCollect() {
        val vol = effectiveVolume(settings.cardSfxVolume, settings.cardSfxMuted)
        if (vol < 0.01f) return
        scope.launch {
            playPcm(synthesizeCardSwoosh(vol * 0.42f, durationSec = 0.18f))
        }
    }

    fun playTrumpDeclared() {
        val vol = effectiveVolume(settings.uiVolume, settings.uiMuted)
        if (vol < 0.01f) return
        scope.launch {
            val chord = listOf(293.66, 369.99, 440.0, 587.33)
            chord.forEach { freq ->
                playPcm(synthesizeQuickSantoor(freq, 0.55f, vol * 0.24f))
                delay(75)
            }
        }
    }

    fun playWinFanfare(isKot: Boolean = false) {
        val vol = effectiveVolume(settings.uiVolume, settings.uiMuted)
        if (vol < 0.01f) return
        scope.launch {
            val notes = if (isKot) {
                listOf(293.66, 369.99, 440.0, 587.33, 739.99)
            } else {
                listOf(329.63, 392.0, 493.88, 659.25)
            }
            notes.forEach { freq ->
                playPcm(synthesizeQuickSantoor(freq, 0.60f, vol * 0.28f))
                delay(105)
            }
        }
    }

    fun playLoseCue() {
        val vol = effectiveVolume(settings.uiVolume, settings.uiMuted)
        if (vol < 0.01f) return
        scope.launch {
            listOf(329.63, 293.66, 246.94).forEach { freq ->
                playPcm(synthesizeQuickSantoor(freq, 0.50f, vol * 0.20f))
                delay(175)
            }
        }
    }

    fun playIllegalBuzz() {
        val vol = effectiveVolume(settings.uiVolume, settings.uiMuted)
        if (vol < 0.01f) return
        scope.launch {
            playPcm(synthesizeTone(170.0, 0.14f, vol * 0.26f, decay = 18.0))
        }
    }

    fun playTeaSipCue() {
        val vol = effectiveVolume(settings.ambienceVolume, settings.ambienceMuted)
        if (vol < 0.01f) return
        scope.launch {
            playPcm(synthesizeSoftTeaClink(vol * 0.22f))
        }
    }

    fun speakPersian(line: String) {
        val vol = effectiveVolume(settings.voiceVolume, settings.voiceMuted)
        if (vol < 0.01f || !ttsReady) return
        try {
            val params = android.os.Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, vol)
            }
            tts?.speak(line, TextToSpeech.QUEUE_FLUSH, params, "hokm_${System.currentTimeMillis()}")
        } catch (_: Throwable) {
        }
    }

    private fun synthesizeQuickSantoor(freq: Double, durationSec: Float, volume: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = (t / 0.006).coerceAtMost(1.0) * exp(-t * 3.8)
            var s = sin(2.0 * PI * freq * t) * 0.58 +
                sin(2.0 * PI * (freq * 1.003) * t) * 0.24 +
                sin(2.0 * PI * (freq * 2.0) * t) * 0.20 * exp(-t * 5.0)
            val v = (s * env * volume * Short.MAX_VALUE).toInt()
            buffer[i] = v.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeCardSnap(volume: Float, pitch: Float, durationSec: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val buffer = ShortArray(count)
        var prevNoise = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val white = Random.nextDouble(-1.0, 1.0)
            val crisp = white - prevNoise * 0.65
            prevNoise = white
            val noiseEnv = exp(-t * 48.0 * pitch)
            val thumpEnv = exp(-t * 36.0)
            val thump = sin(2.0 * PI * (145.0 * pitch) * t) * thumpEnv * 0.55
            val v = ((crisp * noiseEnv * 0.65 + thump) * volume * Short.MAX_VALUE).toInt()
            buffer[i] = v.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeCardSwoosh(volume: Float, durationSec: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val buffer = ShortArray(count)
        var last = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val env = sin(PI * progress)
            val white = Random.nextDouble(-1.0, 1.0)
            val filtered = last * 0.55 + white * 0.45
            last = filtered
            val v = (filtered * env * volume * Short.MAX_VALUE).toInt()
            buffer[i] = v.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeTone(freq: Double, durationSec: Float, volume: Float, decay: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * decay)
            val v = (sin(2.0 * PI * freq * t) * env * volume * Short.MAX_VALUE).toInt()
            buffer[i] = v.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeSoftTeaClink(volume: Float): ShortArray {
        val count = (sampleRate * 0.22).toInt()
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 19.0)
            val s = sin(2.0 * PI * 2450.0 * t) * 0.6 + sin(2.0 * PI * 3680.0 * t) * 0.3
            val v = (s * env * volume * Short.MAX_VALUE).toInt()
            buffer[i] = v.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeWaterChime(volume: Float): ShortArray {
        val count = (sampleRate * 0.65).toInt()
        val buffer = ShortArray(count)
        var last = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = sin(PI * (i.toDouble() / count))
            val white = Random.nextDouble(-1.0, 1.0)
            last = last * 0.85 + white * 0.15
            val drop = if (t > 0.15 && t < 0.32) {
                sin(2.0 * PI * (880.0 + (t - 0.15) * 1400.0) * t) * exp(-(t - 0.15) * 28.0) * 0.4
            } else 0.0
            val v = ((last * 0.45 + drop) * env * volume * Short.MAX_VALUE).toInt()
            buffer[i] = v.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        try {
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val ms = ((samples.size.toFloat() / sampleRate) * 1000f).toLong() + 80L
            scope.launch {
                delay(ms)
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
            }
        } catch (_: Throwable) {
        }
    }
}
