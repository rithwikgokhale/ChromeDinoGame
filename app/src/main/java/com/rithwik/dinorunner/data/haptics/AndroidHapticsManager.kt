package com.rithwik.dinorunner.data.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.rithwik.dinorunner.domain.haptics.HapticType
import com.rithwik.dinorunner.domain.haptics.HapticsManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Android implementation of HapticsManager.
 */
@Singleton
class AndroidHapticsManager @Inject constructor(
    @ApplicationContext private val context: Context,
) : HapticsManager {

    private var enabled = true
    private val vibrator: Vibrator? = getVibrator()

    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    override fun vibrate(type: HapticType) {
        if (!enabled) return
        if (vibrator?.hasVibrator() != true) return

        val effect = when (type) {
            HapticType.LIGHT -> VibrationEffect.createOneShot(
                LIGHT_DURATION_MS,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
            HapticType.MEDIUM -> VibrationEffect.createOneShot(
                MEDIUM_DURATION_MS,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
            HapticType.HEAVY -> VibrationEffect.createOneShot(
                HEAVY_DURATION_MS,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
        }

        try {
            vibrator.vibrate(effect)
        } catch (e: SecurityException) {
            // Vibrate permission not granted
        }
    }

    override fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    companion object {
        private const val LIGHT_DURATION_MS = 10L
        private const val MEDIUM_DURATION_MS = 30L
        private const val HEAVY_DURATION_MS = 50L
    }
}
