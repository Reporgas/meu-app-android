package com.meuapp.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Conteúdo do backup (antes de criptografar): chaves e ajustes, memória,
 * histórico de conversas, lembretes agendados e skills personalizadas.
 *
 * Hoje as skills são embutidas no app (assets, somente leitura), então
 * [customSkills] vai vazia — o campo já existe para a fase de skills
 * personalizadas não precisar mudar o formato do backup.
 *
 * Este JSON nunca é gravado em claro: ele só existe em memória e dentro
 * do arquivo criptografado por [BackupCrypto].
 */
data class CustomSkillBackup(
    val slug: String,
    val name: String,
    val body: String
)

data class BackupSnapshot(
    val exportedAt: Long,
    val appVersion: String,
    val settings: SettingsSnapshot,
    val conversations: List<Conversation>,
    val activeConversationId: String,
    val facts: List<String>,
    val scheduledItems: List<ReminderStore.ScheduledItem>,
    val customSkills: List<CustomSkillBackup>
) {
    val messageCount: Int get() = conversations.sumOf { it.messages.size }
    val keyCount: Int
        get() = listOf(
            settings.geminiApiKey,
            settings.openRouterApiKey,
            settings.nvidiaApiKey
        ).count { it.isNotBlank() }

    fun toJson(): JSONObject = JSONObject().apply {
        put("schemaVersion", SCHEMA_VERSION)
        put("exportedAt", exportedAt)
        put("appVersion", appVersion)
        put("settings", JSONObject().apply {
            put("geminiApiKey", settings.geminiApiKey)
            put("openRouterApiKey", settings.openRouterApiKey)
            put("nvidiaApiKey", settings.nvidiaApiKey)
            put("neonDatabaseUrl", settings.neonDatabaseUrl)
            put("realMode", settings.realMode)
            put("autoSkills", settings.autoSkills)
            put("darkTheme", settings.darkTheme)
        })
        put("conversations", JSONArray(conversations.map { it.toJson() }))
        put("activeConversationId", activeConversationId)
        put("facts", JSONArray(facts))
        put("scheduledItems", JSONArray(scheduledItems.map { item ->
            JSONObject().apply {
                put("type", item.type)
                put("text", item.text)
                put("timeText", item.timeText)
                put("triggerAt", item.triggerAt)
                put("requestCode", item.requestCode)
            }
        }))
        put("customSkills", JSONArray(customSkills.map { skill ->
            JSONObject().apply {
                put("slug", skill.slug)
                put("name", skill.name)
                put("body", skill.body)
            }
        }))
    }

    companion object {
        const val SCHEMA_VERSION = 1

        /** Devolve null se o conteúdo não for um backup válido desta versão. */
        fun fromJson(root: JSONObject): BackupSnapshot? {
            return try {
                if (root.optInt("schemaVersion", -1) != SCHEMA_VERSION) return null
                val s = root.optJSONObject("settings") ?: JSONObject()
                val settings = SettingsSnapshot(
                    geminiApiKey = s.optString("geminiApiKey"),
                    openRouterApiKey = s.optString("openRouterApiKey"),
                    nvidiaApiKey = s.optString("nvidiaApiKey"),
                    neonDatabaseUrl = s.optString("neonDatabaseUrl"),
                    realMode = s.optBoolean("realMode", true),
                    autoSkills = s.optBoolean("autoSkills", true),
                    darkTheme = s.optBoolean("darkTheme", true)
                )
                val conversationsJson = root.optJSONArray("conversations") ?: JSONArray()
                val conversations = (0 until conversationsJson.length())
                    .map { Conversation.fromJson(conversationsJson.getJSONObject(it)) }
                    .ifEmpty { listOf(Conversation()) }
                val activeId = root.optString("activeConversationId")
                    .takeIf { id -> conversations.any { it.id == id } }
                    ?: conversations.maxByOrNull { it.updatedAt }!!.id
                val factsJson = root.optJSONArray("facts") ?: JSONArray()
                val facts = (0 until factsJson.length()).map { factsJson.getString(it) }
                val itemsJson = root.optJSONArray("scheduledItems") ?: JSONArray()
                val items = (0 until itemsJson.length()).mapNotNull { i ->
                    val obj = itemsJson.optJSONObject(i) ?: return@mapNotNull null
                    ReminderStore.ScheduledItem(
                        type = obj.optString("type"),
                        text = obj.optString("text"),
                        timeText = obj.optString("timeText"),
                        triggerAt = obj.optLong("triggerAt"),
                        requestCode = obj.optInt("requestCode")
                    ).takeIf { it.type.isNotEmpty() && it.triggerAt > 0 }
                }
                val skillsJson = root.optJSONArray("customSkills") ?: JSONArray()
                val skills = (0 until skillsJson.length()).mapNotNull { i ->
                    val obj = skillsJson.optJSONObject(i) ?: return@mapNotNull null
                    CustomSkillBackup(
                        slug = obj.optString("slug"),
                        name = obj.optString("name"),
                        body = obj.optString("body")
                    ).takeIf { it.slug.isNotBlank() }
                }
                BackupSnapshot(
                    exportedAt = root.optLong("exportedAt"),
                    appVersion = root.optString("appVersion"),
                    settings = settings,
                    conversations = conversations,
                    activeConversationId = activeId,
                    facts = facts,
                    scheduledItems = items,
                    customSkills = skills
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}
