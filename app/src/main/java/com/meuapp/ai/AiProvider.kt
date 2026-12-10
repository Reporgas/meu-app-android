package com.meuapp.ai

import com.meuapp.data.ChatMessage

/**
 * One chat backend behind the Synapse chat screen.
 *
 * Implementations only talk to their own HTTP endpoint. The API key is
 * always supplied at call time from the encrypted settings on the phone —
 * it is never stored in this file or in any provider implementation.
 *
 * Returns Result.success(replyText) or Result.failure with an exception
 * whose message is already written in plain Portuguese for the user.
 */
interface AiProvider {
    /** Stable id used in the model catalog, e.g. "gemini" or "openrouter". */
    val id: String

    /** Name shown in the UI, e.g. "Gemini" or "OpenRouter". */
    val displayName: String

    /**
     * [extraSystem] is appended to the provider's system prompt for this
     * call only (tool schema, plan instruction, research instruction).
     * [onPartial] is called with the accumulated reply text as each
     * streaming chunk arrives (empty default: no streaming UI).
     */
    suspend fun chat(
        model: AiModel,
        messages: List<ChatMessage>,
        facts: List<String>,
        apiKey: String,
        extraSystem: String = "",
        onPartial: (String) -> Unit = {}
    ): Result<String>
}
