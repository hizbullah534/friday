package com.friday.assistant.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.friday.assistant.R
import com.friday.assistant.core.ConversationManager
import com.friday.assistant.core.GeminiEngine
import com.friday.assistant.core.PermissionManager
import com.friday.assistant.core.ToolExecutionManager
import com.friday.assistant.voice.TTSManager
import com.friday.assistant.voice.VoiceRecognitionManager
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {

    private val scope = CoroutineScope(Dispatchers.Main)
    private lateinit var conversation: ConversationManager
    private lateinit var toolExecutor: ToolExecutionManager
    private lateinit var tts: TTSManager
    private lateinit var voice: VoiceRecognitionManager
    private lateinit var logView: TextView
    private lateinit var inputBox: EditText
    private lateinit var micButton: Button
    private lateinit var stopButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        conversation = ConversationManager()
        toolExecutor = ToolExecutionManager(this)
        tts = TTSManager(this)
        voice = VoiceRecognitionManager(this)
        logView = findViewById(R.id.logView)
        inputBox = findViewById(R.id.inputBox)
        micButton = findViewById(R.id.micButton)
        stopButton = findViewById(R.id.stopButton)

        val sendButton = findViewById<Button>(R.id.sendButton)
        sendButton.setOnClickListener { sendText() }
        micButton.setOnClickListener { startListening() }
        stopButton.setOnClickListener { stopListening() }

        val configButton = findViewById<Button>(R.id.configButton)
        configButton.setOnClickListener {
            startActivity(Intent(this, ApiConfigActivity::class.java))
        }

        appendLine("FRIDAY প্রস্তুত। বলুন, কী সাহায্য করব?")
        appendLine("(Settings → API Key এ গুগল API key সেট করুন।)")
    }

    private fun sendText() {
        val text = inputBox.text.toString().trim()
        if (text.isEmpty()) return
        inputBox.setText("")
        appendLine("আপনি: $text")
        conversation.addUser(text)
        appendLine("FRIDAY ভাবছে…")
        scope.launch {
            val key = PermissionManager.getApiKey(this@MainActivity) ?: ""
            val result = withContext(Dispatchers.IO) {
                GeminiEngine.ask(
                    userKey = key,
                    messages = conversation.messages()
                )
            }
            val tool = result.toolCall
            when {
                tool != null -> {
                    val exec = toolExecutor.execute(tool, text)
                    appendLine("→ ক্রিয়াকর্ম: " + exec.message)
                    conversation.addModel(exec.message)
                    tts.speak(exec.message)
                }
                else -> {
                    appendLine("FRIDAY: " + result.text)
                    conversation.addModel(result.text)
                    tts.speak(result.text)
                }
            }
        }
    }

    private fun startListening() {
        voice.startListening { onResult ->
            runOnUiThread {
                inputBox.setText(onResult)
                sendText()
            }
        }
    }

    private fun stopListening() = voice.stop()

    private fun appendLine(msg: String) {
        logView.append(msg + "\n\n")
        logView.scrollTo(0, logView.bottom)
    }

    override fun onPause() {
        super.onPause()
        tts.stop()
        voice.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
