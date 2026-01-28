package com.rithwik.dinorunner.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.rithwik.dinorunner.domain.repository.ScoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * DataStore implementation of ScoreRepository.
 */
class ScoreRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : ScoreRepository {

    override fun getHighScore(): Flow<Int> {
        return dataStore.data.map { preferences ->
            preferences[HIGH_SCORE_KEY] ?: 0
        }
    }

    override suspend fun updateHighScore(score: Int): Boolean {
        val currentHighScore = dataStore.data.first()[HIGH_SCORE_KEY] ?: 0
        if (score > currentHighScore) {
            dataStore.edit { preferences ->
                preferences[HIGH_SCORE_KEY] = score
            }
            return true
        }
        return false
    }

    companion object {
        private val HIGH_SCORE_KEY = intPreferencesKey("high_score")
    }
}
