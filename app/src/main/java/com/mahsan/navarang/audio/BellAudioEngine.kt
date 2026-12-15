package com.mahsan.navarang.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.mahsan.navarang.R
import com.mahsan.navarang.data.model.InstrumentSound
import com.mahsan.navarang.data.model.RahaInstrument
import java.util.concurrent.ConcurrentHashMap

class BellAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private val soundPool: SoundPool
    private val loadedSounds = ConcurrentHashMap.newKeySet<Int>()

    // Map of (InstrumentSound -> Map(barId -> soundPoolId))
    private val instrumentSoundIds = ConcurrentHashMap<InstrumentSound, Map<Int, Int>>()

    private val sfxStarPopId: Int
    private val sfxWrongBoopId: Int
    private val sfxCheerChimeId: Int
    private val sfxConcertFanfareId: Int

    init {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(14)
            .setAudioAttributes(attributes)
            .build()

        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSounds.add(sampleId)
            }
        }

        // Load default Glockenspiel immediately + all 4 tiny playful SFX
        ensureInstrumentLoaded(InstrumentSound.GLOCKENSPIEL)
        sfxStarPopId = soundPool.load(appContext, R.raw.sfx_star_pop, 1)
        sfxWrongBoopId = soundPool.load(appContext, R.raw.sfx_wrong_boop, 1)
        sfxCheerChimeId = soundPool.load(appContext, R.raw.sfx_cheer_chime, 1)
        sfxConcertFanfareId = soundPool.load(appContext, R.raw.sfx_concert_fanfare, 1)
    }

    fun ensureInstrumentLoaded(instrument: InstrumentSound) {
        if (instrumentSoundIds.containsKey(instrument)) return
        val map = HashMap<Int, Int>(RahaInstrument.bars.size)
        RahaInstrument.bars.forEach { bar ->
            map[bar.id] = soundPool.load(appContext, bar.soundFor(instrument), 1)
        }
        instrumentSoundIds[instrument] = map
    }

    fun playBar(
        barId: Int,
        instrument: InstrumentSound = InstrumentSound.GLOCKENSPIEL,
        muted: Boolean = false,
        volume: Float = 1.0f
    ) {
        if (muted) return
        ensureInstrumentLoaded(instrument)
        val soundId = instrumentSoundIds[instrument]?.get(barId)
            ?: instrumentSoundIds[InstrumentSound.GLOCKENSPIEL]?.get(barId)
            ?: return
        // Fall back smoothly to Glockenspiel if a newly switched instrument sample is still decoding (~15ms)
        val readyId = if (soundId in loadedSounds) {
            soundId
        } else {
            instrumentSoundIds[InstrumentSound.GLOCKENSPIEL]?.get(barId)?.takeIf { it in loadedSounds } ?: soundId
        }
        val v = volume.coerceIn(0f, 1f)
        soundPool.play(readyId, v, v, 1, 0, 1.0f)
    }

    fun playStarPop(muted: Boolean = false) = playSfx(sfxStarPopId, muted, 0.85f)
    fun playWrongBoop(muted: Boolean = false) = playSfx(sfxWrongBoopId, muted, 0.55f)
    fun playCheerChime(muted: Boolean = false) = playSfx(sfxCheerChimeId, muted, 0.90f)
    fun playConcertFanfare(muted: Boolean = false) = playSfx(sfxConcertFanfareId, muted, 0.95f)

    private fun playSfx(soundId: Int, muted: Boolean, volume: Float) {
        if (muted || soundId !in loadedSounds) return
        soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
    }

    fun release() {
        loadedSounds.clear()
        instrumentSoundIds.clear()
        soundPool.release()
    }
}
