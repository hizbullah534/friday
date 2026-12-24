package com.friday.assistant.core

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import java.util.concurrent.TimeUnit

/**
 * GeminiEngine — FRIDAY's brain.
 * Talks to Google Gemini via the Gemini API (Google AI Studio key).
 * Function-calling architecture: Gemini proposes a tool call, the Android app
 * validates and executes it. Arbitrary AI-generated shell commands are NEVER
 * executed automatically.
 */
object GeminiEngine {

    private val gson = Gson()
    private val http = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    // A currently-supported Gemini model. Not hardcoded to an old name.
    const val MODEL = "gemini-2.0-flash"
    private const val BASE = "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent"

    data class Reply(
        val text: String,
        val toolCall: ToolCall?
    )

    data class ToolCall(
        val tool: String,
        val args: Map<String, String>
    )

    /** Tools FRIDAY can perform. Gemini may request one of these by name. */
    private val toolSchema = mapOf(
        "openApp" to "Open an installed app by name (e.g. youtube, whatsapp, settings).",
        "openSettings" to "Open a settings screen (wifi, bluetooth, sound, display, battery...).",
        "screenshot" to "Capture the current screen (with user permission) for understanding/translation.",
        "translate" to "Translate text between languages.",
        "sendMessage" to "Send a message to a confirmed recipient via a messaging app.",
        "makeCall" to "Prepare a phone/VoIP call to a confirmed contact.",
        "endCall" to "End the active call.",
        "remember" to "Store a user-approved fact in local memory.",
        "recall" to "Recall a stored fact.",
        "askGeminiApp" to "Route a question to the installed Gemini app.",
        "home" to "Go to home screen.",
        "back" to "Press the back button."
    )

    private fun toolDeclarations(): List<JsonObject> = toolSchema.entries.map { (name, desc) ->
        val tool = JsonObject()
        val fn = JsonObject().apply {
            addProperty("name", name)
            addProperty("description", desc)
            val props = JsonObject()
            props.add("query", JsonObject().apply { addProperty("type", "string") })
            props.add("target", JsonObject().apply { addProperty("type", "string") })
            val schema = JsonObject()
            schema.add("type", "object")
            schema.add("properties", props)
            val schemaArr = JsonArray()
            schemaArr.add("query"); schemaArr.add("target")
            schema.add("required", schemaArr)
            add("parameters", schema)
        }
        tool.addProperty("type", "function")
        tool.add("function", fn)
        tool
    }

    /**
     * Send a message to Gemini and get a natural reply.
     * @param messages conversation history: list of "role:content" lines
     */
    suspend fun ask(
        userKey: String,
        messages: List<Pair<String, String>>,
        tools: Boolean = true
    ): Reply {
        if (userKey.isBlank()) {
            return Reply(
                "আগে গুগল AI স্টুডিও API key সেট করতে হবে। Settings → API Key থেকে দিন।",
                null
            )
        }

        val body = JsonObject()
        val contents = JsonArray()
        for ((role, text) in messages) {
            val part = JsonObject().apply { addProperty("text", text) }
            contents.add(
                JsonObject().apply {
                    addProperty("role", if (role == "user") "user" else "model")
                    val ps = JsonArray(); ps.add(part); add("parts", ps)
                }
            )
        }
        val sys = JsonObject().apply {
            addProperty(
                "text",
                "You are FRIDAY, a friendly, intelligent, respectful, natural " +
                        "personal Android assistant. Speak in simple, conversational " +
                        "Bengali when the user uses Bengali, English when the user uses English, " +
                        "and mixed when they mix. Never claim to be a real human or to have " +
                        "genuine human feelings. Keep answers concise and helpful."
            )
        }
        body.add("system_instruction", JsonObject().apply { add("parts", JsonArray().apply { add(sys) }) })
        body.add("contents", contents)
        if (tools) body.add("tools", JsonArray().apply { toolDeclarations().forEach { add(it) } })

        val mediaType = okhttp3.MediaType.parse("application/json; charset=utf-8")
        val reqBody = okhttp3.RequestBody.create(mediaType, body.toString())

        try {
            val request = okhttp3.Request.Builder()
                .url(BASE)
                .header("x-goog-api-key", userKey)
                .post(reqBody)
                .build()

            http.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return Reply("Gemini API error: " + resp.code, null)
                }
                val json = resp.body?.string() ?: ""
                val root = gson.fromJson(json, JsonObject::class.java)
                val candidates = root.getAsJsonArray("candidates")
                val candidate = if (candidates != null && candidates.size() > 0) candidates.get(0).asJsonObject else return Reply("", null)
                val contentObj = candidate.getAsJsonObject("content")
                val parts = if (contentObj != null) contentObj.getAsJsonArray("parts") else null

                val text = parts?.mapNotNull { it.asJsonObject.get("text")?.asString }
                    ?.joinToString(" ") ?: ""

                val toolCall = parts?.mapNotNull { p ->
                    val partObj = p.asJsonObject
                    val fc = partObj.get("functionCall") ?: return@mapNotNull null
                    val fcObj = fc.asJsonObject
                    val name = fcObj.get("name").asString
                    val argsObj = fcObj.getAsJsonObject("args") ?: return@mapNotNull null
                    val args = argsObj.entrySet().associate { (k, v) -> k to v.asString }
                    ToolCall(name, args)
                }?.firstOrNull()

                return Reply(text, toolCall)
            }
        } catch (e: Exception) {
            return Reply("Gemini-এর সাথে যোগাযোগ ব্যর্থ: " + e.message, null)
        }
    }
}
