package com.meuapp.ai

import com.meuapp.web.WebUrl

/**
 * Decides which model answers, and explains in plain Portuguese when
 * nothing can answer yet.
 *
 * Priority for code work is the model Gustavo already likes (Neon, direct
 * Gemini key) and then the best code model on OpenRouter (Claude Fable).
 * Free models are always the fallback so the chat keeps working when the
 * user has no paid credits.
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
     * Picks a model for "Automático" mode.
     * Returns null when no key is configured at all — the caller then shows
     * [noKeyGuidance] instead of calling any provider.
     */
    fun chooseAuto(text: String, hasGeminiKey: Boolean, hasOpenRouterKey: Boolean): AiModel? {
        val openRouter = { id: String -> ModelCatalog.byId(id) }
        return when {
            isCodeTask(text) -> when {
                hasGeminiKey -> ModelCatalog.byId("gemini-4-neon")
                hasOpenRouterKey -> openRouter("anthropic/claude-fable-5.2")
                else -> null
            }
            // Web: a ferramenta faz o trabalho pesado (buscar/ler a página),
            // então um modelo rápido e barato basta para responder com os resultados.
            isWebTask(text) -> when {
                hasGeminiKey -> ModelCatalog.byId("gemini-4-hydrogen")
                hasOpenRouterKey -> openRouter("deepseek/deepseek-chat:free")
                else -> null
            }
            isFastTask(text) -> when {
                hasGeminiKey -> ModelCatalog.byId("gemini-4-hydrogen")
                hasOpenRouterKey -> openRouter("deepseek/deepseek-chat:free")
                else -> null
            }
            else -> when {
                hasGeminiKey -> ModelCatalog.byId("gemini-4-neon")
                hasOpenRouterKey -> openRouter("anthropic/claude-sonnet-5.5")
                else -> null
            }
        }
    }

    /** Which key a manually picked model needs, or null when it needs none. */
    fun keyNeededFor(model: AiModel): String? = when (model.providerId) {
        ModelCatalog.PROVIDER_GEMINI -> "gemini"
        ModelCatalog.PROVIDER_OPENROUTER -> "openrouter"
        else -> null
    }

    /** Shown when the user picked a model whose key is not configured. */
    fun missingKeyMessage(model: AiModel): String = when (model.providerId) {
        ModelCatalog.PROVIDER_GEMINI -> "O ${model.displayName} precisa da chave do Gemini. " +
            "Pegue uma grátis em Google AI Studio (aistudio.google.com) e cole em Ajustes."
        ModelCatalog.PROVIDER_OPENROUTER -> if (model.tier == ModelTier.FREE) {
            "O ${model.displayName} é grátis, mas precisa da chave do OpenRouter. " +
                "Crie uma conta grátis em openrouter.ai (sem cartão para os modelos grátis), " +
                "copie a chave e cole em Ajustes."
        } else {
            "O ${model.displayName} precisa da chave do OpenRouter e de créditos na conta. " +
                "Crie a conta em openrouter.ai, cole a chave em Ajustes e, se quiser um modelo " +
                "sem pagar nada, escolha o DeepSeek (Grátis)."
        }
        else -> "Este modelo precisa de uma chave em Ajustes."
    }

    /** Shown when no key is configured at all. */
    const val noKeyGuidance: String =
        "Ainda não configurei nenhuma chave de IA, então não consigo responder como assistente de conversa. " +
            "Você tem duas opções, e as chaves ficam só no seu celular:\n\n" +
            "• Gemini (grátis): pegue a chave em Google AI Studio (aistudio.google.com) e cole em Ajustes. " +
            "Libera o Gemini 4 Neon e o Hydrogen.\n" +
            "• OpenRouter (grátis para começar): crie uma conta em openrouter.ai, copie a chave e cole em Ajustes. " +
            "Uma só chave libera Claude, GPT, DeepSeek e mais — os modelos grátis, como o DeepSeek, não precisam de cartão.\n\n" +
            "Enquanto isso, posso abrir apps e executar ações: tente \"abre o WhatsApp\" ou veja a aba Apps."

    /** Turns a provider failure into plain Portuguese with a next step. */
    fun friendlyError(model: AiModel, error: Throwable): String {
        val raw = error.message.orEmpty()
        return when {
            "401" in raw || "inválida" in raw -> raw
            "402" in raw || "créditos" in raw -> raw
            "429" in raw || "Limite" in raw -> raw
            "sem conexão" in raw -> raw
            model.providerId == ModelCatalog.PROVIDER_GEMINI && "código" in raw ->
                "O Gemini respondeu com erro. Confira a chave em Ajustes. " +
                    "Se a chave estiver certa, tente o modo Automático com outro modelo."
            else -> "Não consegui falar com o ${model.displayName} agora. " +
                "Confira a chave em Ajustes, a internet, ou tente outro modelo (o DeepSeek grátis é uma boa alternativa)."
        }
    }
}
