package com.meuapp.ai

import com.meuapp.web.WebUrl

/**
 * Decides which model answers, and explains in plain Portuguese when
 * nothing can answer yet.
 *
 * Automatic mode NEVER picks a paid model on its own: a free Google AI
 * Studio key has quota 0 for Neon and Hydrogen (Google answers 429), so
 * "Automático" only ever uses verified free models — Nemotron 3 Ultra
 * (NVIDIA NIM key, ~10.000 req/dia, or OpenRouter key, 50 req/dia),
 * Nemotron 3.5 Super VL, Gemini 3.8 Flash (Gemini key) or Muse Ember
 * (OpenRouter key). Paid models only answer when the user taps them in
 * the picker on purpose. Ultra is slower (~29 tok/s) than Super VL
 * (~106 tok/s), but it is the strongest free model for big code tasks,
 * so code goes to Ultra first; fast questions keep using Flash/Super VL.
 */
object AiRouter {

    private val codeKeywords = listOf(
        "código", "codigo", "criar app", "criar um app", "programa", "programar",
        "função", "funcao", "script", "roblox", "lua", "kotlin", "android",
        "bug", "erro", "corrigir", "implementar", "gerar", "aquário", "aquario",
        "jogo", "site", "html", "css", "app", "apk", "compilar", "classe",
        "variável", "variavel", "banco de dados", "api", "json"
    )

    private val fastQuestionWords = listOf(
        "que horas", "quanto", "onde", "qual", "quando", "quem", "como",
        "o que", "por que", "porque", "me lembra", "me lembre"
    )

    private val researchKeywords = listOf(
        "pesquise", "pesquisar", "compare", "comparar", "explique em detalhes",
        "explique detalhadamente", "o que é melhor", "qual é melhor",
        "qual o melhor", "diferença entre", "diferenca entre",
        "vantagens e desvantagens", "detalhadamente", "aprofund", "analise",
        "análise", "prós e contras", "pros e contras"
    )

    private val webKeywords = listOf(
        "pesquise na web", "busque", "buscar", "procure", "procurar",
        "notícia", "noticia", "notícias", "noticias",
        "quanto custa", "qual o preço", "preço de", "preço da",
        "abre o site", "abra o site", "abrir o site", "abre esse site",
        "esse link", "esse site", "essa página", "essa pagina",
        "resuma esse", "resuma o site", "resuma a página", "resuma a pagina",
        "o que diz", "o que tem nesse", "leia esse", "leia o site",
        "navegue", "navegar", "entra nesse site", "entre nesse site",
        "clica", "clique", "toque no botão"
    )

    /** True quando o pedido precisa da web (busca, ler página, abrir site, navegar). */
    fun isWebTask(text: String): Boolean {
        val lower = text.lowercase()
        if (WebUrl.containsUrl(text)) return true
        return webKeywords.any { lower.contains(it) }
    }

    /** True when the question needs depth — it deserves the research mode. */
    fun isResearchTask(text: String): Boolean {
        val lower = text.lowercase()
        return researchKeywords.any { lower.contains(it) }
    }

    /**
     * v1.7.0: modo pesquisa faz até 3 chamadas ao modelo, então só entra
     * quando o pedido é claramente profundo. "Analise isso" curto vai no
     * chat normal, rápido, em uma chamada só.
     */
    fun shouldUseResearchMode(text: String): Boolean {
        if (!isResearchTask(text)) return false
        val lower = text.lowercase()
        val strong = listOf("pesquise", "detalhadamente", "em detalhes", "compare", "comparar")
        return text.trim().length >= 90 || strong.any { lower.contains(it) }
    }

    private val multiStepKeywords = listOf(
        "criar app", "criar um app", "crie um app", "criar jogo",
        "criar um jogo", "crie um jogo", "crie um site", "criar um site",
        "vários passos", "varios passos", "passo a passo", "e depois",
        "monte um", "desenvolva um", "desenvolver um", "faça um app",
        "faca um app", "crie um programa"
    )

    /**
     * True when the request looks multi-step (create an app/game, several
     * steps, chained actions) — it deserves the plan → act → observe loop.
     * Plain local commands ("abre o X e depois...") are handled before
     * the AI branch, so they never reach here.
     */
    fun isMultiStepRequest(text: String): Boolean {
        val lower = text.lowercase()
        return multiStepKeywords.any { lower.contains(it) }
    }

    /** True when the request looks like code / app-generation work. */
    fun isCodeTask(text: String): Boolean {
        val lower = text.lowercase()
        return codeKeywords.any { lower.contains(it) }
    }

    /** True for short everyday questions that deserve the fastest model. */
    fun isFastTask(text: String): Boolean {
        val lower = text.trim().lowercase()
        return !isCodeTask(text) && lower.length <= 140 &&
            fastQuestionWords.any { lower.contains(it) }
    }

    /**
     * Picks a model for "Automático" mode. Only verified FREE models:
     * a free key has no quota for paid models, so picking one here would
     * 429 every automatic reply. Returns null when no key is configured
     * at all — the caller then shows [noKeyGuidance] instead of calling
     * any provider.
     */
    fun chooseAuto(
        text: String,
        hasGeminiKey: Boolean,
        hasOpenRouterKey: Boolean,
        hasNvidiaKey: Boolean = false
    ): AiModel? {
        // Code work: Nemotron 3 Ultra first — the strongest free coding
        // model (1M context). NVIDIA NIM first (limit ~10.000 req/dia),
        // then the same model via OpenRouter (limit 50 req/dia), then
        // Nemotron 3.5 Super VL (fast fallback), then Muse Ember, then
        // Gemini Flash when there is only a Gemini key.
        if (isCodeTask(text)) return when {
            hasNvidiaKey -> ModelCatalog.byId("nvidia/nemotron-3-ultra-550b-a55b")
            hasOpenRouterKey -> ModelCatalog.byId("nvidia/nemotron-3-ultra-550b-a55b:free")
            hasGeminiKey -> ModelCatalog.byId("gemini-3.8-flash")
            else -> null
        }
        // Web, fast questions and general chat: Gemini Flash first, then
        // Nemotron via OpenRouter, then Muse Ember.
        return when {
            hasGeminiKey -> ModelCatalog.byId("gemini-3.8-flash")
            hasNvidiaKey -> ModelCatalog.byId("nvidia/nemotron-3.5-super-vl-120b-a12b")
            hasOpenRouterKey -> ModelCatalog.byId("nvidia/nemotron-3.5-super-vl:free")
            else -> null
        }
    }

    /** Which key a manually picked model needs, or null when it needs none. */
    fun keyNeededFor(model: AiModel): String? = when (model.providerId) {
        ModelCatalog.PROVIDER_GEMINI -> "gemini"
        ModelCatalog.PROVIDER_OPENROUTER -> "openrouter"
        ModelCatalog.PROVIDER_NVIDIA -> "nvidia"
        else -> null
    }

    /** Shown when the user picked a model whose key is not configured. */
    fun missingKeyMessage(model: AiModel): String = when (model.providerId) {
        ModelCatalog.PROVIDER_GEMINI -> "O ${model.displayName} precisa da chave do Gemini. " +
            "Pegue uma grátis em Google AI Studio (aistudio.google.com) e cole em Ajustes."
        ModelCatalog.PROVIDER_NVIDIA -> "O ${model.displayName} é grátis, mas precisa da chave da NVIDIA. " +
            "Crie uma conta grátis em build.nvidia.com (sem cartão), gere a chave (começa com \"nvapi-\") e cole em Ajustes. " +
            "Sem a chave, use o mesmo Nemotron via OpenRouter, com a chave do OpenRouter."
        ModelCatalog.PROVIDER_OPENROUTER -> if (model.tier == ModelTier.FREE) {
            "O ${model.displayName} é grátis, mas precisa da chave do OpenRouter. " +
                "Crie uma conta grátis em openrouter.ai (sem cartão para os modelos grátis), " +
                "copie a chave e cole em Ajustes."
        } else {
            "O ${model.displayName} precisa da chave do OpenRouter e de créditos na conta. " +
                "Crie a conta em openrouter.ai, cole a chave em Ajustes e, se quiser um modelo " +
                "sem pagar nada, escolha o Nemotron 3 Ultra (Grátis)."
        }
        else -> "Este modelo precisa de uma chave em Ajustes."
    }

    /** Shown when no key is configured at all. */
    const val noKeyGuidance: String =
        "Ainda não configurei nenhuma chave de IA, então não consigo responder como assistente de conversa. " +
            "Você tem três opções, e as chaves ficam só no seu celular:\n\n" +
            "• NVIDIA (grátis, melhor para código): pegue a chave em build.nvidia.com (sem cartão, começa com \"nvapi-\") e cole em Ajustes. " +
            "Libera o Nemotron 3 Ultra e o Nemotron 3.5 Super VL, com limite bem maior que o do OpenRouter.\n" +
            "• Gemini (grátis): pegue a chave em Google AI Studio (aistudio.google.com) e cole em Ajustes. " +
            "Libera o Gemini 3.8 Flash, que é grátis. Neon e Hydrogen são pagos e não funcionam com a chave grátis.\n" +
            "• OpenRouter (grátis para começar): crie uma conta em openrouter.ai, copie a chave e cole em Ajustes. " +
            "Uma só chave libera Claude, GPT, Nemotron, Muse Ember e mais — os modelos grátis, como o Nemotron 3.5 Super VL, não precisam de cartão.\n\n" +
            "Enquanto isso, posso abrir apps e executar ações: tente \"abre o WhatsApp\" ou abra o menu de 3 riscos e toque em Apps."

    /**
     * Providers already write specific Portuguese errors (quota, invalid
     * key, model not found, with the provider's own detail). Pass them
     * through untouched — never replace them with a generic
     * "verifique a chave", which hides the real reason.
     */
    fun friendlyError(model: AiModel, error: Throwable): String {
        val raw = error.message.orEmpty().trim()
        if (raw.isNotBlank()) return raw
        return "Não consegui falar com o ${model.displayName} agora. " +
            "Tente de novo ou escolha outro modelo."
    }
}
