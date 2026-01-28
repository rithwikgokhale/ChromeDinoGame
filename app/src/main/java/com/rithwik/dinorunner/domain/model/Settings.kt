package com.rithwik.dinorunner.domain.model

/**
 * User settings for the game.
 */
data class Settings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val darkTheme: Boolean = false,
)
