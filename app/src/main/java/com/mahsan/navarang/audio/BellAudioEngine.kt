package com.mahsan.navarang.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.mahsan.navarang.data.model.RahaInstrument
import java.util.concurrent.ConcurrentHashMap

class BellAudioEngine(context: Context) {
    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<Int, Int>() // barId -> soundPoolId
    private val loadedSounds = ConcurrentHashMap.newKeySet<Int>()

    init {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(12)
            .setAudioAttributes(attributes)
            .build()

        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSounds.add(sampleId)
            }
        }

        RahaInstrument.bars.forEach { bar ->
            soundIds[bar.id] = soundPool.load(context, bar.soundResId, 1)
        }
    }

    fun playBar(barId: Int, muted: Boolean = false, volume: Float = 1.0f) {
        if (muted) return
        val soundId = soundIds[barId] ?: return
        if (loadedSounds.isNotEmpty() && soundId !in loadedSounds) return
        val clamped = volume.coerceIn(0f, 1f)
        soundPool.play(soundId, clamped, clamped, 1, 0, 1.0f)
    }

    fun release() {
        loadedSounds.clear()
        soundPool.release()
    }
}
