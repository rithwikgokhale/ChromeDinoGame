package com.rithwik.dinorunner.core.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for Physics calculations.
 */
class PhysicsTest {

    @Test
    fun `player on ground with no velocity stays on ground`() {
        val player = PlayerState(
            y = GameConfig.GROUND_Y - GameConfig.PLAYER_HEIGHT,
            velocityY = 0f,
            isOnGround = true
        )

        val updated = Physics.updatePlayer(player, DELTA_SEC)

        assertTrue(updated.isOnGround)
        assertEquals(player.y, updated.y)
    }

    @Test
    fun `gravity accelerates falling player`() {
        val player = PlayerState(
            y = 100f,
            velocityY = 0f,
            isOnGround = false
        )

        val updated = Physics.updatePlayer(player, DELTA_SEC)

        assertTrue(updated.velocityY > 0) // Falling down (positive velocity)
        assertTrue(updated.y > player.y) // Moved down
    }

    @Test
    fun `player lands on ground after falling`() {
        // Player just above ground, falling
        val player = PlayerState(
            y = GameConfig.GROUND_Y - GameConfig.PLAYER_HEIGHT - 5f,
            velocityY = 500f, // Falling fast
            isOnGround = false
        )

        val updated = Physics.updatePlayer(player, DELTA_SEC)

        assertTrue(updated.isOnGround)
        assertEquals(GameConfig.GROUND_Y - GameConfig.PLAYER_HEIGHT, updated.y)
        assertEquals(0f, updated.velocityY)
    }

    @Test
    fun `jump applies upward velocity`() {
        val player = PlayerState(
            y = GameConfig.GROUND_Y - GameConfig.PLAYER_HEIGHT,
            velocityY = 0f,
            isOnGround = true
        )

        val jumped = Physics.jump(player)

        assertEquals(GameConfig.JUMP_VELOCITY, jumped.velocityY)
        assertFalse(jumped.isOnGround)
    }

    @Test
    fun `jump does nothing when in air`() {
        val player = PlayerState(
            y = 200f,
            velocityY = -100f,
            isOnGround = false
        )

        val jumped = Physics.jump(player)

        assertEquals(player.velocityY, jumped.velocityY)
        assertEquals(player, jumped)
    }

    @Test
    fun `obstacles move left at given speed`() {
        val obstacles = listOf(
            ObstacleState(
                x = 500f,
                y = 270f,
                width = 25f,
                height = 50f,
                type = ObstacleType.SMALL_CACTUS
            )
        )

        val updated = Physics.updateObstacles(obstacles, SPEED, DELTA_SEC)

        assertEquals(1, updated.size)
        assertTrue(updated[0].x < 500f)
        assertEquals(500f - SPEED * DELTA_SEC, updated[0].x, 0.01f)
    }

    @Test
    fun `obstacles off screen are removed`() {
        val obstacles = listOf(
            ObstacleState(
                x = -100f, // Already off screen
                y = 270f,
                width = 25f,
                height = 50f,
                type = ObstacleType.SMALL_CACTUS
            )
        )

        val updated = Physics.updateObstacles(obstacles, SPEED, DELTA_SEC)

        assertTrue(updated.isEmpty())
    }

    @Test
    fun `clouds move slower than obstacles`() {
        val clouds = listOf(CloudState(x = 500f, y = 100f))

        val updatedClouds = Physics.updateClouds(clouds, SPEED, DELTA_SEC)
        val expectedCloudMovement = SPEED * GameConfig.CLOUD_SPEED_FACTOR * DELTA_SEC

        assertEquals(1, updatedClouds.size)
        assertEquals(500f - expectedCloudMovement, updatedClouds[0].x, 0.01f)
    }

    @Test
    fun `collision detected when boxes overlap`() {
        val player = PlayerState(
            y = 270f,
            velocityY = 0f,
            isOnGround = true
        )
        val obstacle = ObstacleState(
            x = GameConfig.PLAYER_START_X, // Same x as player
            y = 270f,
            width = 25f,
            height = 50f,
            type = ObstacleType.SMALL_CACTUS
        )

        val collision = Physics.checkCollision(player, listOf(obstacle))

        assertTrue(collision)
    }

    @Test
    fun `no collision when boxes are apart`() {
        val player = PlayerState(
            y = 270f,
            velocityY = 0f,
            isOnGround = true
        )
        val obstacle = ObstacleState(
            x = 600f, // Far from player
            y = 270f,
            width = 25f,
            height = 50f,
            type = ObstacleType.SMALL_CACTUS
        )

        val collision = Physics.checkCollision(player, listOf(obstacle))

        assertFalse(collision)
    }

    @Test
    fun `no collision when player jumps over obstacle`() {
        val player = PlayerState(
            y = 150f, // High in air
            velocityY = -100f,
            isOnGround = false
        )
        val obstacle = ObstacleState(
            x = GameConfig.PLAYER_START_X,
            y = 270f, // Ground level
            width = 25f,
            height = 50f,
            type = ObstacleType.SMALL_CACTUS
        )

        val collision = Physics.checkCollision(player, listOf(obstacle))

        assertFalse(collision)
    }

    @Test
    fun `speed increases over time up to max`() {
        var speed = GameConfig.INITIAL_SPEED

        repeat(1000) {
            speed = Physics.calculateSpeed(speed, DELTA_SEC)
        }

        assertTrue(speed > GameConfig.INITIAL_SPEED)
        assertTrue(speed <= GameConfig.MAX_SPEED)
    }

    @Test
    fun `speed does not exceed max`() {
        val speed = Physics.calculateSpeed(GameConfig.MAX_SPEED, DELTA_SEC)

        assertEquals(GameConfig.MAX_SPEED, speed)
    }

    @Test
    fun `score increases with time`() {
        val score = Physics.calculateScore(0, 1f) // 1 second

        assertEquals(GameConfig.SCORE_PER_SECOND, score)
    }

    @Test
    fun `ground offset wraps around`() {
        val offset = Physics.updateGroundOffset(
            GameConfig.WORLD_WIDTH - 10f,
            100f,
            1f
        )

        assertTrue(offset < GameConfig.WORLD_WIDTH)
    }

    @Test
    fun `fall velocity is clamped to max`() {
        val player = PlayerState(
            y = 0f,
            velocityY = GameConfig.MAX_FALL_VELOCITY + 100f, // Above max
            isOnGround = false
        )

        val updated = Physics.updatePlayer(player, DELTA_SEC)

        assertTrue(updated.velocityY <= GameConfig.MAX_FALL_VELOCITY)
    }

    companion object {
        private const val DELTA_SEC = 0.016f // ~60 FPS
        private const val SPEED = 350f
    }
}
