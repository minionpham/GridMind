package com.example.gridmind.presentation.game

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.gridmind.audio.GameAudioManager
import com.example.gridmind.audio.GameSound
import com.example.gridmind.domain.model.GameSettings

/** Plays result sound / vibration according to user settings. */
class FeedbackPlayer(context: Context, private val audio: GameAudioManager) {
    private val appContext = context.applicationContext

    fun play(success: Boolean, settings: GameSettings) {
        if (settings.soundEnabled) {
            audio.play(if (success) GameSound.SUCCESS else GameSound.FAIL)
        }
        if (settings.vibrationEnabled) vibrate(if (success) 80L else 250L)
    }

    private fun vibrate(millis: Long) {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            vibrator.vibrate(VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
}
