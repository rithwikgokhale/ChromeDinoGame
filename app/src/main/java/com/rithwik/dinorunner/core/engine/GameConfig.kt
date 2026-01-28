package com.rithwik.dinorunner.core.engine

/**
 * Game configuration constants for tuning gameplay mechanics.
 * All values are in logical units (pixels at baseline density).
 */
object GameConfig {
    // Screen dimensions (logical units, will be scaled)
    const val WORLD_WIDTH = 800f
    const val WORLD_HEIGHT = 400f

    // Ground
    const val GROUND_Y = 320f
    const val GROUND_HEIGHT = 2f

    // Player dimensions and position
    const val PLAYER_WIDTH = 44f
    const val PLAYER_HEIGHT = 47f
    const val PLAYER_START_X = 80f

    // Physics
    const val GRAVITY = 2800f // pixels/sec^2
    const val JUMP_VELOCITY = -850f // negative = upward
    const val MAX_FALL_VELOCITY = 1200f

    // Movement speed
    const val INITIAL_SPEED = 350f // pixels/sec
    const val MAX_SPEED = 800f
    const val SPEED_INCREMENT_PER_SECOND = 8f

    // Obstacles
    const val MIN_OBSTACLE_SPAWN_DISTANCE = 300f
    const val MAX_OBSTACLE_SPAWN_DISTANCE = 600f

    // Cactus types
    const val SMALL_CACTUS_WIDTH = 25f
    const val SMALL_CACTUS_HEIGHT = 50f
    const val LARGE_CACTUS_WIDTH = 50f
    const val LARGE_CACTUS_HEIGHT = 70f

    // Bird (pterodactyl)
    const val BIRD_WIDTH = 46f
    const val BIRD_HEIGHT = 40f
    const val BIRD_LOW_Y = 280f // ground level
    const val BIRD_HIGH_Y = 220f // jumping height

    // Cloud
    const val CLOUD_WIDTH = 46f
    const val CLOUD_HEIGHT = 14f
    const val CLOUD_MIN_Y = 80f
    const val CLOUD_MAX_Y = 160f
    const val CLOUD_SPEED_FACTOR = 0.3f

    // Scoring
    const val SCORE_PER_SECOND = 10
    const val MILESTONE_INTERVAL = 100 // score milestone for effects

    // Difficulty ramp
    const val BIRD_SPAWN_SCORE_THRESHOLD = 200
    const val DIFFICULTY_INCREASE_INTERVAL_MS = 5000L

    // Collision box shrink factor (for forgiving hitboxes)
    const val HITBOX_SHRINK_FACTOR = 0.8f

    // Game loop
    const val TARGET_FRAME_TIME_MS = 16L // ~60 FPS
    const val MAX_DELTA_MS = 100L // clamp to prevent physics explosion
}
