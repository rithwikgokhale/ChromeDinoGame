package com.rithwik.dinorunner.data.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import com.rithwik.dinorunner.domain.audio.GameSound
import com.rithwik.dinorunner.domain.audio.SoundManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Android implementation of SoundManager using ToneGenerator.
 * Uses simple tones to avoid requiring audio assets.
 */
@Singleton
class AndroidSoundManager @Inject constructor(
    @ApplicationContext private val context: Context,
) : SoundManager {

    private var enabled = true
    private var toneGenerator: ToneGenerator? = null

    init {
        initToneGenerator()
    }

    private fun initToneGenerator() {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, TONE_VOLUME)
        } catch (e: RuntimeException) {
            // ToneGenerator may fail on some devices
            toneGenerator = null
        }
    }

    override fun play(sound: GameSound) {
        if (!enabled) return

        val toneType = when (sound) {
            GameSound.JUMP -> ToneGenerator.TONE_PROP_BEEP
            GameSound.SCORE_MILESTONE -> ToneGenerator.TONE_PROP_ACK
            GameSound.GAME_OVER -> ToneGenerator.TONE_PROP_NACK
            GameSound.BUTTON_CLICK -> ToneGenerator.TONE_PROP_BEEP2
        }

        val duration = when (sound) {
            GameSound.JUMP -> JUMP_DURATION_MS
            GameSound.SCORE_MILESTONE -> MILESTONE_DURATION_MS
            GameSound.GAME_OVER -> GAME_OVER_DURATION_MS
            GameSound.BUTTON_CLICK -> CLICK_DURATION_MS
        }

        try {
            toneGenerator?.startTone(toneType, duration)
        } catch (e: RuntimeException) {
            // Ignore tone generation failures
        }
    }

    override fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    override fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }

    companion object {
        private const val TONE_VOLUME = 50 // 0-100
        private const val JUMP_DURATION_MS = 50
        private const val MILESTONE_DURATION_MS = 100
        private const val GAME_OVER_DURATION_MS = 200
        private const val CLICK_DURATION_MS = 30
    }
}
