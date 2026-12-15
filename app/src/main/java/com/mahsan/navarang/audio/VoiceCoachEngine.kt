package com.mahsan.navarang.audio

import android.content.Context
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import com.mahsan.navarang.ui.util.AppLanguage
import java.util.Locale

enum class CheerEvent { STEP_WIN, CONCERT_WIN, EAR_WIN, RAIN_WIN, TRY_AGAIN }

/**
 * Lightweight, 100% offline kid-friendly voice cheer engine using Android TextToSpeech.
 * Checks locale availability before speaking so devices without a Persian TTS voice pack
 * silently fall back to the bundled musical SFX without ever speaking garbled audio.
 */
class VoiceCoachEngine(context: Context) {
    private var tts: TextToSpeech? = null
    private var initialized = false
    private var lastSpeakMs = 0L
    private var phraseCursor = 0

    private val persianLocale = Locale("fa", "IR")
    private val englishLocale = Locale.US

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                initialized = (status == TextToSpeech.SUCCESS)
                if (initialized) {
                    tts?.setPitch(1.16f)
                    tts?.setSpeechRate(1.04f)
                }
            }
        }
    }

    fun speakCheer(event: CheerEvent, language: AppLanguage, enabled: Boolean, muted: Boolean) {
        if (!enabled || muted || !initialized) return
        val engine = tts ?: return
        val now = SystemClock.elapsedRealtime()
        if (now - lastSpeakMs < 900L) return

        val targetLocale = if (language.isPersian) persianLocale else englishLocale
        val avail = runCatching { engine.isLanguageAvailable(targetLocale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (avail < TextToSpeech.LANG_AVAILABLE) return

        val phrase = pickPhrase(event, language)
        lastSpeakMs = now
        runCatching {
            engine.language = targetLocale
            engine.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "navarang_cheer_${now}")
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        initialized = false
    }

    private fun pickPhrase(event: CheerEvent, language: AppLanguage): String {
        val list = if (language.isPersian) {
            when (event) {
                CheerEvent.STEP_WIN -> listOf("آفرین قهرمان!", "عالی زدی!", "فوق‌العاده بود!")
                CheerEvent.CONCERT_WIN -> listOf("ایول ستاره کنسرت!", "چه اجرای قشنگی بود!")
                CheerEvent.EAR_WIN -> listOf("آفرین! گوش تیزی داری!", "عالی بود!")
                CheerEvent.RAIN_WIN -> listOf("آفرین! چقدر ستاره گرفتی!", "قهرمان رنگ‌ها!")
                CheerEvent.TRY_AGAIN -> listOf("دوباره بزن!", "نزدیک بود!")
            }
        } else {
            when (event) {
                CheerEvent.STEP_WIN -> listOf("Great job!", "Awesome playing!", "Superstar!")
                CheerEvent.CONCERT_WIN -> listOf("Bravo concert star!", "Amazing performance!")
                CheerEvent.EAR_WIN -> listOf("Super ears!", "You got it!")
                CheerEvent.RAIN_WIN -> listOf("Woohoo! Star catcher!", "Fantastic job!")
                CheerEvent.TRY_AGAIN -> listOf("Try again!", "Almost there!")
            }
        }
        phraseCursor = (phraseCursor + 1) % list.size
        return list[phraseCursor]
    }
}
