package com.rithwik.dinorunner.core.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for GameEngine.
 * Tests are deterministic using seeded random sources.
 */
class GameEngineTest {

    private lateinit var engine: GameEngine
    private lateinit var randomSource: SeededRandomSource

    @Before
    fun setUp() {
        randomSource = SeededRandomSource(SEED)
        engine = GameEngine(randomSource)
    }

    @Test
    fun `initial state has Ready phase`() {
        val state = EngineState.initial()
        assertEquals(GamePhase.READY, state.phase)
    }

    @Test
    fun `start transitions from Ready to Running`() {
        val initial = EngineState.initial()
        val started = engine.start(initial)

        assertEquals(GamePhase.RUNNING, started.phase)
    }

    @Test
    fun `start from GameOver creates new Running state`() {
        val gameOver = EngineState.initial().copy(
            phase = GamePhase.GAME_OVER,
            score = 500
        )
        val restarted = engine.start(gameOver)

        assertEquals(GamePhase.RUNNING, restarted.phase)
        assertEquals(0, restarted.score) // Score reset
    }

    @Test
    fun `jump sets upward velocity when on ground`() {
        val running = EngineState.initial().copy(phase = GamePhase.RUNNING)
        assertTrue(running.player.isOnGround)

        val jumped = engine.jump(running)

        assertEquals(GameConfig.JUMP_VELOCITY, jumped.player.velocityY)
        assertFalse(jumped.player.isOnGround)
    }

    @Test
    fun `jump does nothing when already in air`() {
        val inAir = EngineState.initial().copy(
            phase = GamePhase.RUNNING,
            player = PlayerState(
                y = 200f,
                velocityY = -100f,
                isOnGround = false
            )
        )

        val afterJump = engine.jump(inAir)

        assertEquals(inAir.player.velocityY, afterJump.player.velocityY)
    }

    @Test
    fun `jump does nothing when not Running`() {
        val paused = EngineState.initial().copy(phase = GamePhase.PAUSED)
        val jumped = engine.jump(paused)

        assertTrue(jumped.player.isOnGround)
        assertEquals(0f, jumped.player.velocityY)
    }

    @Test
    fun `pause transitions Running to Paused`() {
        val running = EngineState.initial().copy(phase = GamePhase.RUNNING)
        val paused = engine.pause(running)

        assertEquals(GamePhase.PAUSED, paused.phase)
    }

    @Test
    fun `pause does nothing when not Running`() {
        val ready = EngineState.initial()
        val afterPause = engine.pause(ready)

        assertEquals(GamePhase.READY, afterPause.phase)
    }

    @Test
    fun `resume transitions Paused to Running`() {
        val paused = EngineState.initial().copy(phase = GamePhase.PAUSED)
        val resumed = engine.resume(paused)

        assertEquals(GamePhase.RUNNING, resumed.phase)
    }

    @Test
    fun `resume does nothing when not Paused`() {
        val running = EngineState.initial().copy(phase = GamePhase.RUNNING)
        val afterResume = engine.resume(running)

        assertEquals(GamePhase.RUNNING, afterResume.phase)
    }

    @Test
    fun `reset returns initial state`() {
        val reset = engine.reset()

        assertEquals(GamePhase.READY, reset.phase)
        assertEquals(0, reset.score)
        assertEquals(GameConfig.INITIAL_SPEED, reset.speedPxPerSec)
    }

    @Test
    fun `tick does not modify state when not Running`() {
        val ready = EngineState.initial()
        val afterTick = engine.tick(ready, FRAME_TIME_MS)

        assertEquals(ready, afterTick)
    }

    @Test
    fun `tick increases world time`() {
        val running = EngineState.initial().copy(phase = GamePhase.RUNNING)
        val afterTick = engine.tick(running, FRAME_TIME_MS)

        assertEquals(FRAME_TIME_MS, afterTick.worldTimeMs)
    }

    @Test
    fun `tick increases score over time`() {
        val running = EngineState.initial().copy(phase = GamePhase.RUNNING)
        val afterTick = engine.tick(running, LONG_FRAME_MS)

        assertTrue(afterTick.score > 0)
    }

    @Test
    fun `tick increases speed over time up to max`() {
        var state = EngineState.initial().copy(phase = GamePhase.RUNNING)

        // Simulate many frames
        repeat(SIMULATION_FRAMES) {
            state = engine.tick(state, FRAME_TIME_MS)
        }

        assertTrue(state.speedPxPerSec > GameConfig.INITIAL_SPEED)
        assertTrue(state.speedPxPerSec <= GameConfig.MAX_SPEED)
    }

    @Test
    fun `obstacles move left with speed`() {
        val obstacle = ObstacleState(
            x = 500f,
            y = 270f,
            width = 25f,
            height = 50f,
            type = ObstacleType.SMALL_CACTUS
        )
        val state = EngineState.initial().copy(
            phase = GamePhase.RUNNING,
            obstacles = listOf(obstacle)
        )

        val afterTick = engine.tick(state, FRAME_TIME_MS)

        assertTrue(afterTick.obstacles.isNotEmpty())
        assertTrue(afterTick.obstacles.first().x < obstacle.x)
    }

    @Test
    fun `obstacles are removed when off screen`() {
        val obstacle = ObstacleState(
            x = -50f, // Already past left edge
            y = 270f,
            width = 25f,
            height = 50f,
            type = ObstacleType.SMALL_CACTUS
        )
        val state = EngineState.initial().copy(
            phase = GamePhase.RUNNING,
            obstacles = listOf(obstacle)
        )

        val afterTick = engine.tick(state, FRAME_TIME_MS)

        assertTrue(afterTick.obstacles.isEmpty())
    }

    @Test
    fun `collision triggers GameOver`() {
        // Create obstacle at player position for collision
        val playerY = GameConfig.GROUND_Y - GameConfig.PLAYER_HEIGHT
        val obstacle = ObstacleState(
            x = GameConfig.PLAYER_START_X, // Same x as player
            y = playerY,
            width = 25f,
            height = 50f,
            type = ObstacleType.SMALL_CACTUS
        )
        val state = EngineState.initial().copy(
            phase = GamePhase.RUNNING,
            obstacles = listOf(obstacle)
        )

        val afterTick = engine.tick(state, FRAME_TIME_MS)

        assertEquals(GamePhase.GAME_OVER, afterTick.phase)
    }

    @Test
    fun `no collision keeps Running phase`() {
        // Create obstacle far from player
        val obstacle = ObstacleState(
            x = 600f, // Far from player
            y = 270f,
            width = 25f,
            height = 50f,
            type = ObstacleType.SMALL_CACTUS
        )
        val state = EngineState.initial().copy(
            phase = GamePhase.RUNNING,
            obstacles = listOf(obstacle)
        )

        val afterTick = engine.tick(state, FRAME_TIME_MS)

        assertEquals(GamePhase.RUNNING, afterTick.phase)
    }

    @Test
    fun `delta time is clamped to prevent physics explosion`() {
        val running = EngineState.initial().copy(phase = GamePhase.RUNNING)
        val hugeDelta = 10_000L // 10 seconds - way too long

        val afterTick = engine.tick(running, hugeDelta)

        // World time should be clamped
        assertEquals(GameConfig.MAX_DELTA_MS, afterTick.worldTimeMs)
    }

    @Test
    fun `deterministic with same seed produces same results`() {
        val engine1 = GameEngine(SeededRandomSource(SEED))
        val engine2 = GameEngine(SeededRandomSource(SEED))

        var state1 = engine1.start(EngineState.initial())
        var state2 = engine2.start(EngineState.initial())

        repeat(DETERMINISM_FRAMES) {
            state1 = engine1.tick(state1, FRAME_TIME_MS)
            state2 = engine2.tick(state2, FRAME_TIME_MS)
        }

        assertEquals(state1.score, state2.score)
        assertEquals(state1.obstacles.size, state2.obstacles.size)
        assertEquals(state1.speedPxPerSec, state2.speedPxPerSec)
    }

    @Test
    fun `different seeds produce different obstacle patterns`() {
        val engine1 = GameEngine(SeededRandomSource(SEED))
        val engine2 = GameEngine(SeededRandomSource(SEED + 1))

        var state1 = engine1.start(EngineState.initial())
        var state2 = engine2.start(EngineState.initial())

        repeat(DETERMINISM_FRAMES) {
            state1 = engine1.tick(state1, FRAME_TIME_MS)
            state2 = engine2.tick(state2, FRAME_TIME_MS)
        }

        // With different seeds, obstacle spawn distances/types should differ
        // This may occasionally pass by chance, but statistically should differ
        val obs1Xs = state1.obstacles.map { it.x }
        val obs2Xs = state2.obstacles.map { it.x }

        // At least one difference expected
        assertTrue(obs1Xs != obs2Xs || state1.obstacles.map { it.type } != state2.obstacles.map { it.type })
    }

    companion object {
        private const val SEED = 12345L
        private const val FRAME_TIME_MS = 16L
        private const val LONG_FRAME_MS = 100L
        private const val SIMULATION_FRAMES = 1000
        private const val DETERMINISM_FRAMES = 100
    }
}
