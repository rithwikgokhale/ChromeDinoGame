package com.rithwik.dinorunner.core.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for AABB collision detection.
 */
class AABBTest {

    @Test
    fun `AABB properties are calculated correctly`() {
        val box = AABB(x = 10f, y = 20f, width = 30f, height = 40f)

        assertEquals(10f, box.left)
        assertEquals(40f, box.right)
        assertEquals(20f, box.top)
        assertEquals(60f, box.bottom)
    }

    @Test
    fun `overlapping boxes intersect`() {
        val box1 = AABB(x = 0f, y = 0f, width = 50f, height = 50f)
        val box2 = AABB(x = 25f, y = 25f, width = 50f, height = 50f)

        assertTrue(box1.intersects(box2))
        assertTrue(box2.intersects(box1))
    }

    @Test
    fun `non-overlapping boxes do not intersect`() {
        val box1 = AABB(x = 0f, y = 0f, width = 50f, height = 50f)
        val box2 = AABB(x = 100f, y = 100f, width = 50f, height = 50f)

        assertFalse(box1.intersects(box2))
        assertFalse(box2.intersects(box1))
    }

    @Test
    fun `touching edges do not intersect`() {
        val box1 = AABB(x = 0f, y = 0f, width = 50f, height = 50f)
        val box2 = AABB(x = 50f, y = 0f, width = 50f, height = 50f)

        assertFalse(box1.intersects(box2))
    }

    @Test
    fun `one pixel overlap intersects`() {
        val box1 = AABB(x = 0f, y = 0f, width = 50f, height = 50f)
        val box2 = AABB(x = 49f, y = 49f, width = 50f, height = 50f)

        assertTrue(box1.intersects(box2))
    }

    @Test
    fun `vertically separated boxes do not intersect`() {
        val box1 = AABB(x = 0f, y = 0f, width = 50f, height = 50f)
        val box2 = AABB(x = 0f, y = 100f, width = 50f, height = 50f)

        assertFalse(box1.intersects(box2))
    }

    @Test
    fun `shrink reduces box size centered`() {
        val box = AABB(x = 0f, y = 0f, width = 100f, height = 100f)
        val shrunk = box.shrink(0.8f)

        assertEquals(10f, shrunk.x) // (100 * 0.2) / 2 = 10
        assertEquals(10f, shrunk.y)
        assertEquals(80f, shrunk.width)
        assertEquals(80f, shrunk.height)
    }

    @Test
    fun `shrink with factor 1 returns same size`() {
        val box = AABB(x = 10f, y = 20f, width = 50f, height = 60f)
        val shrunk = box.shrink(1f)

        assertEquals(box.width, shrunk.width)
        assertEquals(box.height, shrunk.height)
    }

    @Test
    fun `contained box intersects`() {
        val outer = AABB(x = 0f, y = 0f, width = 100f, height = 100f)
        val inner = AABB(x = 25f, y = 25f, width = 50f, height = 50f)

        assertTrue(outer.intersects(inner))
        assertTrue(inner.intersects(outer))
    }

    @Test
    fun `horizontally separated boxes do not intersect`() {
        val box1 = AABB(x = 0f, y = 0f, width = 50f, height = 50f)
        val box2 = AABB(x = 100f, y = 0f, width = 50f, height = 50f)

        assertFalse(box1.intersects(box2))
    }

    @Test
    fun `player and obstacle collision scenario`() {
        // Simulate actual game scenario
        val playerBounds = AABB(
            x = GameConfig.PLAYER_START_X,
            y = GameConfig.GROUND_Y - GameConfig.PLAYER_HEIGHT,
            width = GameConfig.PLAYER_WIDTH,
            height = GameConfig.PLAYER_HEIGHT
        )

        // Obstacle directly in front of player
        val obstacleBounds = AABB(
            x = GameConfig.PLAYER_START_X + 10f,
            y = GameConfig.GROUND_Y - GameConfig.SMALL_CACTUS_HEIGHT,
            width = GameConfig.SMALL_CACTUS_WIDTH,
            height = GameConfig.SMALL_CACTUS_HEIGHT
        )

        assertTrue(playerBounds.intersects(obstacleBounds))
    }

    @Test
    fun `player jumping over obstacle no collision`() {
        // Player at jump height
        val playerBounds = AABB(
            x = GameConfig.PLAYER_START_X,
            y = 150f, // High in air
            width = GameConfig.PLAYER_WIDTH,
            height = GameConfig.PLAYER_HEIGHT
        )

        // Ground-level obstacle
        val obstacleBounds = AABB(
            x = GameConfig.PLAYER_START_X,
            y = GameConfig.GROUND_Y - GameConfig.SMALL_CACTUS_HEIGHT,
            width = GameConfig.SMALL_CACTUS_WIDTH,
            height = GameConfig.SMALL_CACTUS_HEIGHT
        )

        assertFalse(playerBounds.intersects(obstacleBounds))
    }
}
