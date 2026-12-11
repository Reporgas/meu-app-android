package com.meuapp.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Local on-phone memory, first and foremost.
 *
 * Conversations and saved facts live in a single JSON file inside the app's
 * private storage. Nothing here is uploaded anywhere. The optional Neon
 * database URL (kept in SettingsStore) is only a future sync target and is
 * empty by default; this store never talks to the network.
 */
data class ChatMessage(
    val role: String,
    val text: String,
    val time: Long = System.currentTimeMillis(),
    /** Display name of the AI model that wrote this reply ("" for user messages). */
    val model: String = "",
    /** Names of the skills auto-activated for this reply (" • "-joined, "" when none). */
    val skills: String = "",
    /** True when this is an error reply (quota, invalid key, ...): the UI renders it as an error card, not a plain bubble. */
    val isError: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("role", role)
        put("text", text)
        put("time", time)
        put("model", model)
        put("skills", skills)
        put("isError", isError)
    }

    companion object {
        fun fromJson(obj: JSONObject): ChatMessage = ChatMessage(
            role = obj.optString("role", "synapse"),
            text = obj.optString("text", ""),
            time = obj.optLong("time", 0L),
            model = obj.optString("model", ""),
            skills = obj.optString("skills", ""),
            isError = obj.optBoolean("isError", false)
        )
    }
}

class MemoryStore(context: Context) {

    private val file = File(context.filesDir, "synapse_memory.json")
    private val lock = Any()

    var messages: MutableList<ChatMessage> = mutableListOf()
        private set
    var facts: MutableList<String> = mutableListOf()
        private set

    fun load() {
        synchronized(lock) {
            if (!file.exists()) return
            try {
                val root = JSONObject(file.readText())
                val msgs = root.optJSONArray("messages") ?: JSONArray()
                messages = (0 until msgs.length()).map { ChatMessage.fromJson(msgs.getJSONObject(it)) }.toMutableList()
                val f = root.optJSONArray("facts") ?: JSONArray()
                facts = (0 until f.length()).map { f.getString(it) }.toMutableList()
            } catch (_: Exception) {
                // Corrupted local file: start fresh instead of crashing.
                messages = mutableListOf()
                facts = mutableListOf()
            }
        }
    }

    fun addMessage(message: ChatMessage) {
        synchronized(lock) {
            messages.add(message)
            // Keep the last 200 messages on the phone.
            if (messages.size > 200) messages = messages.takeLast(200).toMutableList()
            saveLocked()
        }
    }

    fun addFact(fact: String) {
        synchronized(lock) {
            val clean = fact.trim()
            if (clean.isNotEmpty() && !facts.contains(clean)) {
                facts.add(clean)
                saveLocked()
            }
        }
    }

    fun removeFact(fact: String) {
        synchronized(lock) {
            facts.remove(fact)
            saveLocked()
        }
    }

    /** Nova conversa (v1.7.0): apaga só as mensagens; fatos e ajustes ficam. */
    fun clearMessages() {
        synchronized(lock) {
            messages = mutableListOf()
            saveLocked()
        }
    }

    /**
     * Regenerar (v1.7.0): remove tudo depois da última mensagem do
     * usuário e devolve o texto dela, sem duplicá-la. Null se não
     * houver mensagem do usuário.
     */
    fun truncateAfterLastUser(): String? {
        synchronized(lock) {
            val idx = messages.indexOfLast { it.role == "user" }
            if (idx < 0) return null
            val text = messages[idx].text
            messages = messages.take(idx + 1).toMutableList()
            saveLocked()
            return text
        }
    }

    fun clearAll() {
        synchronized(lock) {
            messages = mutableListOf()
            facts = mutableListOf()
            saveLocked()
        }
    }

    private fun saveLocked() {
        try {
            val root = JSONObject().apply {
                put("messages", JSONArray(messages.map { it.toJson() }))
                put("facts", JSONArray(facts))
            }
            file.writeText(root.toString())
        } catch (_: Exception) {
            // Local storage failure must not crash the chat.
        }
    }
}
