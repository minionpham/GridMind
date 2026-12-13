package com.example.gridmind.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.annotation.RawRes
import com.example.gridmind.R

/** Short sound effects available from res/raw. */
enum class GameSound(@RawRes val res: Int) {
    CLICK(R.raw.click),
    TAP(R.raw.tap),
    SELECT(R.raw.select),
    DESELECT(R.raw.toggle),
    CONFIRM(R.raw.confirm),
    SUCCESS(R.raw.level_up),
    FAIL(R.raw.error),
    WARNING(R.raw.warning),
    UNLOCK(R.raw.unlock),
    POPUP(R.raw.popup),
    MENU_OPEN(R.raw.menu_open),
    MENU_CLOSE(R.raw.menu_close)
}

/**
 * Loads and plays the game's short sound effects using [SoundPool].
 * Independent from any single screen; shared for the whole app lifetime via AppContainer.
 */
class GameAudioManager(context: Context) {

    /** Toggled from GameSettings.soundEnabled. */
    @Volatile
    var enabled: Boolean = true

    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundIds = HashMap<GameSound, Int>()
    private val readyIds = HashSet<Int>()

    init {
        pool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) synchronized(readyIds) { readyIds += sampleId }
        }
        val appContext = context.applicationContext
        GameSound.entries.forEach { sound ->
            soundIds[sound] = pool.load(appContext, sound.res, 1)
        }
    }

    /** Plays [sound] once, if sound is enabled and the clip has finished loading. */
    fun play(sound: GameSound) {
        if (!enabled) return
        val id = soundIds[sound] ?: return
        val ready = synchronized(readyIds) { id in readyIds }
        if (ready) pool.play(id, 1f, 1f, 1, 0, 1f)
    }

    fun release() {
        pool.release()
    }
}
