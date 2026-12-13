package com.example.gridmind.audio

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Provides the shared [GameAudioManager] to any Composable without threading it through
 * every screen signature. Installed once in MainActivity.
 */
val LocalGameAudio = staticCompositionLocalOf<GameAudioManager> {
    error("LocalGameAudio not provided. Wrap content with CompositionLocalProvider(LocalGameAudio provides ...).")
}
