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
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural Persian Audio Engine using AudioTrack PCM synthesis.
 * Generates warm Santoor/Setar-inspired Iranian melodies across 5 playlists,
 * crisp realistic card sound effects, tea-glass/fountain ambience, and optional
 * Persian TextToSpeech character voice lines — all controlled independently.
 */
class PersianAudioEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var settings = AudioSettings()
    private var musicJob: Job? = null
    private var ambienceJob: Job? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val sampleRate = 22050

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

    private fun startMusic() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            var step = 0
            while (isActive) {
                val vol = effectiveVolume(settings.musicVolume, settings.musicMuted)
                if (vol < 0.01f) {
                    delay(400)
                    continue
                }
                val playlist = settings.playlist
                val scale = scaleFor(playlist)
                val noteHz = scale[patternIndex(playlist, step) % scale.size]
                val tempoMs = when (playlist) {
                    MusicPlaylist.GATHERING -> 420L
                    MusicPlaylist.CLASSICAL -> 620L
                    MusicPlaylist.RELAXING -> 820L
                    MusicPlaylist.YALDA -> 740L
                    MusicPlaylist.GARDEN_AMBIENCE -> 1050L
                }
                val isTombakBeat = playlist == MusicPlaylist.GATHERING && step % 2 == 0
                val isRest = (playlist == MusicPlaylist.GARDEN_AMBIENCE && step % 3 == 1) ||
                    (playlist == MusicPlaylist.RELAXING && step % 5 == 4)

                if (!isRest) {
                    val pcm = synthesizeSantoorNote(
                        freq = noteHz,
                        durationSec = (tempoMs * 1.6f) / 1000f,
                        volume = vol * 0.24f,
                        includeTombak = isTombakBeat,
                        softTimbre = playlist == MusicPlaylist.RELAXING || playlist == MusicPlaylist.YALDA
                    )
                    playPcm(pcm)
                }
                step++
                delay(tempoMs)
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
                    MusicPlaylist.GARDEN_AMBIENCE -> synthesizeWaterChime(vol * 0.14f)
                    else -> synthesizeSoftTeaClink(vol * 0.08f)
                }
                playPcm(pcm)
                delay(Random.nextLong(5200L, 10500L))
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
                playPcm(synthesizeSantoorNote(freq, 0.45f, vol * 0.24f, includeTombak = false, softTimbre = false))
                delay(85)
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
            notes.forEachIndexed { idx, freq ->
                playPcm(
                    synthesizeSantoorNote(
                        freq = freq,
                        durationSec = 0.55f,
                        volume = vol * 0.30f,
                        includeTombak = idx == 0 || idx == notes.lastIndex,
                        softTimbre = false
                    )
                )
                delay(110)
            }
        }
    }

    fun playLoseCue() {
        val vol = effectiveVolume(settings.uiVolume, settings.uiMuted)
        if (vol < 0.01f) return
        scope.launch {
            listOf(329.63, 293.66, 246.94).forEach { freq ->
                playPcm(synthesizeSantoorNote(freq, 0.45f, vol * 0.22f, includeTombak = false, softTimbre = true))
                delay(180)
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

    // --- Synthesis Helpers ---

    private fun scaleFor(playlist: MusicPlaylist): List<Double> = when (playlist) {
        // Dastgah-e Shur inspired (D, Eb, F, G, A, Bb, C, D)
        MusicPlaylist.CLASSICAL -> listOf(293.66, 311.13, 349.23, 392.00, 440.00, 466.16, 523.25, 587.33)
        // Soft Mahour / serene Iranian tones
        MusicPlaylist.RELAXING -> listOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25)
        // Lively Bayat-e Esfahan / Chahargah gathering feel
        MusicPlaylist.GATHERING -> listOf(293.66, 329.63, 349.23, 415.30, 440.00, 523.25, 587.33)
        // Poetic Yalda nocturne
        MusicPlaylist.YALDA -> listOf(220.00, 246.94, 261.63, 329.63, 349.23, 415.30, 440.00)
        // Persian garden open harmonics
        MusicPlaylist.GARDEN_AMBIENCE -> listOf(329.63, 392.00, 440.00, 493.88, 587.33, 659.25)
    }

    private fun patternIndex(playlist: MusicPlaylist, step: Int): Int {
        val pattern = when (playlist) {
            MusicPlaylist.CLASSICAL -> intArrayOf(0, 2, 3, 4, 3, 2, 1, 0, 4, 5, 4, 3, 2, 3, 0, 7)
            MusicPlaylist.GATHERING -> intArrayOf(0, 2, 4, 3, 4, 6, 4, 2, 3, 5, 4, 2, 1, 0)
            MusicPlaylist.YALDA -> intArrayOf(0, 3, 4, 5, 4, 3, 2, 1, 0, 2, 3, 6)
            else -> intArrayOf(0, 1, 2, 4, 2, 3, 1, 0)
        }
        return pattern[step % pattern.size]
    }

    private fun synthesizeSantoorNote(
        freq: Double,
        durationSec: Float,
        volume: Float,
        includeTombak: Boolean,
        softTimbre: Boolean
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * (if (softTimbre) 3.4 else 5.2))
            val attack = (t / 0.008).coerceAtMost(1.0)
            var sample = sin(2.0 * PI * freq * t) * 0.65
            sample += sin(2.0 * PI * (freq * 2.0) * t) * (if (softTimbre) 0.14 else 0.28)
            sample += sin(2.0 * PI * (freq * 3.0) * t) * (if (softTimbre) 0.05 else 0.12)
            // Subtle santoor chorus double-string shimmer
            sample += sin(2.0 * PI * (freq * 1.004) * t) * 0.20
            if (includeTombak && t < 0.11) {
                val tombakEnv = exp(-t * 28.0)
                sample += sin(2.0 * PI * 98.0 * t) * tombakEnv * 0.70
            }
            val value = (sample * env * attack * volume * Short.MAX_VALUE).toInt()
            buffer[i] = value.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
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
            // Light high-pass noise for paper flick + wooden table thump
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
            // Bandpass-ish smoothing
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
            // Silently ignore on headless environments without audio device
        }
    }
}
