package com.rithwik.dinorunner.domain.mapper

import com.rithwik.dinorunner.core.engine.EngineState
import com.rithwik.dinorunner.core.engine.GameConfig
import com.rithwik.dinorunner.domain.model.RenderCloud
import com.rithwik.dinorunner.domain.model.RenderObstacle
import com.rithwik.dinorunner.domain.model.RenderRect
import com.rithwik.dinorunner.domain.model.RenderState

/**
 * Maps engine state to UI render state.
 * Keeps UI layer decoupled from engine internals.
 */
object StateMapper {

    /**
     * Convert EngineState to RenderState.
     * Optimized to minimize allocations where practical.
     */
    fun toRenderState(
        engineState: EngineState,
        highScore: Int,
    ): RenderState {
        return RenderState(
            phase = engineState.phase,
            score = engineState.score,
            highScore = highScore,
            playerRect = mapPlayerRect(engineState),
            playerIsOnGround = engineState.player.isOnGround,
            obstacles = mapObstacles(engineState),
            clouds = mapClouds(engineState),
            groundOffset = engineState.groundOffset,
            speedFactor = calculateSpeedFactor(engineState.speedPxPerSec)
        )
    }

    private fun mapPlayerRect(state: EngineState): RenderRect {
        return RenderRect(
            x = state.player.x,
            y = state.player.y,
            width = GameConfig.PLAYER_WIDTH,
            height = GameConfig.PLAYER_HEIGHT
        )
    }

    private fun mapObstacles(state: EngineState): List<RenderObstacle> {
        return state.obstacles.map { obstacle ->
            RenderObstacle(
                rect = RenderRect(
                    x = obstacle.x,
                    y = obstacle.y,
                    width = obstacle.width,
                    height = obstacle.height
                ),
                type = obstacle.type
            )
        }
    }

    private fun mapClouds(state: EngineState): List<RenderCloud> {
        return state.clouds.map { cloud ->
            RenderCloud(x = cloud.x, y = cloud.y)
        }
    }

    private fun calculateSpeedFactor(speed: Float): Float {
        val range = GameConfig.MAX_SPEED - GameConfig.INITIAL_SPEED
        val current = speed - GameConfig.INITIAL_SPEED
        return (current / range).coerceIn(0f, 1f)
    }
}
