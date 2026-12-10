package com.meuapp.ai

import com.meuapp.data.ChatMessage

/**
 * Direct Gemini provider. Reuses [GeminiClient] (the v1 HTTP client) and
 * only adds the model choice: the model id from the catalog goes straight
 * into the generativelanguage.googleapis.com URL.
 */
class GeminiProvider : AiProvider {

    override val id: String = ModelCatalog.PROVIDER_GEMINI
    override val displayName: String = "Gemini"

    private val client = GeminiClient()

    override suspend fun chat(
        model: AiModel,
        messages: List<ChatMessage>,
        facts: List<String>,
        apiKey: String,
        extraSystem: String,
        onPartial: (String) -> Unit = {}
    ): Result<String> {
        val userText = messages.lastOrNull { it.role == "user" }?.text.orEmpty()
        val history = messages.dropLast(1)
        return client.generate(apiKey, history, userText, facts, model.id, extraSystem, onPartial)
    }
}
