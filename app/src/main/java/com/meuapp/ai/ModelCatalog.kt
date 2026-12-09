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
        // ---- Direct Gemini (key from Google AI Studio) ----
        // Neon and Hydrogen are PAID models (US$ 3/US$ 15 and US$ 1,50/US$ 7,50
        // per 1M tokens). A free AI Studio key has quota 0 for them: Google
        // answers 429 RESOURCE_EXHAUSTED. Only Flash has a free tier.
        AiModel(
            id = "gemini-4-neon",
            displayName = "Gemini 4 Neon",
            providerId = PROVIDER_GEMINI,
            providerName = "Gemini",
            description = "O melhor do Google para código. Pago: a chave grátis do AI Studio não cobre — precisa de créditos ou plano pago.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "gemini-4-hydrogen",
            displayName = "Gemini 4 Hydrogen",
            providerId = PROVIDER_GEMINI,
            providerName = "Gemini",
            description = "Rápido e leve. Pago (US$ 1,50 / US$ 7,50 por 1M de tokens): a chave grátis não cobre.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.FAST
        ),
        AiModel(
            id = "gemini-3.8-flash",
            displayName = "Gemini 3.8 Flash",
            providerId = PROVIDER_GEMINI,
            providerName = "Gemini",
            description = "Grátis com a chave do Google AI Studio. Rápido, para perguntas do dia a dia — é o padrão do modo Automático.",
            tier = ModelTier.FREE,
            bestFor = ModelStrength.FAST
        ),
        // ---- OpenRouter: Claude (best for code) ----
        AiModel(
            id = "anthropic/claude-fable-5.2",
            displayName = "Claude Fable 5.2",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "O melhor para programar: projetos grandes, vários arquivos. Pago: precisa de créditos no OpenRouter.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "anthropic/claude-opus-5.5",
            displayName = "Claude Opus 5.5",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Trabalho longo com agente, muito confiável. Pago: precisa de créditos no OpenRouter.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "anthropic/claude-sonnet-5.5",
            displayName = "Claude Sonnet 5.5",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Bom para quase tudo, com custo menor que o Fable. Pago: precisa de créditos no OpenRouter.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CHAT
        ),
        // ---- OpenRouter: GPT (OpenAI) ----
        AiModel(
            id = "openai/gpt-6.2-astra",
            displayName = "GPT-6.2 Astra",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "O mais forte da OpenAI para tarefas longas e difíceis. Pago: precisa de créditos no OpenRouter.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "openai/gpt-6.2-sol",
            displayName = "GPT-6.2 Sol",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Quase o resultado do Astra por uma fração do preço. Pago: precisa de créditos no OpenRouter.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        // ---- OpenRouter: free models (no card needed on a free account) ----
        // Slugs verified against the live catalog (GET openrouter.ai/api/v1/models,
        // pricing prompt 0 / completion 0). deepseek/deepseek-chat:free does NOT
        // exist in the catalog — it was a dead slug and has been removed.
        AiModel(
            id = "meta/muse-ember-1.1:free",
            displayName = "Muse Ember (Grátis)",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Grátis no OpenRouter, sem cartão. Bom para código e tarefas de agente — é o gratuito padrão do modo Automático.",
            tier = ModelTier.FREE,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "recursive/flint-v1.1:free",
            displayName = "Flint (Grátis)",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Grátis no OpenRouter, sem cartão. Bom para código e agentes.",
            tier = ModelTier.FREE,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "moonshotai/kimi-k3",
            displayName = "Kimi K3",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Modelo aberto, bom e barato para código. Pago: precisa de créditos no OpenRouter.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "z-ai/glm-5.4",
            displayName = "GLM-5.4",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Modelo aberto, alternativa rápida para código. Pago: precisa de créditos no OpenRouter.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "x-ai/grok-4.7",
            displayName = "Grok 4.7",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Alternativa da xAI, com busca na web. Pago: precisa de créditos no OpenRouter.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CHAT
        ),
        // ---- OpenRouter fallback: Neon without a Gemini key ----
        AiModel(
            id = "google/gemini-4-neon",
            displayName = "Gemini 4 Neon (via OpenRouter)",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "O Neon, usando só a chave do OpenRouter. Pago: precisa de créditos no OpenRouter.",
            tier = ModelTier.PAID,
            bestFor = ModelStrength.CODE
        )
    )

    fun byId(id: String): AiModel? = all.firstOrNull { it.id == id }

    /** Models for the picker chips on the chat screen (auto + shortcuts). */
    val pickerChips: List<Pair<String, String>> = listOf(
        SELECTION_AUTO to "Automático",
        "gemini-4-neon" to "Neon • Pago",
        "anthropic/claude-fable-5.2" to "Claude Fable • Pago",
        "openai/gpt-6.2-sol" to "GPT Sol • Pago",
        "meta/muse-ember-1.1:free" to "Muse Ember • Grátis",
        "gemini-3.8-flash" to "Flash • Grátis"
    )

    fun tierLabel(model: AiModel): String = when {
        model.tier == ModelTier.FREE -> "Grátis"
        model.providerId == PROVIDER_GEMINI -> "Pago (plano Google)"
        else -> "Pago (créditos OpenRouter)"
    }
}
