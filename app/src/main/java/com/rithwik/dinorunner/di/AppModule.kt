package com.rithwik.dinorunner.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.rithwik.dinorunner.core.engine.DefaultRandomSource
import com.rithwik.dinorunner.core.engine.GameEngine
import com.rithwik.dinorunner.core.engine.RandomSource
import com.rithwik.dinorunner.data.audio.AndroidSoundManager
import com.rithwik.dinorunner.data.haptics.AndroidHapticsManager
import com.rithwik.dinorunner.data.repository.ScoreRepositoryImpl
import com.rithwik.dinorunner.data.repository.SettingsRepositoryImpl
import com.rithwik.dinorunner.domain.audio.SoundManager
import com.rithwik.dinorunner.domain.haptics.HapticsManager
import com.rithwik.dinorunner.domain.repository.ScoreRepository
import com.rithwik.dinorunner.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dino_runner_prefs")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    @Provides
    @Singleton
    fun provideRandomSource(): RandomSource {
        return DefaultRandomSource()
    }

    @Provides
    @Singleton
    fun provideGameEngine(randomSource: RandomSource): GameEngine {
        return GameEngine(randomSource)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindScoreRepository(impl: ScoreRepositoryImpl): ScoreRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindSoundManager(impl: AndroidSoundManager): SoundManager

    @Binds
    @Singleton
    abstract fun bindHapticsManager(impl: AndroidHapticsManager): HapticsManager
}
