package com.rithwik.dinorunner.domain.repository

import com.rithwik.dinorunner.domain.model.Settings
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing user settings.
 * Interface in domain, implementation in data layer.
 */
interface SettingsRepository {
    /**
     * Observe current settings.
     */
    fun getSettings(): Flow<Settings>

    /**
     * Update sound enabled setting.
     */
    suspend fun setSoundEnabled(enabled: Boolean)

    /**
     * Update haptics enabled setting.
     */
    suspend fun setHapticsEnabled(enabled: Boolean)

    /**
     * Update dark theme setting.
     */
    suspend fun setDarkTheme(enabled: Boolean)
}
