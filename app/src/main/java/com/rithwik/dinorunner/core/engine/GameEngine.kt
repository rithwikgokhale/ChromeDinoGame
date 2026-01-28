package com.rithwik.dinorunner.core.engine

/**
 * Pure, deterministic game engine.
 * No Android imports, no coroutines - just pure Kotlin logic.
 *
 * The engine follows a reducer pattern:
 * nextState = reduce(currentState, input, deltaTime)
 *
 * This makes the engine easily testable and predictable.
 */
class GameEngine(
    private val randomSource: RandomSource = DefaultRandomSource(),
) {

    /**
     * Process a game tick with the given delta time.
     * This is the main update function called every frame.
     */
    fun tick(
        state: EngineState,
        deltaMs: Long,
    ): EngineState {
        if (state.phase != GamePhase.RUNNING) {
            return state
        }

        // Clamp delta to prevent physics explosion after pause
        val clampedDeltaMs = deltaMs.coerceAtMost(GameConfig.MAX_DELTA_MS)
        val deltaSec = clampedDeltaMs / 1000f

        // Update player physics
        val updatedPlayer = Physics.updatePlayer(state.player, deltaSec)

        // Update obstacles
        val movedObstacles = Physics.updateObstacles(state.obstacles, state.speedPxPerSec, deltaSec)

        // Check collision
        if (Physics.checkCollision(updatedPlayer, movedObstacles)) {
            return state.copy(
                phase = GamePhase.GAME_OVER,
                player = updatedPlayer,
                obstacles = movedObstacles
            )
        }

        // Spawn new obstacles
        val (newObstacles, newSpawnX) = spawnObstacles(
            obstacles = movedObstacles,
            nextSpawnX = state.nextObstacleSpawnX,
            speed = state.speedPxPerSec,
            deltaSec = deltaSec,
            score = state.score
        )

        // Update clouds
        val updatedClouds = updateAndSpawnClouds(
            clouds = Physics.updateClouds(state.clouds, state.speedPxPerSec, deltaSec),
            deltaSec = deltaSec
        )

        // Update speed (difficulty ramp)
        val newSpeed = Physics.calculateSpeed(state.speedPxPerSec, deltaSec)

        // Update score
        val newScore = Physics.calculateScore(state.score, deltaSec)

        // Update ground offset
        val newGroundOffset = Physics.updateGroundOffset(state.groundOffset, state.speedPxPerSec, deltaSec)

        return state.copy(
            worldTimeMs = state.worldTimeMs + clampedDeltaMs,
            speedPxPerSec = newSpeed,
            player = updatedPlayer,
            obstacles = newObstacles,
            clouds = updatedClouds,
            score = newScore,
            nextObstacleSpawnX = newSpawnX,
            groundOffset = newGroundOffset
        )
    }

    /**
     * Handle jump input.
     */
    fun jump(state: EngineState): EngineState {
        if (state.phase != GamePhase.RUNNING) {
            return state
        }
        return state.copy(player = Physics.jump(state.player))
    }

    /**
     * Start the game from ready state.
     */
    fun start(state: EngineState): EngineState {
        return when (state.phase) {
            GamePhase.READY -> state.copy(phase = GamePhase.RUNNING)
            GamePhase.GAME_OVER -> EngineState.initial().copy(phase = GamePhase.RUNNING)
            else -> state
        }
    }

    /**
     * Pause the game.
     */
    fun pause(state: EngineState): EngineState {
        if (state.phase != GamePhase.RUNNING) {
            return state
        }
        return state.copy(phase = GamePhase.PAUSED)
    }

    /**
     * Resume the game.
     */
    fun resume(state: EngineState): EngineState {
        if (state.phase != GamePhase.PAUSED) {
            return state
        }
        return state.copy(phase = GamePhase.RUNNING)
    }

    /**
     * Reset to initial state.
     */
    fun reset(): EngineState = EngineState.initial()

    /**
     * Spawn obstacles based on distance traveled.
     */
    private fun spawnObstacles(
        obstacles: List<ObstacleState>,
        nextSpawnX: Float,
        speed: Float,
        deltaSec: Float,
        score: Int,
    ): Pair<List<ObstacleState>, Float> {
        val distanceTraveled = speed * deltaSec
        var currentSpawnX = nextSpawnX - distanceTraveled
        val newObstacles = obstacles.toMutableList()

        // Spawn obstacles when we've traveled past the spawn point
        while (currentSpawnX <= GameConfig.WORLD_WIDTH) {
            val newObstacle = createRandomObstacle(currentSpawnX, score)
            newObstacles.add(newObstacle)

            // Calculate next spawn distance
            val spawnGap = randomSource.nextFloatInRange(
                GameConfig.MIN_OBSTACLE_SPAWN_DISTANCE,
                GameConfig.MAX_OBSTACLE_SPAWN_DISTANCE
            )
            currentSpawnX += spawnGap
        }

        return Pair(newObstacles, currentSpawnX)
    }

    /**
     * Create a random obstacle based on current score.
     * Birds only spawn after a certain score threshold.
     */
    private fun createRandomObstacle(x: Float, score: Int): ObstacleState {
        val canSpawnBird = score >= GameConfig.BIRD_SPAWN_SCORE_THRESHOLD
        val maxType = if (canSpawnBird) 4 else 2
        val typeIndex = randomSource.nextInt(0, maxType)

        return when (typeIndex) {
            0 -> createSmallCactus(x)
            1 -> createLargeCactus(x)
            2 -> createBird(x, low = true)
            else -> createBird(x, low = false)
        }
    }

    private fun createSmallCactus(x: Float): ObstacleState = ObstacleState(
        x = x,
        y = GameConfig.GROUND_Y - GameConfig.SMALL_CACTUS_HEIGHT,
        width = GameConfig.SMALL_CACTUS_WIDTH,
        height = GameConfig.SMALL_CACTUS_HEIGHT,
        type = ObstacleType.SMALL_CACTUS
    )

    private fun createLargeCactus(x: Float): ObstacleState = ObstacleState(
        x = x,
        y = GameConfig.GROUND_Y - GameConfig.LARGE_CACTUS_HEIGHT,
        width = GameConfig.LARGE_CACTUS_WIDTH,
        height = GameConfig.LARGE_CACTUS_HEIGHT,
        type = ObstacleType.LARGE_CACTUS
    )

    private fun createBird(x: Float, low: Boolean): ObstacleState = ObstacleState(
        x = x,
        y = if (low) GameConfig.BIRD_LOW_Y - GameConfig.BIRD_HEIGHT else GameConfig.BIRD_HIGH_Y,
        width = GameConfig.BIRD_WIDTH,
        height = GameConfig.BIRD_HEIGHT,
        type = if (low) ObstacleType.BIRD_LOW else ObstacleType.BIRD_HIGH
    )

    /**
     * Update and potentially spawn new clouds.
     */
    private fun updateAndSpawnClouds(
        clouds: List<CloudState>,
        deltaSec: Float,
    ): List<CloudState> {
        val maxClouds = 3
        if (clouds.size >= maxClouds) {
            return clouds
        }

        // Randomly spawn clouds
        val spawnChance = deltaSec * 0.5f // 50% chance per second
        if (randomSource.nextFloat() > spawnChance) {
            return clouds
        }

        // Check if there's enough space for a new cloud
        val rightmostCloudX = clouds.maxOfOrNull { it.x } ?: 0f
        if (rightmostCloudX > GameConfig.WORLD_WIDTH - 200f) {
            return clouds
        }

        val newCloud = CloudState(
            x = GameConfig.WORLD_WIDTH,
            y = randomSource.nextFloatInRange(GameConfig.CLOUD_MIN_Y, GameConfig.CLOUD_MAX_Y)
        )

        return clouds + newCloud
    }
}
