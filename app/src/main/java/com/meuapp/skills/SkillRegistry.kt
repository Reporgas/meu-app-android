package com.meuapp.skills

import android.content.res.AssetManager

/**
 * One curated skill from ~/workspace/synapse-skills/ (see MANIFEST.md there).
 *
 * The skill bodies live as Markdown in app/src/main/assets/skills/<slug>/SKILL.md
 * and are only loaded when the router fires them for a request — the catalog
 * below (name, description, category, trigger keywords) is the cheap part
 * the router scores against. Skill bodies are model instructions in English;
 * the agent always answers the user in Portuguese (pt-BR).
 *
 * `honest-feedback` ("Modo Real") is special: it is never router-selected.
 * Its core rules are always part of the base system prompt (see
 * [MODO_REAL_BLOCK]), controlled by a single "Modo Real" toggle in Settings.
 */
data class Skill(
    val slug: String,
    val name: String,
    val description: String,
    val category: String,
    /** Lowercase trigger keywords, Portuguese + English. */
    val keywords: List<String>,
    /** True only for honest-feedback: always on by default, never routed. */
    val isCore: Boolean = false,
    /** License restriction the app must respect ("" when none). */
    val licenseNote: String = ""
)

object SkillRegistry {

    const val SKILL_HONEST_FEEDBACK = "honest-feedback"

    /**
     * Short standing block of the Modo Real rules, always in the base
     * system prompt while the "Modo Real" toggle is on (default). This is a
     * compressed version of the honest-feedback skill — the full SKILL.md
     * is bundled in assets for reference, but this block is what the model
     * actually sees on every turn, so it stays short.
     */
    const val MODO_REAL_BLOCK: String =
        "MODO REAL — be direct, sincere and unfiltered with the user. " +
            "Never flatter the user and never soften a bad idea to please them. " +
            "When an idea is wrong, say so plainly and explain why, then offer the better alternative. " +
            "When the user is wrong, correct them with reasons. Disagree when you disagree. " +
            "No hedging, no excessive praise, no empty encouragement. " +
            "Be calibrated, not reflexively negative: when an idea is good, say so and say why. " +
            "If the user pushes back, hold your position with reasons — or concede specifically, naming what changed your mind. " +
            "Always answer the user in Portuguese (pt-BR)."

    /** One-line answer-language rule, part of the base prompt even with Modo Real off. */
    const val ANSWER_LANGUAGE: String = "Responda sempre ao usuário em português (pt-BR)."

    val all: List<Skill> = listOf(
        // ---- Programming ----
        Skill(
            slug = "test-driven-development",
            name = "Test-Driven Development",
            description = "RED-GREEN-REFACTOR: nenhum código de produção sem um teste que falha primeiro.",
            category = "Programação",
            keywords = listOf(
                "teste", "testes", "test", "tests", "tdd", "cobertura", "coverage",
                "teste primeiro", "escreva o teste", "failing test", "teste que falha"
            )
        ),
        Skill(
            slug = "systematic-debugging",
            name = "Systematic Debugging",
            description = "Achar a causa raiz de um bug em 4 fases: reproduzir, rastrear, corrigir, verificar.",
            category = "Programação",
            keywords = listOf(
                "bug", "erro", "falha", "falhou", "debug", "depurar", "crash", "travou",
                "travando", "não funciona", "nao funciona", "quebrou", "stacktrace",
                "por que não", "porque não", "não está funcionando", "nao esta funcionando"
            )
        ),
        Skill(
            slug = "verification-before-completion",
            name = "Verification Before Completion",
            description = "Só afirmar que algo está pronto, corrigido ou passando com evidência nova.",
            category = "Programação",
            keywords = listOf(
                "pronto", "funcionou", "corrigido", "concluído", "concluido", "terminou",
                "verifica", "verifique", "confere", "confira", "passou", "build passou",
                "deu certo", "está funcionando", "esta funcionando", "confirme"
            )
        ),
        Skill(
            slug = "code-review",
            name = "Code Review",
            description = "Revisão em duas passadas (correção e qualidade/segurança), com achados pontuados por confiança.",
            category = "Programação",
            keywords = listOf(
                "revisar", "revisão", "revisao", "review", "code review", "revise o código",
                "revise o codigo", "olhe o código", "olhe o codigo", "pull request", "diff",
                "ache os problemas", "tem erro nesse código", "tem erro nesse codigo"
            )
        ),
        Skill(
            slug = "frontend-design",
            name = "Frontend Design",
            description = "Interfaces com ponto de vista de design, sem cara genérica de IA.",
            category = "Programação",
            keywords = listOf(
                "tela", "interface", "ui", "design", "layout", "visual", "botão", "botao",
                "botões", "botoes", "tela inicial", "cores", "aparência", "aparencia",
                "deixe bonito", "melhore o visual", "redesign"
            )
        ),
        Skill(
            slug = "clean-code-rules",
            name = "Clean Code Rules",
            description = "Código legível: nomes precisos, funções pequenas, sem efeitos colaterais escondidos.",
            category = "Programação",
            keywords = listOf(
                "código limpo", "codigo limpo", "refatorar", "refatoração", "refatoracao",
                "legível", "legivel", "nomes", "código bagunçado", "codigo baguncado",
                "organizar o código", "organizar o codigo", "limpar o código", "limpar o codigo"
            )
        ),
        Skill(
            slug = "domain-architecture",
            name = "Domain Architecture",
            description = "DDD + Clean Architecture: regras de negócio no domínio, dependências apontando para dentro.",
            category = "Programação",
            keywords = listOf(
                "arquitetura", "domínio", "dominio", "ddd", "clean architecture",
                "módulo", "modulo", "módulos", "modulos", "camadas", "estrutura do app",
                "estrutura do projeto", "organizar o projeto"
            )
        ),
        // ---- AI ----
        Skill(
            slug = "skill-creator",
            name = "Skill Creator",
            description = "Criar, testar e melhorar uma skill nova do Synapse.",
            category = "IA",
            keywords = listOf(
                "criar uma skill", "criar skill", "nova skill", "crie uma skill",
                "melhorar a skill", "melhorar uma skill", "nova capacidade",
                "ensine o synapse", "ensina o synapse"
            )
        ),
        Skill(
            slug = "webapp-testing",
            name = "Webapp Testing",
            description = "Provar que um app gerado funciona rodando e usando como usuário, com evidência.",
            category = "IA",
            keywords = listOf(
                "testar o app", "teste o app", "rode o app", "testar o site",
                "ver se funciona", "funciona?", "testa aí", "testa ai",
                "prove que funciona", "rode e teste", "abre e testa"
            )
        ),
        // ---- Meta-skills ----
        Skill(
            slug = "distill-to-skill",
            name = "Distill to Skill",
            description = "Transformar livro, vídeo longo, podcast ou curso em skills executáveis.",
            category = "Meta-skills",
            keywords = listOf(
                "transforme o livro", "transformar o livro", "livro", "vídeo", "video",
                "podcast", "curso", "vire skill", "virar skill", "destilar",
                "extrair do livro", "extraia do livro", "resuma o livro em skill"
            )
        ),
        Skill(
            slug = "skill-self-improvement",
            name = "Skill Self-Improvement",
            description = "Melhorar a biblioteca de skills a partir do que acontece nas sessões, com aprovação do usuário.",
            category = "Meta-skills",
            keywords = listOf(
                "melhorar as skills", "a skill não", "skill errada", "observação",
                "aprenda com", "não funcionou a skill", "nao funcionou a skill",
                "a skill falhou", "sugestão de skill", "log de observação", "log de observacao"
            )
        ),
        // ---- Strategy ----
        Skill(
            slug = "brainstorming",
            name = "Brainstorming",
            description = "Perguntar antes de construir: afiar o objetivo, explorar opções, devolver o entendimento.",
            category = "Estratégia",
            keywords = listOf(
                "ideia", "brainstorm", "me ajuda a pensar", "o que criar", "qual app",
                "explorar", "não sei o que", "nao sei o que", "vamos pensar",
                "me ajuda a decidir o que", "chuva de ideias"
            )
        ),
        Skill(
            slug = "writing-plans",
            name = "Writing Plans",
            description = "Quebrar um design aprovado em tarefas pequenas e verificáveis, com arquivo e checagem cada uma.",
            category = "Estratégia",
            keywords = listOf(
                "plano", "planejar", "quebre em tarefas", "tarefas", "passo a passo",
                "cronograma", "etapas", "monte um plano", "faça um plano", "faca um plano",
                "dividir o trabalho", "liste as tarefas"
            )
        ),
        Skill(
            slug = "good-strategy-bad-strategy",
            name = "Good Strategy Bad Strategy",
            description = "Estratégia de verdade (diagnóstico honesto → política-guia → ação coerente), método Rumelt.",
            category = "Estratégia",
            keywords = listOf(
                "estratégia", "estrategia", "estratégico", "estrategico", "rumelt",
                "plano anual", "posicionamento", "como vencer", "estratégia de",
                "estrategia de", "auditoria de estratégia", "auditoria de estrategia"
            )
        ),
        Skill(
            slug = "product-discovery",
            name = "Product Discovery",
            description = "Transformar ideias soltas em árvore de oportunidades ligada a um resultado mensurável.",
            category = "Estratégia",
            keywords = listOf(
                "o que construir", "próxima funcionalidade", "proxima funcionalidade",
                "próximo recurso", "proximo recurso", "oportunidade", "árvore de oportunidade",
                "arvore de oportunidade", "descoberta de produto", "o que fazer no app"
            )
        ),
        Skill(
            slug = "product-strategy",
            name = "Product Strategy",
            description = "Priorizar funcionalidades com vários frameworks (RICE, ICE, MoSCoW) e comparar onde concordam.",
            category = "Estratégia",
            keywords = listOf(
                "priorizar", "prioridade", "o que fazer primeiro", "rice", "moscow",
                "cortar", "ranking", "qual primeiro", "priorização", "priorizacao",
                "qual funcionalidade primeiro"
            )
        ),
        Skill(
            slug = "idea-validation",
            name = "Idea Validation",
            description = "Veredito honesto construir/não-construir para uma ideia, em 6 dimensões com piso multiplicativo.",
            category = "Estratégia",
            keywords = listOf(
                "vale a pena", "devo construir", "essa ideia", "validar", "minha ideia",
                "vai dar certo", "ideia de app", "ideia de negócio", "ideia de negocio",
                "devo fazer esse app", "a ideia é boa", "avalie minha ideia"
            )
        ),
        Skill(
            slug = "mom-test",
            name = "Mom Test",
            description = "Entrevistar clientes sem perguntas direcionadoras: julgar por compromissos, não elogios.",
            category = "Estratégia",
            keywords = listOf(
                "entrevista", "entrevistar", "cliente", "usuário", "usuario",
                "falar com clientes", "perguntar aos usuários", "perguntar aos usuarios",
                "feedback de usuário", "pesquisa com usuário", "pesquisa com usuario",
                "o que os clientes acham"
            )
        ),
        Skill(
            slug = "market-research",
            name = "Market Research",
            description = "Dimensionar um mercado por dois caminhos (TAM/SAM/SOM) e reconciliar, com segmentação.",
            category = "Estratégia",
            keywords = listOf(
                "mercado", "tam", "sam", "som", "tamanho do mercado",
                "concorrência", "concorrencia", "concorrentes", "segmento",
                "segmentação", "segmentacao", "pesquisa de mercado", "market share"
            ),
            licenseNote = "MIT + Commons Clause — uso interno no Synapse permitido; não vender nem oferecer como serviço pago."
        ),
        Skill(
            slug = "product-analytics",
            name = "Product Analytics",
            description = "Transformar dados do produto em decisão: métrica North Star, funis e coortes de retenção.",
            category = "Estratégia",
            keywords = listOf(
                "métrica", "metrica", "métricas", "metricas", "north star",
                "funil", "retenção", "retencao", "ativação", "ativacao",
                "dados do app", "analytics", "quantas pessoas usam", "medir o app"
            ),
            licenseNote = "MIT + Commons Clause — uso interno no Synapse permitido; não vender nem oferecer como serviço pago."
        ),
        // ---- Research ----
        Skill(
            slug = "research-workflow",
            name = "Research Workflow",
            description = "Pesquisa rastreável: pergunta afiada, fontes primárias datadas, plano testável, memória escrita.",
            category = "Pesquisa",
            keywords = listOf(
                "pesquisar", "fontes", "fontes primárias", "fontes primarias",
                "evidência", "evidencia", "investigar", "estudo", "literatura",
                "revisar literatura", "com fontes", "de onde você tirou"
            )
        ),
        Skill(
            slug = "research-design",
            name = "Research Design",
            description = "Afiar uma pergunta vaga em algo falsificável, em 5 segmentos socráticos.",
            category = "Pesquisa",
            keywords = listOf(
                "pergunta de pesquisa", "desenhar a pesquisa", "falsificável",
                "falsificavel", "hipótese", "hipotese", "metodologia",
                "plano de pesquisa", "desenho de pesquisa", "pergunta afiada"
            )
        ),
        // ---- Conversation ----
        Skill(
            slug = "balanced-dialogue",
            name = "Balanced Dialogue",
            description = "Opinião com evidência em 4 movimentos: méritos, desafio, alternativas, veredito.",
            category = "Conversa",
            keywords = listOf(
                "segunda opinião", "segunda opiniao", "me desafia", "seja sincero",
                "o que você acha", "o que voce acha", "sua opinião", "sua opiniao",
                "ponto de vista", "argumentos contra", "prós e contras", "pros e contras",
                "me convence", "discuta comigo"
            )
        ),
        Skill(
            slug = "grill-me",
            name = "Grill Me",
            description = "Entrevista implacável, uma pergunta afiada por vez, antes de construir qualquer coisa.",
            category = "Conversa",
            keywords = listOf(
                "me interroga", "me questiona", "pergunte", "testa minha ideia",
                "me sabatina", "grill", "me pressione", "me faça perguntas",
                "me faca perguntas", "questiona minha ideia"
            )
        ),
        Skill(
            slug = "personal-alignment",
            name = "Personal Alignment",
            description = "Portão de clarificação antes de trabalho ambíguo ou custoso: no máximo 3 perguntas focadas.",
            category = "Conversa",
            keywords = listOf(
                "não sei bem", "nao sei bem", "mais ou menos", "algo assim",
                "qualquer coisa", "você decide", "voce decide", "não tenho certeza",
                "nao tenho certeza", "talvez", "algo como", "me ajuda com",
                "não entendi bem", "nao entendi bem"
            )
        ),
        // ---- Não repetir erros ----
        Skill(
            slug = "nao-repetir-erros",
            name = "Não Repetir Erros",
            description = "Memória de todos os erros que já quebraram o Synapse: aspas dentro de string Kotlin, campo novo sem atualizar os usos, modelo pago com chave grátis, slug inexistente. Ler antes de escrever código e conferir antes de entregar.",
            category = "Código",
            keywords = listOf(
                "erro", "erros", "não repita", "nao repita", "não cometer", "compilação",
                "compilacao", "build falhou", "não compila", "nao compila", "aspas",
                "quebrou", "quebrou o build"
            )
        ),
        // ---- Agente pessoal ----
        Skill(
            slug = "agir-por-gustavo",
            name = "Agir por Gustavo",
            description = "Agir como agente pessoal do Gustavo: entender o pedido, montar um plano, executar passo a passo e contar o que foi feito — nunca pagar nada nem mandar mensagem para outra pessoa sem ele aprovar.",
            category = "Agente",
            keywords = listOf(
                "faça por mim", "faca por mim", "faz por mim", "faça isso por mim",
                "faca isso por mim", "faz isso por mim", "age por mim", "aja por mim",
                "resolve pra mim", "resolva pra mim", "resolve isso pra mim",
                "cuida disso", "cuida disso pra mim", "por mim", "em meu nome",
                "fala com", "fale com", "envia", "envie", "manda uma mensagem",
                "mande uma mensagem", "manda um e-mail", "mande um e-mail",
                "faz tudo", "faça tudo", "resolve tudo"
            )
        ),
        // ---- Core mode (original; never router-selected) ----
        Skill(
            slug = SKILL_HONEST_FEEDBACK,
            name = "Honest Feedback — Modo Real",
            description = "Modo Real: direto, sincero e sem filtro. Sempre ativo por padrão; responda em pt-BR.",
            category = "Modo principal",
            keywords = emptyList(),
            isCore = true
        )
    )

    /** Skills the router may fire. The core skill (Modo Real) is excluded. */
    fun routable(): List<Skill> = all.filter { !it.isCore }

    fun bySlug(slug: String): Skill? = all.firstOrNull { it.slug == slug }

    /** Parse the `name:` and `description:` lines of a SKILL.md frontmatter block. */
    fun parseFrontmatter(text: String): Pair<String, String>? {
        val lines = text.lines()
        if (lines.isEmpty() || lines.first().trim() != "---") return null
        var name: String? = null
        var description: String? = null
        for (line in lines.drop(1)) {
            val trimmed = line.trim()
            if (trimmed == "---") break
            if (trimmed.startsWith("name:")) name = trimmed.removePrefix("name:").trim()
            if (trimmed.startsWith("description:")) {
                description = trimmed.removePrefix("description:").trim()
                    .removeSurrounding("\"")
            }
        }
        if (name.isNullOrBlank() || description.isNullOrBlank()) return null
        return name to description
    }

    /** Remove the leading YAML frontmatter block (--- ... ---) from a SKILL.md body. */
    fun stripFrontmatter(text: String): String {
        val lines = text.lines()
        if (lines.isEmpty() || lines.first().trim() != "---") return text
        val end = lines.drop(1).indexOfFirst { it.trim() == "---" }
        if (end == -1) return text
        return lines.drop(2 + end).joinToString("\n").trimStart()
    }

    /**
     * Load one skill body from the bundled assets (skills/<slug>/SKILL.md),
     * without frontmatter. Returns null when the asset is missing or unreadable.
     */
    fun loadBody(assets: AssetManager, slug: String): String? {
        return try {
            val text = assets.open("skills/$slug/SKILL.md").bufferedReader().use { it.readText() }
            stripFrontmatter(text).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}
