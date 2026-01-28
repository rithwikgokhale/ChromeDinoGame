package com.rithwik.dinorunner.domain.model

/**
 * User intents/actions that can be sent to the game.
 * These represent all possible inputs to the game state machine.
 */
sealed class GameIntent {
    /**
     * Start the game from ready/game-over state.
     */
    data object Start : GameIntent()

    /**
     * Player jump action.
     */
    data object Jump : GameIntent()

    /**
     * Pause the game.
     */
    data object Pause : GameIntent()

    /**
     * Resume from pause.
     */
    data object Resume : GameIntent()

    /**
     * Reset to initial state.
     */
    data object Reset : GameIntent()

    /**
     * Game tick with delta time.
     */
    data class Tick(val deltaMs: Long) : GameIntent()

    /**
     * Toggle sound setting.
     */
    data class ToggleSound(val enabled: Boolean) : GameIntent()

    /**
     * Toggle haptics setting.
     */
    data class ToggleHaptics(val enabled: Boolean) : GameIntent()
}
