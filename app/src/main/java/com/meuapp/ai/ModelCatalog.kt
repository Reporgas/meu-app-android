package com.meuapp.ai

/**
 * Catalog of every AI model Synapse v2 can talk to.
 *
 * `id` is the exact model id sent to the provider API:
 * - Gemini ids go to generativelanguage.googleapis.com.
 * - OpenRouter ids use the "vendor/model" slug from openrouter.ai/models
 *   (free models end in ":free").
 *
 * If a provider ever renames a model, change the id here only — the rest
 * of the app only uses [AiModel.id] and [AiModel.displayName].
 */
enum class ModelTier { FREE, PAID }

enum class ModelStrength { CODE, CHAT, FAST }

data class AiModel(
    /** Exact id sent to the API. */
    val id: String,
    val displayName: String,
    /** "gemini" or "openrouter" — must match an AiProvider.id. */
    val providerId: String,
    val providerName: String,
    val description: String,
    val tier: ModelTier,
    val bestFor: ModelStrength
)

object ModelCatalog {

    const val PROVIDER_GEMINI = "gemini"
    const val PROVIDER_OPENROUTER = "openrouter"

    /** Shown in the model picker as "Automático". */
    const val SELECTION_AUTO = "auto"

    val all: List<AiModel> = listOf(
        // ---- Direct Gemini (key from Google AI Studio, free tier available) ----
        AiModel(
            id = "gemini-4-neon",
            displayName = "Gemini 4 Neon",
            providerId = PROVIDER_GEMINI,
            providerName = "Gemini",
            description = "O melhor do Google: raciocínio pesado e código.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "gemini-4-hydrogen",
            displayName = "Gemini 4 Hydrogen",
            providerId = PROVIDER_GEMINI,
            providerName = "Gemini",
            description = "Rápido e leve, para perguntas do dia a dia.",
            tier = ModelTier.FREE,
            bestFor = ModelStrength.FAST
        ),
        AiModel(
            id = "gemini-3.8-flash",
            displayName = "Gemini 3.8 Flash",
            providerId = PROVIDER_GEMINI,
            providerName = "Gemini",
            description = "Equilíbrio entre velocidade e qualidade.",
            tier = ModelTier.FREE,
            bestFor = ModelStrength.CHAT
        ),
        // ---- OpenRouter: Claude (best for code) ----
        AiModel(
            id = "anthropic/claude-fable-5.2",
            displayName = "Claude Fable 5.2",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "O melhor para programar: projetos grandes, vários arquivos.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "anthropic/claude-opus-5.5",
            displayName = "Claude Opus 5.5",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Trabalho longo com agente, muito confiável.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "anthropic/claude-sonnet-5.5",
            displayName = "Claude Sonnet 5.5",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Bom para quase tudo, com custo menor que o Fable.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CHAT
        ),
        // ---- OpenRouter: GPT (OpenAI) ----
        AiModel(
            id = "openai/gpt-6.2-astra",
            displayName = "GPT-6.2 Astra",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "O mais forte da OpenAI para tarefas longas e difíceis.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "openai/gpt-6.2-sol",
            displayName = "GPT-6.2 Sol",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Quase o resultado do Astra por uma fração do preço.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        // ---- OpenRouter: free models (no card needed on a free account) ----
        AiModel(
            id = "deepseek/deepseek-chat:free",
            displayName = "DeepSeek (Grátis)",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Grátis, muito bom para código.",
            tier = ModelTier.FREE,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "moonshotai/kimi-k3.1",
            displayName = "Kimi K3.1",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Modelo aberto, bom e barato para código.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "z-ai/glm-5.4",
            displayName = "GLM-5.4",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Modelo aberto, alternativa rápida para código.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "x-ai/grok-4.7",
            displayName = "Grok 4.7",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Alternativa da xAI, com busca na web.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CHAT
        ),
        // ---- OpenRouter fallback: Neon without a Gemini key ----
        AiModel(
            id = "google/gemini-4-neon",
            displayName = "Gemini 4 Neon (via OpenRouter)",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "O Neon, usando só a chave do OpenRouter.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        )
    )

    fun byId(id: String): AiModel? = all.firstOrNull { it.id == id }

    /** Models for the picker chips on the chat screen (auto + shortcuts). */
    val pickerChips: List<Pair<String, String>> = listOf(
        SELECTION_AUTO to "Automático",
        "gemini-4-neon" to "Neon",
        "anthropic/claude-fable-5.2" to "Claude Fable",
        "openai/gpt-6.2-sol" to "GPT Sol",
        "deepseek/deepseek-chat:free" to "DeepSeek (Grátis)",
        "gemini-4-hydrogen" to "Rápido"
    )

    fun tierLabel(model: AiModel): String =
        if (model.tier == ModelTier.FREE) "Grátis" else "Pago (créditos OpenRouter)"
}
