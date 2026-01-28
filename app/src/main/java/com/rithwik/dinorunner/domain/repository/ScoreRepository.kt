package com.rithwik.dinorunner.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing high scores.
 * Interface in domain, implementation in data layer.
 */
interface ScoreRepository {
    /**
     * Observe the current high score.
     */
    fun getHighScore(): Flow<Int>

    /**
     * Update high score if the new score is higher.
     * Returns true if the high score was updated.
     */
    suspend fun updateHighScore(score: Int): Boolean
}
