package com.rithwik.dinorunner.domain.model

import com.rithwik.dinorunner.core.engine.GamePhase
import com.rithwik.dinorunner.core.engine.ObstacleType

/**
 * Rectangle for rendering - minimal data needed by UI.
 */
data class RenderRect(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
)

/**
 * Renderable obstacle with type information.
 */
data class RenderObstacle(
    val rect: RenderRect,
    val type: ObstacleType,
)

/**
 * Cloud for background rendering.
 */
data class RenderCloud(
    val x: Float,
    val y: Float,
)

/**
 * UI-facing render state - only what the UI needs to draw.
 * This is mapped from EngineState to avoid exposing internal details.
 */
data class RenderState(
    val phase: GamePhase,
    val score: Int,
    val highScore: Int,
    val playerRect: RenderRect,
    val playerIsOnGround: Boolean,
    val obstacles: List<RenderObstacle>,
    val clouds: List<RenderCloud>,
    val groundOffset: Float,
    val speedFactor: Float, // 0..1 normalized speed for visual effects
) {
    companion object {
        fun initial(): RenderState = RenderState(
            phase = GamePhase.READY,
            score = 0,
            highScore = 0,
            playerRect = RenderRect(0f, 0f, 0f, 0f),
            playerIsOnGround = true,
            obstacles = emptyList(),
            clouds = emptyList(),
            groundOffset = 0f,
            speedFactor = 0f
        )
    }
}
