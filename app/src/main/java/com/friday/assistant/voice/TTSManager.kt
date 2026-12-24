package com.friday.assistant.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.TextToSpeech.OnUtteranceCompletedListener
import java.util.Locale
import java.util.UUID

/**
 * TTSManager — natural Bengali (and English) speech output.
 * Selects a Bengali-capable voice when available; falls back to English.
 */
class TTSManager(context: Context) {

    private val tts: TextToSpeech = TextToSpeech(context) { status ->
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale("bn", "BD"))
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.ENGLISH)
            }
        }
    }

    fun speak(text: String, onDone: (() -> Unit)? = null) {
        if (text.isBlank()) { onDone?.invoke(); return }
        val id = UUID.randomUUID().toString()
        tts.setOnUtteranceCompletedListener(object : OnUtteranceCompletedListener {
            override fun onUtteranceCompleted(utteranceId: String?) {
                if (utteranceId == id) onDone?.invoke()
            }
        })
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun stop() = tts.stop()

    fun release() { tts.stop(); tts.shutdown() }
}
