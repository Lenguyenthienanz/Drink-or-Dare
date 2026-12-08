package com.thienanz.drinkordare.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

private const val TAG = "GameAudioManager"

private enum class SoundEffect {
    BUTTON_CLICK,
    CARD_SELECT,
    CARD_FLIP,
    WHEEL_TICK,
    WHEEL_SPIN_START,
    SUSPENSE_START,
    DRAMATIC_REVEAL,
    CELEBRATION_FANFARE,
    ACTION_DONE,
    ACTION_SKIP,
    COUNTDOWN_TICK,
    COUNTDOWN_URGENT,
    TIME_EXPIRED,
    ERROR_BUZZ
}

object GameAudioManager {

    private const val PREFS_NAME = "drink_or_dare_audio_prefs"
    private const val KEY_MUTED = "sound_muted"
    private const val KEY_VIBRATION_ENABLED = "vibration_enabled"

    var isMuted by mutableStateOf(false)
        private set

    var isVibrationEnabled by mutableStateOf(true)
        private set

    @Volatile
    private var mutedFlag: Boolean = false

    @Volatile
    private var vibrationFlag: Boolean = true

    private var appContext: Context? = null

    private val audioExecutor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "GameAudioThread").apply { isDaemon = true }
    }

    private val pcmCache = mutableMapOf<SoundEffect, ShortArray>()
    private val trackPools = mutableMapOf<SoundEffect, MutableList<AudioTrack>>()
    private val poolCursor = mutableMapOf<SoundEffect, Int>()

    fun init(context: Context) {
        val app = context.applicationContext
        appContext = app
        val prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedMuted = prefs.getBoolean(KEY_MUTED, false)
        val savedVibration = prefs.getBoolean(KEY_VIBRATION_ENABLED, true)
        isMuted = savedMuted
        mutedFlag = savedMuted
        isVibrationEnabled = savedVibration
        vibrationFlag = savedVibration

        audioExecutor.execute {
            try {
                preloadEffect(SoundEffect.BUTTON_CLICK, poolSize = 2)
                preloadEffect(SoundEffect.WHEEL_TICK, poolSize = 3)
                preloadEffect(SoundEffect.CARD_SELECT, poolSize = 1)
                preloadEffect(SoundEffect.CARD_FLIP, poolSize = 1)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to preload sound effects", e)
            }
        }
    }

    fun toggleMute() {
        val next = !isMuted
        isMuted = next
        mutedFlag = next
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(KEY_MUTED, next)
            ?.apply()
        if (!next) {
            playButtonClick()
        } else {
            stopActivePlayback()
        }
    }

    fun toggleVibration() {
        val next = !isVibrationEnabled
        isVibrationEnabled = next
        vibrationFlag = next
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(KEY_VIBRATION_ENABLED, next)
            ?.apply()
    }

    fun triggerHaptic(haptic: HapticFeedback, type: HapticFeedbackType = HapticFeedbackType.TextHandleMove) {
        if (!vibrationFlag) return
        try {
            haptic.performHapticFeedback(type)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to perform haptic feedback", e)
        }
    }

    fun playButtonClick() = play(SoundEffect.BUTTON_CLICK, poolSize = 2)
    fun playCardSelect() = play(SoundEffect.CARD_SELECT)
    fun playCardFlip() = play(SoundEffect.CARD_FLIP)
    
    private var lastTickTime = 0L

    fun playWheelTick() {
        val now = System.currentTimeMillis()
        if (now - lastTickTime > 40) { // Throttle tick sounds to at most 1 per 40ms
            lastTickTime = now
            play(SoundEffect.WHEEL_TICK, poolSize = 3)
        }
    }
    fun playWheelSpinStart() = play(SoundEffect.WHEEL_SPIN_START)
    fun playSuspenseStart() = play(SoundEffect.SUSPENSE_START)
    fun playDramaticReveal() = play(SoundEffect.DRAMATIC_REVEAL)
    fun playCelebrationFanfare() = play(SoundEffect.CELEBRATION_FANFARE)
    fun playActionDone() = play(SoundEffect.ACTION_DONE)
    fun playActionSkip() = play(SoundEffect.ACTION_SKIP)
    fun playCountdownTick(urgent: Boolean) {
        play(if (urgent) SoundEffect.COUNTDOWN_URGENT else SoundEffect.COUNTDOWN_TICK)
    }
    fun playTimeExpired() = play(SoundEffect.TIME_EXPIRED)
    fun playErrorBuzz() = play(SoundEffect.ERROR_BUZZ)

    fun stopActivePlayback() {
        try {
            audioExecutor.execute {
                trackPools.values.flatten().forEach { track ->
                    try {
                        if (track.state == AudioTrack.STATE_INITIALIZED &&
                            track.playState == AudioTrack.PLAYSTATE_PLAYING
                        ) {
                            track.pause()
                            track.setPlaybackHeadPosition(0)
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed stopping audio track", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping audio playback", e)
        }
    }

    private fun play(effect: SoundEffect, poolSize: Int = 1) {
        if (mutedFlag) return
        try {
            audioExecutor.execute {
                if (mutedFlag) return@execute
                playOnAudioThread(effect, poolSize)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to queue audio effect: $effect", e)
        }
    }

    private fun preloadEffect(effect: SoundEffect, poolSize: Int) {
        try {
            val pool = trackPools.getOrPut(effect) { mutableListOf() }
            val pcm = getOrBuildPcm(effect)
            while (pool.size < poolSize) {
                createStaticTrack(pcm)?.let { pool.add(it) } ?: break
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to preload effect: $effect", e)
        }
    }

    private fun playOnAudioThread(effect: SoundEffect, poolSize: Int) {
        try {
            val pool = trackPools.getOrPut(effect) { mutableListOf() }
            if (pool.size < poolSize) {
                val pcm = getOrBuildPcm(effect)
                while (pool.size < poolSize) {
                    createStaticTrack(pcm)?.let { pool.add(it) } ?: break
                }
            }
            if (pool.isEmpty()) return

            val idx = (poolCursor[effect] ?: 0) % pool.size
            poolCursor[effect] = idx + 1
            val track = pool[idx]

            if (track.state != AudioTrack.STATE_INITIALIZED) return
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.pause()
            }
            track.reloadStaticData()
            track.setPlaybackHeadPosition(0)
            track.play()
        } catch (e: Exception) {
            Log.e(TAG, "Error playing audio effect on thread: $effect", e)
        }
    }

    private fun getOrBuildPcm(effect: SoundEffect): ShortArray {
        return pcmCache.getOrPut(effect) {
            when (effect) {
                SoundEffect.BUTTON_CLICK -> SoundSynth.buttonClick()
                SoundEffect.CARD_SELECT -> SoundSynth.cardSelect()
                SoundEffect.CARD_FLIP -> SoundSynth.cardFlip()
                SoundEffect.WHEEL_TICK -> SoundSynth.wheelTick()
                SoundEffect.WHEEL_SPIN_START -> SoundSynth.wheelSpinStart()
                SoundEffect.SUSPENSE_START -> SoundSynth.suspenseStart()
                SoundEffect.DRAMATIC_REVEAL -> SoundSynth.dramaticReveal()
                SoundEffect.CELEBRATION_FANFARE -> SoundSynth.celebrationFanfare()
                SoundEffect.ACTION_DONE -> SoundSynth.actionDone()
                SoundEffect.ACTION_SKIP -> SoundSynth.actionSkip()
                SoundEffect.COUNTDOWN_TICK -> SoundSynth.countdownTick(urgent = false)
                SoundEffect.COUNTDOWN_URGENT -> SoundSynth.countdownTick(urgent = true)
                SoundEffect.TIME_EXPIRED -> SoundSynth.timeExpired()
                SoundEffect.ERROR_BUZZ -> SoundSynth.errorBuzz()
            }
        }
    }

    private fun createStaticTrack(pcm: ShortArray): AudioTrack? {
        val byteSize = pcm.size * 2
        if (byteSize <= 0) return null
        return try {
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
                        .setSampleRate(SoundSynth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            if (track.state != AudioTrack.STATE_INITIALIZED) {
                track.release()
                return null
            }
            track.write(pcm, 0, pcm.size)
            track.setVolume(1.0f)
            track
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create static AudioTrack", e)
            null
        }
    }

    fun release() {
        try {
            audioExecutor.execute {
                trackPools.values.flatten().forEach { track ->
                    try {
                        track.stop()
                        track.release()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error releasing audio track", e)
                    }
                }
                trackPools.clear()
                poolCursor.clear()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error shutting down audio pool", e)
        }
    }
}
