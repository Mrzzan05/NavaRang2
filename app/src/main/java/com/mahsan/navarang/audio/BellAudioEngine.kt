package com.mahsan.navarang.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.mahsan.navarang.data.model.RahaInstrument

class BellAudioEngine(context: Context) {
    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<Int, Int>() // barId -> soundPoolId

    init {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attributes)
            .build()

        RahaInstrument.bars.forEach { bar ->
            soundIds[bar.id] = soundPool.load(context, bar.soundResId, 1)
        }
    }

    fun playBar(barId: Int, muted: Boolean = false) {
        if (muted) return
        val soundId = soundIds[barId] ?: return
        soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f)
    }

    fun release() {
        soundPool.release()
    }
}
