package com.nightfall.chess.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.nightfall.chess.R
import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.core.chess.Piece
import com.nightfall.chess.core.chess.Position
import com.nightfall.chess.data.local.prefs.UserSettings

enum class SoundEvent { Move, Capture, Castle, Check, Promote, End, Brilliant }

class SoundPlayer(private val appContext: Context) {
    private val res =
        mapOf(
            "default" to listOf(
                R.raw.snd_default_move, R.raw.snd_default_capture, R.raw.snd_default_castle,
                R.raw.snd_default_check, R.raw.snd_default_promote, R.raw.snd_default_end, R.raw.snd_default_brilliant,
            ),
            "nature" to listOf(
                R.raw.snd_nature_move, R.raw.snd_nature_capture, R.raw.snd_nature_castle,
                R.raw.snd_nature_check, R.raw.snd_nature_promote, R.raw.snd_nature_end, R.raw.snd_nature_brilliant,
            ),
            "metal" to listOf(
                R.raw.snd_metal_move, R.raw.snd_metal_capture, R.raw.snd_metal_castle,
                R.raw.snd_metal_check, R.raw.snd_metal_promote, R.raw.snd_metal_end, R.raw.snd_metal_brilliant,
            ),
            "marble" to listOf(
                R.raw.snd_marble_move, R.raw.snd_marble_capture, R.raw.snd_marble_castle,
                R.raw.snd_marble_check, R.raw.snd_marble_promote, R.raw.snd_marble_end, R.raw.snd_marble_brilliant,
            ),
            "space" to listOf(
                R.raw.snd_space_move, R.raw.snd_space_capture, R.raw.snd_space_castle,
                R.raw.snd_space_check, R.raw.snd_space_promote, R.raw.snd_space_end, R.raw.snd_space_brilliant,
            ),
        )

    private val pool =
        SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .build()

    private val loaded = HashMap<String, IntArray>()

    private fun ensureSet(setId: String): IntArray? {
        loaded[setId]?.let { return it }
        val ids = res[setId] ?: return null
        return IntArray(ids.size) { pool.load(appContext, ids[it], 1) }.also { loaded[setId] = it }
    }

    fun play(event: SoundEvent, soundSetId: String, volume: Float = 0.85f) {
        if (soundSetId == "off" || volume <= 0.01f) return
        val v = volume.coerceIn(0f, 1f)
        val ids = ensureSet(soundSetId) ?: return
        pool.play(ids[event.ordinal], v, v, 1, 0, 1f)
    }

    /** Plays a gameplay sound only when the master, event and interface toggles allow it. */
    fun play(event: SoundEvent, settings: UserSettings) {
        if (!settings.playSounds) return
        val allowed =
            when (event) {
                SoundEvent.Move, SoundEvent.Castle, SoundEvent.Promote -> settings.moveSounds
                SoundEvent.Capture -> settings.captureSounds
                SoundEvent.Check -> settings.checkSounds
                SoundEvent.End -> settings.checkmateSounds && settings.gameEndSounds
                SoundEvent.Brilliant -> settings.interfaceSounds
            }
        if (!allowed) return
        play(event, settings.soundSetId, settings.soundVolume)
    }

    fun playGameStart(settings: UserSettings) {
        if (!settings.playSounds || !settings.gameStartSounds) return
        play(SoundEvent.Castle, settings.soundSetId, settings.soundVolume * 0.85f)
    }

    fun playLowTimeWarning(settings: UserSettings) {
        if (!settings.playSounds || !settings.clockSoundEnabled) return
        play(SoundEvent.Check, settings.soundSetId, (settings.soundVolume * 0.55f).coerceIn(0.15f, 0.8f))
    }

    fun playNotificationCue(settings: UserSettings) {
        if (!settings.playSounds || !settings.notificationSounds) return
        play(SoundEvent.Brilliant, settings.soundSetId, settings.soundVolume * 0.75f)
    }

    fun playEventPreview(event: SoundEvent, settings: UserSettings) {
        if (settings.soundSetId == "off") return
        play(event, settings.soundSetId, settings.soundVolume.coerceAtLeast(0.35f))
    }

    /** Preview used by sound selectors; respects interface sound and volume preferences. */
    fun playPreview(settings: UserSettings) {
        if (!settings.playSounds || !settings.interfaceSounds) return
        play(SoundEvent.Move, settings.soundSetId, settings.soundVolume)
    }

    fun eventFor(before: Position, m: Move): SoundEvent {
        val after = before.play(m)
        return when {
            after.isCheckmate() || after.isStalemate() -> SoundEvent.End
            after.inCheck() -> SoundEvent.Check
            m.promo != Piece.NONE -> SoundEvent.Promote
            before.isCastle(m) -> SoundEvent.Castle
            before.isCapture(m) -> SoundEvent.Capture
            else -> SoundEvent.Move
        }
    }

    companion object {
        val sets =
            listOf(
                "default" to "Classic Wood",
                "marble" to "Marble",
                "metal" to "Steel",
                "nature" to "Timber",
                "space" to "Synth",
                "off" to "Muted",
            )
    }
}
