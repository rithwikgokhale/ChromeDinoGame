package com.rithwik.dinorunner.core.engine

import kotlin.random.Random

/**
 * Injectable random source for deterministic testing.
 * Production uses system random; tests can provide seeded instances.
 */
interface RandomSource {
    /**
     * Returns a random float in [0, 1).
     */
    fun nextFloat(): Float

    /**
     * Returns a random int in [from, until).
     */
    fun nextInt(from: Int, until: Int): Int

    /**
     * Returns a random float in [from, until).
     */
    fun nextFloatInRange(from: Float, until: Float): Float =
        from + nextFloat() * (until - from)
}

/**
 * Default implementation using Kotlin's Random.
 */
class DefaultRandomSource(seed: Long? = null) : RandomSource {
    private val random: Random = if (seed != null) Random(seed) else Random.Default

    override fun nextFloat(): Float = random.nextFloat()

    override fun nextInt(from: Int, until: Int): Int = random.nextInt(from, until)
}

/**
 * Seeded random source for deterministic tests.
 */
class SeededRandomSource(seed: Long) : RandomSource {
    private val random = Random(seed)

    override fun nextFloat(): Float = random.nextFloat()

    override fun nextInt(from: Int, until: Int): Int = random.nextInt(from, until)
}
