package com.friday.assistant.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

/**
 * VoiceRecognitionManager — Bengali + English + mixed recognition.
 * Uses Android SpeechRecognizer. Falls back gracefully when a language is
 * not supported on-device.
 */
class VoiceRecognitionManager(private val context: Context) {

    private var recognizer: SpeechRecognizer? = null
    private var listener: ((String) -> Unit)? = null
    @Volatile var active = false; private set

    private var language: String = "bn-BD" // Bengali by default

    fun setLanguage(code: String) { language = code }

    fun startListening(onResult: (String) -> Unit) {
        listener = onResult
        active = true
        val sr = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = sr
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        sr.setRecognitionListener(object :
            android.speech.RecognitionListener {
            override fun onPartialResults(results: Bundle?) {}
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                active = false
                try { sr.cancel() } catch (_: Exception) {}
            }
            override fun onError(error: Int) {
                active = false
                listener?.invoke("(শোনা যায়নি — আবার চেষ্টা করুন।)")
            }
            override fun onResults(results: Bundle?) {
                active = false
                val list = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION) ?: return
                if (list.isNotEmpty()) listener?.invoke(list[0])
            }
        })
        sr.startRecognition(intent)
    }

    fun stop() {
        active = false
        try { recognizer?.stopListening() } catch (_: Exception) {}
    }

    fun release() {
        try { recognizer?.destroy() } catch (_: Exception) {}
        recognizer = null
    }
}
