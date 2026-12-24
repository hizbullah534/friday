package com.friday.assistant.core

/**
 * ConversationManager — keeps the rolling conversation history that feeds
 * Gemini, so FRIDAY can reference previous messages and follow-ups.
 */
class ConversationManager(private val maxTurns: Int = 12) {

    // role: "user" or "model"
    private val history = ArrayDeque<Pair<String, String>>()

    fun addUser(text: String) = history.addLast("user" to text.trim())
    fun addModel(text: String) = history.addLast("model" to text.trim())

    fun messages(): List<Pair<String, String>> {
        while (history.size > maxTurns) history.removeFirst()
        return history.toList()
    }

    fun reset() = history.clear()

    fun lastModelMessage(): String? = history.lastOrNull { it.first == "model" }?.second
}
