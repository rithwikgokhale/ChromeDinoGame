package com.rithwik.dinorunner.domain.haptics

/**
 * Haptic feedback types available in the game.
 */
enum class HapticType {
    LIGHT, // Jump
    MEDIUM, // Score milestone
    HEAVY, // Game over
}

/**
 * Interface for managing haptic feedback.
 * Domain defines the contract; platform provides implementation.
 */
interface HapticsManager {
    /**
     * Trigger haptic feedback.
     * No-op if haptics are disabled.
     */
    fun vibrate(type: HapticType)

    /**
     * Enable or disable haptics.
     */
    fun setEnabled(enabled: Boolean)
}
