package com.rithwik.dinorunner.core.engine

/**
 * Injectable clock for deterministic testing.
 * Production uses system time; tests can provide controlled time.
 */
interface Clock {
    /**
     * Returns the current time in milliseconds.
     */
    fun currentTimeMillis(): Long
}

/**
 * Default clock using system time.
 */
class SystemClock : Clock {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
}

/**
 * Fake clock for testing with controllable time.
 */
class FakeClock(private var timeMs: Long = 0L) : Clock {
    override fun currentTimeMillis(): Long = timeMs

    fun advance(deltaMs: Long) {
        timeMs += deltaMs
    }

    fun setTime(timeMs: Long) {
        this.timeMs = timeMs
    }
}
