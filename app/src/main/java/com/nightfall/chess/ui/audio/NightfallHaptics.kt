package com.nightfall.chess.ui.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.nightfall.chess.data.local.prefs.UserSettings

object NightfallHaptics {
    fun pulse(context: Context, settings: UserSettings, isUiTap: Boolean = false) {
        if (!settings.hapticFeedback) return
        if (isUiTap && !settings.hapticUiFeedback) return
        pulseRaw(context, settings.hapticIntensity)
    }

    fun pulseMoveConfirm(context: Context, settings: UserSettings) {
        if (!settings.hapticFeedback && !settings.hapticMoveConfirm) return
        pulseRaw(context, settings.hapticIntensity)
    }

    fun pulseLowTime(context: Context, settings: UserSettings) {
        if (!settings.clockVibrationEnabled) return
        pulseRaw(context, settings.hapticIntensity.coerceAtLeast(2))
    }

    private fun pulseRaw(context: Context, intensity: Int) {
        val vibrator: Vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager ?: return
                mgr.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            }
        if (!vibrator.hasVibrator()) return
        val ms =
            when (intensity.coerceIn(1, 3)) {
                1 -> 14L
                2 -> 24L
                else -> 40L
            }
        val amp =
            when (intensity.coerceIn(1, 3)) {
                1 -> 60
                2 -> 130
                else -> 220
            }
        runCatching {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, amp))
        }
    }
}
