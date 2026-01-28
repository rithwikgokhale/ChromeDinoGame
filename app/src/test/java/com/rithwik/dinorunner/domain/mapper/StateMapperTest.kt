package com.rithwik.dinorunner.domain.mapper

import com.rithwik.dinorunner.core.engine.CloudState
import com.rithwik.dinorunner.core.engine.EngineState
import com.rithwik.dinorunner.core.engine.GameConfig
import com.rithwik.dinorunner.core.engine.GamePhase
import com.rithwik.dinorunner.core.engine.ObstacleState
import com.rithwik.dinorunner.core.engine.ObstacleType
import com.rithwik.dinorunner.core.engine.PlayerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for StateMapper.
 */
class StateMapperTest {

    @Test
    fun `maps phase correctly`() {
        val engineState = createEngineState(phase = GamePhase.RUNNING)
        val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)

        assertEquals(GamePhase.RUNNING, renderState.phase)
    }

    @Test
    fun `maps score and high score`() {
        val engineState = createEngineState(score = 500)
        val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)

        assertEquals(500, renderState.score)
        assertEquals(HIGH_SCORE, renderState.highScore)
    }

    @Test
    fun `maps player rect`() {
        val engineState = createEngineState()
        val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)

        assertEquals(GameConfig.PLAYER_START_X, renderState.playerRect.x)
        assertEquals(GameConfig.PLAYER_WIDTH, renderState.playerRect.width)
        assertEquals(GameConfig.PLAYER_HEIGHT, renderState.playerRect.height)
    }

    @Test
    fun `maps player ground state`() {
        val inAir = createEngineState(
            player = PlayerState(y = 100f, velocityY = -100f, isOnGround = false)
        )
        val onGround = createEngineState(
            player = PlayerState(
                y = GameConfig.GROUND_Y - GameConfig.PLAYER_HEIGHT,
                velocityY = 0f,
                isOnGround = true
            )
        )

        val renderInAir = StateMapper.toRenderState(inAir, HIGH_SCORE)
        val renderOnGround = StateMapper.toRenderState(onGround, HIGH_SCORE)

        assertEquals(false, renderInAir.playerIsOnGround)
        assertEquals(true, renderOnGround.playerIsOnGround)
    }

    @Test
    fun `maps obstacles with types`() {
        val obstacles = listOf(
            ObstacleState(
                x = 500f,
                y = 270f,
                width = 25f,
                height = 50f,
                type = ObstacleType.SMALL_CACTUS
            ),
            ObstacleState(
                x = 700f,
                y = 220f,
                width = 46f,
                height = 40f,
                type = ObstacleType.BIRD_HIGH
            )
        )
        val engineState = createEngineState(obstacles = obstacles)
        val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)

        assertEquals(2, renderState.obstacles.size)
        assertEquals(ObstacleType.SMALL_CACTUS, renderState.obstacles[0].type)
        assertEquals(ObstacleType.BIRD_HIGH, renderState.obstacles[1].type)
        assertEquals(500f, renderState.obstacles[0].rect.x)
        assertEquals(700f, renderState.obstacles[1].rect.x)
    }

    @Test
    fun `maps clouds`() {
        val clouds = listOf(
            CloudState(x = 300f, y = 100f),
            CloudState(x = 600f, y = 120f)
        )
        val engineState = createEngineState(clouds = clouds)
        val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)

        assertEquals(2, renderState.clouds.size)
        assertEquals(300f, renderState.clouds[0].x)
        assertEquals(100f, renderState.clouds[0].y)
    }

    @Test
    fun `maps ground offset`() {
        val engineState = createEngineState(groundOffset = 123.5f)
        val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)

        assertEquals(123.5f, renderState.groundOffset)
    }

    @Test
    fun `calculates speed factor at initial speed`() {
        val engineState = createEngineState(speed = GameConfig.INITIAL_SPEED)
        val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)

        assertEquals(0f, renderState.speedFactor, 0.01f)
    }

    @Test
    fun `calculates speed factor at max speed`() {
        val engineState = createEngineState(speed = GameConfig.MAX_SPEED)
        val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)

        assertEquals(1f, renderState.speedFactor, 0.01f)
    }

    @Test
    fun `calculates speed factor at mid speed`() {
        val midSpeed = (GameConfig.INITIAL_SPEED + GameConfig.MAX_SPEED) / 2f
        val engineState = createEngineState(speed = midSpeed)
        val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)

        assertEquals(0.5f, renderState.speedFactor, 0.01f)
    }

    @Test
    fun `empty obstacles list maps to empty`() {
        val engineState = createEngineState(obstacles = emptyList())
        val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)

        assertTrue(renderState.obstacles.isEmpty())
    }

    @Test
    fun `all phases map correctly`() {
        GamePhase.entries.forEach { phase ->
            val engineState = createEngineState(phase = phase)
            val renderState = StateMapper.toRenderState(engineState, HIGH_SCORE)
            assertEquals(phase, renderState.phase)
        }
    }

    private fun createEngineState(
        phase: GamePhase = GamePhase.RUNNING,
        score: Int = 0,
        speed: Float = GameConfig.INITIAL_SPEED,
        player: PlayerState = PlayerState(
            y = GameConfig.GROUND_Y - GameConfig.PLAYER_HEIGHT,
            velocityY = 0f,
            isOnGround = true
        ),
        obstacles: List<ObstacleState> = emptyList(),
        clouds: List<CloudState> = emptyList(),
        groundOffset: Float = 0f,
    ): EngineState = EngineState(
        phase = phase,
        worldTimeMs = 0L,
        speedPxPerSec = speed,
        player = player,
        obstacles = obstacles,
        clouds = clouds,
        score = score,
        nextObstacleSpawnX = 800f,
        groundOffset = groundOffset
    )

    companion object {
        private const val HIGH_SCORE = 1000
    }
}
