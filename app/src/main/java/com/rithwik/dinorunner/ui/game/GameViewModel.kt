package com.rithwik.dinorunner.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rithwik.dinorunner.core.engine.EngineState
import com.rithwik.dinorunner.core.engine.GameConfig
import com.rithwik.dinorunner.core.engine.GameEngine
import com.rithwik.dinorunner.core.engine.GamePhase
import com.rithwik.dinorunner.domain.audio.GameSound
import com.rithwik.dinorunner.domain.audio.SoundManager
import com.rithwik.dinorunner.domain.haptics.HapticType
import com.rithwik.dinorunner.domain.haptics.HapticsManager
import com.rithwik.dinorunner.domain.mapper.StateMapper
import com.rithwik.dinorunner.domain.model.GameIntent
import com.rithwik.dinorunner.domain.model.RenderState
import com.rithwik.dinorunner.domain.model.Settings
import com.rithwik.dinorunner.domain.repository.ScoreRepository
import com.rithwik.dinorunner.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the game screen.
 * Orchestrates the game loop and maps engine state to UI state.
 */
@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameEngine: GameEngine,
    private val scoreRepository: ScoreRepository,
    private val settingsRepository: SettingsRepository,
    private val soundManager: SoundManager,
    private val hapticsManager: HapticsManager,
) : ViewModel() {

    private var engineState = EngineState.initial()
    private var gameLoopJob: Job? = null
    private var lastFrameTimeMs: Long = 0L
    private var lastMilestoneScore = 0

    private val _renderState = MutableStateFlow(RenderState.initial())
    val renderState: StateFlow<RenderState> = _renderState.asStateFlow()

    val settings: StateFlow<Settings> = settingsRepository.getSettings()
        .stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    init {
        viewModelScope.launch {
            // Initialize render state with high score
            val highScore = scoreRepository.getHighScore().first()
            updateRenderState(highScore)
        }

        // Observe settings changes
        viewModelScope.launch {
            settings.collect { settings ->
                soundManager.setEnabled(settings.soundEnabled)
                hapticsManager.setEnabled(settings.hapticsEnabled)
            }
        }
    }

    /**
     * Process a game intent.
     */
    fun onIntent(intent: GameIntent) {
        when (intent) {
            is GameIntent.Start -> handleStart()
            is GameIntent.Jump -> handleJump()
            is GameIntent.Pause -> handlePause()
            is GameIntent.Resume -> handleResume()
            is GameIntent.Reset -> handleReset()
            is GameIntent.Tick -> handleTick(intent.deltaMs)
            is GameIntent.ToggleSound -> handleToggleSound(intent.enabled)
            is GameIntent.ToggleHaptics -> handleToggleHaptics(intent.enabled)
        }
    }

    private fun handleStart() {
        if (engineState.phase == GamePhase.READY || engineState.phase == GamePhase.GAME_OVER) {
            engineState = gameEngine.start(engineState)
            lastMilestoneScore = 0
            startGameLoop()
            updateRenderStateAsync()
        }
    }

    private fun handleJump() {
        if (engineState.phase == GamePhase.RUNNING && engineState.player.isOnGround) {
            engineState = gameEngine.jump(engineState)
            soundManager.play(GameSound.JUMP)
            hapticsManager.vibrate(HapticType.LIGHT)
            updateRenderStateAsync()
        }
    }

    private fun handlePause() {
        if (engineState.phase == GamePhase.RUNNING) {
            engineState = gameEngine.pause(engineState)
            stopGameLoop()
            updateRenderStateAsync()
        }
    }

    private fun handleResume() {
        if (engineState.phase == GamePhase.PAUSED) {
            engineState = gameEngine.resume(engineState)
            startGameLoop()
            updateRenderStateAsync()
        }
    }

    private fun handleReset() {
        stopGameLoop()
        engineState = gameEngine.reset()
        lastMilestoneScore = 0
        updateRenderStateAsync()
    }

    private fun handleTick(deltaMs: Long) {
        if (engineState.phase != GamePhase.RUNNING) return

        val previousPhase = engineState.phase
        val previousScore = engineState.score

        engineState = gameEngine.tick(engineState, deltaMs)

        // Check for game over
        if (engineState.phase == GamePhase.GAME_OVER && previousPhase == GamePhase.RUNNING) {
            handleGameOver()
        }

        // Check for score milestone
        checkScoreMilestone(previousScore)

        updateRenderStateAsync()
    }

    private fun handleGameOver() {
        stopGameLoop()
        soundManager.play(GameSound.GAME_OVER)
        hapticsManager.vibrate(HapticType.HEAVY)

        viewModelScope.launch {
            val isNewHighScore = scoreRepository.updateHighScore(engineState.score)
            if (isNewHighScore) {
                // Could trigger celebration animation
            }
            updateRenderState(engineState.score.coerceAtLeast(scoreRepository.getHighScore().first()))
        }
    }

    private fun checkScoreMilestone(previousScore: Int) {
        val currentMilestone = engineState.score / GameConfig.MILESTONE_INTERVAL
        val previousMilestone = previousScore / GameConfig.MILESTONE_INTERVAL

        if (currentMilestone > previousMilestone && currentMilestone > lastMilestoneScore / GameConfig.MILESTONE_INTERVAL) {
            lastMilestoneScore = engineState.score
            soundManager.play(GameSound.SCORE_MILESTONE)
            hapticsManager.vibrate(HapticType.MEDIUM)
        }
    }

    private fun handleToggleSound(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setSoundEnabled(enabled)
        }
    }

    private fun handleToggleHaptics(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHapticsEnabled(enabled)
        }
    }

    private fun startGameLoop() {
        stopGameLoop()
        lastFrameTimeMs = System.currentTimeMillis()

        gameLoopJob = viewModelScope.launch {
            while (isActive && engineState.phase == GamePhase.RUNNING) {
                val currentTimeMs = System.currentTimeMillis()
                val deltaMs = currentTimeMs - lastFrameTimeMs
                lastFrameTimeMs = currentTimeMs

                if (deltaMs > 0) {
                    onIntent(GameIntent.Tick(deltaMs))
                }

                // Target ~60 FPS
                delay(GameConfig.TARGET_FRAME_TIME_MS)
            }
        }
    }

    private fun stopGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = null
    }

    private fun updateRenderStateAsync() {
        viewModelScope.launch {
            val highScore = scoreRepository.getHighScore().first()
            updateRenderState(highScore)
        }
    }

    private fun updateRenderState(highScore: Int) {
        _renderState.value = StateMapper.toRenderState(engineState, highScore)
    }

    override fun onCleared() {
        super.onCleared()
        stopGameLoop()
        soundManager.release()
    }
}
