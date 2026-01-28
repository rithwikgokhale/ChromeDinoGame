package com.rithwik.dinorunner.core.engine

/**
 * Pure physics calculations for the game.
 * No side effects - all functions are deterministic.
 */
object Physics {

    /**
     * Apply gravity to player and update position.
     * Returns updated PlayerState.
     */
    fun updatePlayer(
        player: PlayerState,
        deltaSec: Float,
    ): PlayerState {
        if (player.isOnGround && player.velocityY >= 0f) {
            // Player is on ground and not jumping
            return player
        }

        // Apply gravity
        var newVelocityY = player.velocityY + GameConfig.GRAVITY * deltaSec

        // Clamp fall velocity
        if (newVelocityY > GameConfig.MAX_FALL_VELOCITY) {
            newVelocityY = GameConfig.MAX_FALL_VELOCITY
        }

        // Update position
        var newY = player.y + newVelocityY * deltaSec

        // Check ground collision
        val groundY = GameConfig.GROUND_Y - GameConfig.PLAYER_HEIGHT
        val isOnGround = if (newY >= groundY) {
            newY = groundY
            newVelocityY = 0f
            true
        } else {
            false
        }

        return PlayerState(
            y = newY,
            velocityY = newVelocityY,
            isOnGround = isOnGround
        )
    }

    /**
     * Apply jump impulse to player.
     * Only works if player is on ground.
     */
    fun jump(player: PlayerState): PlayerState {
        if (!player.isOnGround) {
            return player
        }
        return player.copy(
            velocityY = GameConfig.JUMP_VELOCITY,
            isOnGround = false
        )
    }

    /**
     * Move obstacles left based on speed and delta time.
     */
    fun updateObstacles(
        obstacles: List<ObstacleState>,
        speedPxPerSec: Float,
        deltaSec: Float,
    ): List<ObstacleState> {
        val deltaX = speedPxPerSec * deltaSec
        return obstacles.mapNotNull { obstacle ->
            val newX = obstacle.x - deltaX
            // Remove obstacles that are off screen
            if (newX + obstacle.width < 0) {
                null
            } else {
                obstacle.copy(x = newX)
            }
        }
    }

    /**
     * Move clouds left at a slower pace.
     */
    fun updateClouds(
        clouds: List<CloudState>,
        speedPxPerSec: Float,
        deltaSec: Float,
    ): List<CloudState> {
        val deltaX = speedPxPerSec * GameConfig.CLOUD_SPEED_FACTOR * deltaSec
        return clouds.mapNotNull { cloud ->
            val newX = cloud.x - deltaX
            if (newX + GameConfig.CLOUD_WIDTH < 0) {
                null
            } else {
                cloud.copy(x = newX)
            }
        }
    }

    /**
     * Check collision between player and any obstacle.
     * Uses shrunk hitboxes for more forgiving gameplay.
     */
    fun checkCollision(
        player: PlayerState,
        obstacles: List<ObstacleState>,
    ): Boolean {
        val playerBounds = player.getBounds().shrink(GameConfig.HITBOX_SHRINK_FACTOR)
        return obstacles.any { obstacle ->
            val obstacleBounds = obstacle.getBounds().shrink(GameConfig.HITBOX_SHRINK_FACTOR)
            playerBounds.intersects(obstacleBounds)
        }
    }

    /**
     * Calculate new speed based on elapsed time.
     * Speed increases gradually up to MAX_SPEED.
     */
    fun calculateSpeed(
        currentSpeed: Float,
        deltaSec: Float,
    ): Float {
        val newSpeed = currentSpeed + GameConfig.SPEED_INCREMENT_PER_SECOND * deltaSec
        return newSpeed.coerceAtMost(GameConfig.MAX_SPEED)
    }

    /**
     * Calculate score based on elapsed time.
     */
    fun calculateScore(
        currentScore: Int,
        deltaSec: Float,
    ): Int {
        return currentScore + (GameConfig.SCORE_PER_SECOND * deltaSec).toInt()
    }

    /**
     * Update ground offset for scrolling effect.
     */
    fun updateGroundOffset(
        currentOffset: Float,
        speedPxPerSec: Float,
        deltaSec: Float,
    ): Float {
        val newOffset = currentOffset + speedPxPerSec * deltaSec
        // Wrap around for seamless scrolling
        return newOffset % GameConfig.WORLD_WIDTH
    }
}
