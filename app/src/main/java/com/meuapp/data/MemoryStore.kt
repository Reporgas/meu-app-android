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
 *
 * v1.7.1: histórico de conversas. O formato antigo (uma lista só em
 * "messages") é migrado para uma conversa sem perder mensagens nem
 * fatos. Ao salvar, "messages" continua espelhando a conversa ativa,
 * para uma versão anterior do app ainda conseguir ler o arquivo.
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

    var conversations: MutableList<Conversation> = mutableListOf(Conversation())
        private set
    var activeConversationId: String = conversations.first().id
        private set
    var facts: MutableList<String> = mutableListOf()
        private set

    /** Mensagens da conversa ativa. Quem lê continua igual à v1.7.0. */
    val messages: MutableList<ChatMessage>
        get() = synchronized(lock) { activeConversationLocked().messages }

    val activeConversation: Conversation
        get() = synchronized(lock) { activeConversationLocked() }

    fun conversationSummaries(): List<ConversationSummary> = synchronized(lock) {
        ConversationLogic.summaries(conversations)
    }

    fun searchConversations(query: String): List<ConversationSummary> = synchronized(lock) {
        conversations
            .filter { it.messages.isNotEmpty() && ConversationLogic.matches(it, query) }
            .sortedByDescending { it.updatedAt }
            .map { ConversationLogic.summaryOf(it) }
    }

    fun load() {
        synchronized(lock) {
            if (!file.exists()) return
            try {
                val root = JSONObject(file.readText())
                val f = root.optJSONArray("facts") ?: JSONArray()
                facts = (0 until f.length()).map { f.getString(it) }.toMutableList()

                val savedConversations = root.optJSONArray("conversations")
                if (savedConversations != null && savedConversations.length() > 0) {
                    conversations = (0 until savedConversations.length())
                        .map { Conversation.fromJson(savedConversations.getJSONObject(it)) }
                        .toMutableList()
                    val savedActive = root.optString("activeConversationId")
                    activeConversationId = conversations.firstOrNull { it.id == savedActive }?.id
                        ?: conversations.maxByOrNull { it.updatedAt }!!.id
                } else {
                    // Migração v1.7.0 -> v1.7.1: a lista única vira a
                    // primeira conversa do histórico, sem perder nada.
                    val msgs = root.optJSONArray("messages") ?: JSONArray()
                    val legacy = (0 until msgs.length())
                        .map { ChatMessage.fromJson(msgs.getJSONObject(it)) }
                        .toMutableList()
                    val migrated = Conversation(
                        title = ConversationLogic.titleFor(legacy),
                        createdAt = legacy.firstOrNull()?.time ?: System.currentTimeMillis(),
                        updatedAt = legacy.lastOrNull()?.time ?: System.currentTimeMillis(),
                        messages = legacy
                    )
                    conversations = mutableListOf(migrated)
                    activeConversationId = migrated.id
                    if (legacy.isNotEmpty()) saveLocked()
                }
            } catch (_: Exception) {
                // Corrupted local file: start fresh instead of crashing.
                conversations = mutableListOf(Conversation())
                activeConversationId = conversations.first().id
                facts = mutableListOf()
            }
        }
    }

    private fun activeConversationLocked(): Conversation {
        conversations.firstOrNull { it.id == activeConversationId }?.let { return it }
        val fallback = conversations.maxByOrNull { it.updatedAt } ?: Conversation().also {
            conversations.add(it)
        }
        activeConversationId = fallback.id
        return fallback
    }

    fun addMessage(message: ChatMessage) {
        synchronized(lock) {
            val conversation = activeConversationLocked()
            conversation.messages.add(message)
            // Keep the last 200 messages of this conversation on the phone.
            while (conversation.messages.size > 200) conversation.messages.removeAt(0)
            if (conversation.title == ConversationLogic.DEFAULT_TITLE) {
                conversation.title = ConversationLogic.titleFor(conversation.messages)
            }
            conversation.updatedAt = maxOf(conversation.updatedAt, message.time)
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

    /**
     * Nova conversa (v1.7.1): a anterior fica no histórico. Se a ativa
     * ainda está vazia, reaproveita ela para não encher o drawer de
     * conversas vazias.
     */
    fun startNewConversation(): Conversation = synchronized(lock) {
        val active = activeConversationLocked()
        if (active.messages.isEmpty()) {
            active
        } else {
            val fresh = Conversation()
            conversations.add(fresh)
            activeConversationId = fresh.id
            saveLocked()
            fresh
        }
    }

    /** Compatibilidade: antes apagava as mensagens; agora abre conversa nova. */
    fun clearMessages() {
        startNewConversation()
    }

    fun openConversation(id: String): Boolean = synchronized(lock) {
        val target = conversations.firstOrNull { it.id == id } ?: return false
        activeConversationId = target.id
        saveLocked()
        true
    }

    fun deleteConversation(id: String): Boolean = synchronized(lock) {
        val removed = conversations.removeAll { it.id == id }
        if (!removed) return false
        if (conversations.isEmpty()) conversations.add(Conversation())
        if (activeConversationId == id) {
            activeConversationId = conversations
                .filter { it.messages.isNotEmpty() }
                .maxByOrNull { it.updatedAt }?.id
                ?: conversations.first().id
        }
        saveLocked()
        true
    }

    fun renameConversation(id: String, title: String): Boolean = synchronized(lock) {
        val clean = title.replace(Regex("\\s+"), " ").trim().take(80)
        if (clean.isBlank()) return false
        val target = conversations.firstOrNull { it.id == id } ?: return false
        target.title = clean
        saveLocked()
        true
    }

    /** Texto completo de uma conversa para compartilhar como texto. */
    fun conversationText(id: String): String? = synchronized(lock) {
        val conversation = conversations.firstOrNull { it.id == id } ?: return null
        buildString {
            append(conversation.title).append("\n\n")
            for (message in conversation.messages) {
                append(if (message.role == "user") "Você: " else "Synapse: ")
                append(message.text).append("\n\n")
            }
        }.trim()
    }

    /**
     * Regenerar: remove tudo depois da última mensagem do usuário na
     * conversa ativa e devolve o texto dela, sem duplicá-la.
     */
    fun truncateAfterLastUser(): String? {
        synchronized(lock) {
            val conversation = activeConversationLocked()
            val idx = conversation.messages.indexOfLast { it.role == "user" }
            if (idx < 0) return null
            val text = conversation.messages[idx].text
            while (conversation.messages.size > idx + 1) {
                conversation.messages.removeAt(conversation.messages.lastIndex)
            }
            conversation.updatedAt = System.currentTimeMillis()
            saveLocked()
            return text
        }
    }

    /** Cópia profunda para o backup, sem expor as listas vivas. */
    fun backupConversations(): List<Conversation> = synchronized(lock) {
        conversations.map { conversation ->
            conversation.copy(messages = conversation.messages.toMutableList())
        }
    }

    fun backupActiveConversationId(): String = synchronized(lock) { activeConversationId }

    fun backupFacts(): List<String> = synchronized(lock) { facts.toList() }

    /** Restaura do backup. Só chamado depois da confirmação na tela. */
    fun restoreBackup(
        restoredConversations: List<Conversation>,
        restoredActiveId: String,
        restoredFacts: List<String>
    ) {
        synchronized(lock) {
            conversations = restoredConversations
                .map { it.copy(messages = it.messages.toMutableList()) }
                .toMutableList()
                .ifEmpty { mutableListOf(Conversation()) }
            activeConversationId = conversations.firstOrNull { it.id == restoredActiveId }?.id
                ?: conversations.maxByOrNull { it.updatedAt }!!.id
            facts = restoredFacts.toMutableList()
            saveLocked()
        }
    }

    fun clearAll() {
        synchronized(lock) {
            val fresh = Conversation()
            conversations = mutableListOf(fresh)
            activeConversationId = fresh.id
            facts = mutableListOf()
            saveLocked()
        }
    }

    private fun saveLocked() {
        try {
            val root = JSONObject().apply {
                put("conversations", JSONArray(conversations.map { it.toJson() }))
                put("activeConversationId", activeConversationId)
                // Espelho legado da conversa ativa para downgrade seguro.
                put("messages", JSONArray(activeConversationLocked().messages.map { it.toJson() }))
                put("facts", JSONArray(facts))
            }
            file.writeText(root.toString())
        } catch (_: Exception) {
            // Local storage failure must not crash the chat.
        }
    }
}
