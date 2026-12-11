package com.meuapp.data

import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.UUID

/**
 * Uma conversa do histórico (v1.7.1). As mensagens continuam sendo
 * [ChatMessage]; a conversa só agrupa, dá título e data para o drawer.
 */
data class Conversation(
    val id: String = UUID.randomUUID().toString(),
    var title: String = ConversationLogic.DEFAULT_TITLE,
    val createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = createdAt,
    val messages: MutableList<ChatMessage> = mutableListOf()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
        put("messages", JSONArray(messages.map { it.toJson() }))
    }

    companion object {
        fun fromJson(obj: JSONObject): Conversation {
            val msgs = obj.optJSONArray("messages") ?: JSONArray()
            val messages = (0 until msgs.length())
                .map { ChatMessage.fromJson(msgs.getJSONObject(it)) }
                .toMutableList()
            val createdAt = obj.optLong("createdAt", messages.firstOrNull()?.time ?: System.currentTimeMillis())
            return Conversation(
                id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                title = obj.optString("title").ifBlank { ConversationLogic.titleFor(messages) },
                createdAt = createdAt,
                updatedAt = obj.optLong("updatedAt", messages.lastOrNull()?.time ?: createdAt),
                messages = messages
            )
        }
    }
}

/** Resumo leve para a lista do drawer, sem carregar a conversa inteira na UI. */
data class ConversationSummary(
    val id: String,
    val title: String,
    val updatedAt: Long,
    val messageCount: Int,
    val preview: String
)

/**
 * Lógica pura do histórico: título, busca e ordenação. Separada do
 * Android/JSON para poder testar na JVM.
 */
object ConversationLogic {
    const val DEFAULT_TITLE = "Nova conversa"

    fun titleFor(messages: List<ChatMessage>): String {
        val firstUser = messages.firstOrNull { it.role == "user" && it.text.isNotBlank() }
            ?: messages.firstOrNull { it.text.isNotBlank() }
            ?: return DEFAULT_TITLE
        val clean = firstUser.text
            .substringBefore("\n[Arquivo anexado:")
            .replace(Regex("[#>*`_~\\[\\]]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .trim('-', '•', ' ')
        if (clean.isBlank()) return DEFAULT_TITLE
        return if (clean.length <= 48) clean else clean.take(47).trimEnd() + "…"
    }

    fun summaryOf(conversation: Conversation): ConversationSummary = ConversationSummary(
        id = conversation.id,
        title = conversation.title.ifBlank { titleFor(conversation.messages) },
        updatedAt = conversation.updatedAt,
        messageCount = conversation.messages.size,
        preview = conversation.messages.lastOrNull()?.text
            ?.replace(Regex("\\s+"), " ")?.trim()?.take(90).orEmpty()
    )

    /** Histórico visível: só conversas com mensagem, mais recentes primeiro. */
    fun summaries(conversations: List<Conversation>): List<ConversationSummary> =
        conversations
            .filter { it.messages.isNotEmpty() }
            .sortedByDescending { it.updatedAt }
            .map { summaryOf(it) }

    fun matches(conversation: Conversation, query: String): Boolean {
        val needle = normalize(query)
        if (needle.isBlank()) return true
        if (normalize(conversation.title).contains(needle)) return true
        return conversation.messages.any { normalize(it.text).contains(needle) }
    }

    fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
}
