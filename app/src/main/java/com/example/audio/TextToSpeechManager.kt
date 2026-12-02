package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.model.AppLanguage
import java.util.Locale

class TextToSpeechManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var pendingText: String? = null
    private var pendingLocale: Locale = Locale.US

    private var pendingRate: Float = 1.0f

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                ready = status == TextToSpeech.SUCCESS
                if (ready) {
                    pendingText?.let { text ->
                        speakInternal(text, pendingLocale, pendingRate)
                        pendingText = null
                    }
                }
            }
        }
    }

    fun speak(
        text: String,
        language: AppLanguage,
        forceEnglish: Boolean = false,
        speechRate: Float = 0.95f
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val clampedRate = speechRate.coerceIn(0.6f, 1.6f)
        val locale = if (forceEnglish || language == AppLanguage.EN) {
            Locale.US
        } else {
            Locale.Builder().setLanguage("vi").setRegion("VN").build()
        }
        if (!ready) {
            pendingText = clean
            pendingLocale = locale
            pendingRate = clampedRate
            return
        }
        speakInternal(clean, locale, clampedRate)
    }

    private fun speakInternal(text: String, locale: Locale, speechRate: Float) {
        val engine = tts ?: return
        runCatching {
            val availability = engine.isLanguageAvailable(locale)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                engine.language = locale
            } else {
                engine.language = Locale.US
            }
            engine.setSpeechRate(speechRate)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bp_tts_${System.currentTimeMillis()}")
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
    }
}
