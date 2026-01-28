package com.rithwik.dinorunner.core.engine

/**
 * Axis-Aligned Bounding Box for collision detection.
 */
data class AABB(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
) {
    val left: Float get() = x
    val right: Float get() = x + width
    val top: Float get() = y
    val bottom: Float get() = y + height

    /**
     * Returns a shrunk hitbox for more forgiving collision.
     */
    fun shrink(factor: Float): AABB {
        val shrinkX = width * (1f - factor) / 2f
        val shrinkY = height * (1f - factor) / 2f
        return AABB(
            x = x + shrinkX,
            y = y + shrinkY,
            width = width * factor,
            height = height * factor
        )
    }

    /**
     * Check if this AABB intersects with another.
     */
    fun intersects(other: AABB): Boolean {
        return left < other.right &&
            right > other.left &&
            top < other.bottom &&
            bottom > other.top
    }
}

/**
 * Player state - the dinosaur.
 */
data class PlayerState(
    val y: Float,
    val velocityY: Float,
    val isOnGround: Boolean,
) {
    val x: Float = GameConfig.PLAYER_START_X

    fun getBounds(): AABB = AABB(
        x = x,
        y = y,
        width = GameConfig.PLAYER_WIDTH,
        height = GameConfig.PLAYER_HEIGHT
    )
}

/**
 * Types of obstacles in the game.
 */
enum class ObstacleType {
    SMALL_CACTUS,
    LARGE_CACTUS,
    BIRD_LOW,
    BIRD_HIGH,
}

/**
 * Obstacle state - cacti and birds.
 */
data class ObstacleState(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val type: ObstacleType,
) {
    fun getBounds(): AABB = AABB(x = x, y = y, width = width, height = height)
}

/**
 * Cloud state for background decoration.
 */
data class CloudState(
    val x: Float,
    val y: Float,
)

/**
 * Game phases.
 */
enum class GamePhase {
    READY,
    RUNNING,
    PAUSED,
    GAME_OVER,
}

/**
 * Complete engine state - immutable snapshot of the game world.
 */
data class EngineState(
    val phase: GamePhase,
    val worldTimeMs: Long,
    val speedPxPerSec: Float,
    val player: PlayerState,
    val obstacles: List<ObstacleState>,
    val clouds: List<CloudState>,
    val score: Int,
    val nextObstacleSpawnX: Float,
    val groundOffset: Float,
) {
    companion object {
        fun initial(): EngineState = EngineState(
            phase = GamePhase.READY,
            worldTimeMs = 0L,
            speedPxPerSec = GameConfig.INITIAL_SPEED,
            player = PlayerState(
                y = GameConfig.GROUND_Y - GameConfig.PLAYER_HEIGHT,
                velocityY = 0f,
                isOnGround = true
            ),
            obstacles = emptyList(),
            clouds = emptyList(),
            score = 0,
            nextObstacleSpawnX = GameConfig.WORLD_WIDTH + GameConfig.MIN_OBSTACLE_SPAWN_DISTANCE,
            groundOffset = 0f
        )
    }
}
