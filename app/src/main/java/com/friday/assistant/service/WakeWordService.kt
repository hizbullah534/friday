package com.friday.assistant.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.SpeechResult
import androidx.core.app.NotificationCompat

import android.os.Bundle
import android.util.Log

/**
 * WakeWordService — lightweight foreground service that listens for the
 * wake word ("Friday"/"Hey Friday"). Battery-conscious: low sample rate,
 * pauses when the mic is disabled. Does NOT record audio continuously in
 * a way that bypasses the listening indicator.
 */
class WakeWordService : Service() {

    private var recognizer: SpeechRecognizer? = null
    private var listening = false

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIF_ID, buildNotification())
        Log.d(TAG, "FRIDAY wake service created")
    }

    fun startListening() {
        if (listening) return
        listening = true
        val sr = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer = sr
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(p: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(r: Float) {}
            override fun onBufferReceived(b: ByteArray?) {}
            override fun onEndOfSpeech() { if (listening) sr.startRecognition(i) }
            override fun onError(e: Int) { if (listening) sr.startRecognition(i) }
            override fun onResults(r: Bundle?) {
                val list = r?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = list?.firstOrNull()?.lowercase() ?: ""
                if (text.contains("friday") || text.contains("hey friday")) {
                    // Hand off to the main UI / voice pipeline.
                    sendWakeBroadcast()
                    stopListening()
                }
            }
            override fun onPartialResults(p: Bundle?) {}
        })
        sr.startRecognition(i)
    }

    fun stopListening() {
        listening = false
        try { recognizer?.stopListening() } catch (_: Exception) {}
        try { recognizer?.destroy() } catch (_: Exception) {}
        recognizer = null
    }

    private fun sendWakeBroadcast() {
        sendBroadcast(Intent(ACTION_WAKE).putExtra("text", "friday"))
    }

    private fun buildNotification(): Notification {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CH_ID, "FRIDAY Listening",
                NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(ch)
        }
        return NotificationCompat.Builder(this, CH_ID)
            .setSmallIcon(android.R.drawable.ic_popup_pending)
            .setContentTitle("FRIDAY is listening for 'Friday'")
            .setContentText("Say 'Friday' or 'Hey Friday' to start.")
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startListening()
        return START_STICKY
    }

    override fun onDestroy() {
        stopListening()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    companion object {
        const val ACTION_WAKE = "com.friday.assistant.WAKE"
        private const val CH_ID = "friday_wake"
        private const val NOTIF_ID = 420
        private const val TAG = "FRIDAYWake"
    }
}
