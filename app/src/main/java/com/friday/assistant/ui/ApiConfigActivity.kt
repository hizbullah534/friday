package com.friday.assistant.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.friday.assistant.R
import com.friday.assistant.core.PermissionManager

/**
 * ApiConfigActivity — lets the user paste their Google AI Studio key.
 * The key is stored in the app's private preference store only.
 */
class ApiConfigActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_api_config)

        val keyInput = findViewById<EditText>(R.id.apiKeyInput)
        val saveButton = findViewById<Button>(R.id.saveButton)
        val status = findViewById<TextView>(R.id.statusView)

        keyInput.setText(PermissionManager.getApiKey(this) ?: "")
        status.text = if (PermissionManager.hasApiKey(this)) "Key already set." else "No key set yet."

        saveButton.setOnClickListener {
            val k = keyInput.text.toString().trim()
            if (k.isEmpty()) {
                Toast.makeText(this, "API key খালি — আগে key দিন", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            PermissionManager.saveApiKey(this, k)
            status.text = "Key saved locally (not shown in full)."
            Toast.makeText(this, "API key সেভ হয়েছে।", Toast.LENGTH_LONG).show()
        }
    }
}
