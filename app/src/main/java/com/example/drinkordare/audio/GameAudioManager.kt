package com.example.drinkordare.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    var isMuted by mutableStateOf(false)
        private set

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
        isMuted = prefs.getBoolean(KEY_MUTED, false)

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
        isMuted = !isMuted
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(KEY_MUTED, isMuted)
            ?.apply()
        if (!isMuted) {
            playButtonClick()
        }
    }

    fun playButtonClick() = play(SoundEffect.BUTTON_CLICK, poolSize = 2)
    fun playCardSelect() = play(SoundEffect.CARD_SELECT)
    fun playCardFlip() = play(SoundEffect.CARD_FLIP)
    fun playWheelTick() = play(SoundEffect.WHEEL_TICK, poolSize = 3)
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

    private fun play(effect: SoundEffect, poolSize: Int = 1) {
        if (isMuted) return
        try {
            audioExecutor.execute {
                if (isMuted) return@execute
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
