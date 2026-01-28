package com.rithwik.dinorunner.domain.audio

/**
 * Sound effects available in the game.
 */
enum class GameSound {
    JUMP,
    SCORE_MILESTONE,
    GAME_OVER,
    BUTTON_CLICK,
}

/**
 * Interface for managing game sounds.
 * Domain defines the contract; platform provides implementation.
 */
interface SoundManager {
    /**
     * Play a sound effect.
     * No-op if sound is disabled.
     */
    fun play(sound: GameSound)

    /**
     * Enable or disable sound.
     */
    fun setEnabled(enabled: Boolean)

    /**
     * Release resources.
     */
    fun release()
}
