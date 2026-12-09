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
    /** NVIDIA NIM — free hosted endpoints at integrate.api.nvidia.com/v1. */
    const val PROVIDER_NVIDIA = "nvidia"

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
        // Nemotron 3.5 Super VL and Nemotron 3 Ultra: both verified free on
        // 2026-12-09 (20/20 answered in a Nov 2026 free-model benchmark, 1M
        // context). Super VL is fast (~106 tok/s) and multimodal; Ultra is
        // slower (~29 tok/s) but the strongest free reasoning/coding model.
        AiModel(
            id = "nvidia/nemotron-3.5-super-vl:free",
            displayName = "Nemotron 3.5 Super VL (Grátis)",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Grátis no OpenRouter, sem cartão. 1M de contexto, rápido, bom para código (Kotlin/Luau) — fallback rápido do Ultra no modo Automático. Limite grátis: 50 requisições/dia.",
            tier = ModelTier.FREE,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "nvidia/nemotron-3-ultra-550b-a55b:free",
            displayName = "Nemotron 3 Ultra (Grátis)",
            providerId = PROVIDER_OPENROUTER,
            providerName = "OpenRouter",
            description = "Grátis no OpenRouter, sem cartão. 1M de contexto, 550B de parâmetros — o gratuito mais forte para raciocínio e código longo, mais lento que o Super VL. É o padrão do modo Automático para código. Limite grátis: 50 requisições/dia.",
            tier = ModelTier.FREE,
            bestFor = ModelStrength.CODE
        ),
        // ---- NVIDIA NIM direct (free hosted endpoints, no card) ----
        // Same models, called straight at integrate.api.nvidia.com/v1 with a
        // free nvapi- key from build.nvidia.com. NIM model ids have no ":free"
        // suffix: nvidia/nemotron-3.5-super-vl-120b-a12b and
        // nvidia/nemotron-3-ultra-550b-a55b (verified 2026-11-26, ~40 req/min,
        // ~10.000 req/dia). Much more generous than OpenRouter's 50/day, so
        // the router prefers NIM when its key is set.
        AiModel(
            id = "nvidia/nemotron-3.5-super-vl-120b-a12b",
            displayName = "Nemotron 3.5 Super VL via NVIDIA (Grátis)",
            providerId = PROVIDER_NVIDIA,
            providerName = "NVIDIA NIM",
            description = "Grátis direto na NVIDIA (build.nvidia.com, sem cartão). 1M de contexto, rápido, para código — fallback rápido do Ultra quando tiver a chave NVIDIA, o limite é bem maior que o do OpenRouter.",
            tier = ModelTier.FREE,
            bestFor = ModelStrength.CODE
        ),
        AiModel(
            id = "nvidia/nemotron-3-ultra-550b-a55b",
            displayName = "Nemotron 3 Ultra via NVIDIA (Grátis)",
            providerId = PROVIDER_NVIDIA,
            providerName = "NVIDIA NIM",
            description = "Grátis direto na NVIDIA (build.nvidia.com, sem cartão). 1M de contexto, o gratuito mais forte para código longo e raciocínio, mais lento que o Super VL. É o padrão do modo Automático para código.",
            tier = ModelTier.FREE,
            bestFor = ModelStrength.CODE
        ),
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
        "nvidia/nemotron-3-ultra-550b-a55b:free" to "Nemotron Ultra • Grátis",
        "nvidia/nemotron-3.5-super-vl:free" to "Nemotron 3.5 • Grátis",
        "gemini-4-neon" to "Neon • Pago",
        "anthropic/claude-fable-5.2" to "Claude Fable • Pago",
        "openai/gpt-6.2-sol" to "GPT Sol • Pago",
        "meta/muse-ember-1.1:free" to "Muse Ember • Grátis",
        "gemini-3.8-flash" to "Flash • Grátis"
    )

    fun tierLabel(model: AiModel): String = when {
        model.tier == ModelTier.FREE -> "Grátis"
        model.providerId == PROVIDER_GEMINI -> "Pago (plano Google)"
        model.providerId == PROVIDER_NVIDIA -> "Pago (créditos NVIDIA)"
        else -> "Pago (créditos OpenRouter)"
    }
}
