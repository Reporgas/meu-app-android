package com.meuapp.ai

/**
 * The tools the model may call inside Synapse.
 *
 * This is the same idea every strong agent uses (Claude Code, Codex,
 * Gemini CLI): the model does not run code on the phone — it asks, in a
 * structured block, for one of the tools below, and the app executes it
 * with the phone's own actions (AppLauncher, PhoneActions, MemoryStore,
 * ProjectGenerator). Only these tools exist; anything else the model
 * invents is rejected by [ToolCallParser].
 *
 * The schema is shown to the model in the system prompt
 * ([systemPrompt]) so it knows the exact names and arguments.
 */
object ToolCatalog {

    data class ToolDef(
        val name: String,
        val description: String,
        val requiredArgs: List<String>,
        val optionalArgs: List<String> = emptyList()
    )

    val tools: List<ToolDef> = listOf(
        ToolDef(
            "open_app",
            "Abrir um app instalado no celular.",
            listOf("appName")
        ),
        ToolDef(
            "list_apps",
            "Listar os apps instalados, opcionalmente filtrados por nome.",
            emptyList(),
            listOf("query")
        ),
        ToolDef(
            "set_alarm",
            "Abrir o alarme do sistema no horário pedido (o usuário confirma lá).",
            listOf("hour", "minute"),
            listOf("label")
        ),
        ToolDef(
            "set_reminder",
            "Criar um lembrete que dispara daqui a N minutos.",
            listOf("text", "minutesFromNow")
        ),
        ToolDef(
            "save_fact",
            "Guardar um fato sobre o usuário na memória do celular.",
            listOf("fact")
        ),
        ToolDef(
            "recall_facts",
            "Ler os fatos guardados, opcionalmente filtrados por palavra.",
            emptyList(),
            listOf("query")
        ),
        ToolDef(
            "create_app_draft",
            "Gerar o rascunho de um app Android (arquivos do projeto, no celular). " +
                "O pacote é opcional: se faltar, o Synapse gera um a partir do nome. " +
                "Nunca pergunte pacote ao Gustavo.",
            listOf("name", "description"),
            listOf("packageName")
        ),
        ToolDef(
            "web_search",
            "Buscar na web (sem chave, sem cadastro) e devolver títulos, resumos e links.",
            listOf("query")
        ),
        ToolDef(
            "fetch_page",
            "Ler o texto de uma página da web para resumir ou responder sobre ela.",
            listOf("url")
        ),
        ToolDef(
            "open_in_browser",
            "Abrir um link no navegador do celular (fora do Synapse).",
            listOf("url")
        ),
        ToolDef(
            "browse_open",
            "Abrir um link no navegador vivo do Synapse.",
            listOf("url")
        ),
        ToolDef(
            "browse_read",
            "Ler a página atual do navegador vivo: título, texto visível e links.",
            emptyList()
        ),
        ToolDef(
            "browse_tap",
            "Tocar num botão ou link da página atual do navegador vivo, pelo índice da lista de elementos clicáveis (browse_read mostra quantos há; peça a lista antes se não souber o índice).",
            listOf("index")
        ),
        ToolDef(
            "browse_type",
            "Digitar um texto num campo da página atual do navegador vivo (primeiro campo visível, ou o de índice \"index\").",
            listOf("text"),
            listOf("index")
        ),
        ToolDef(
            "browse_navigate",
            "Ir para outra URL dentro do navegador vivo do Synapse.",
            listOf("url")
        )
    )

    fun byName(name: String): ToolDef? = tools.firstOrNull { it.name == name }

    /** Concise Portuguese tool schema, appended to the model's system prompt. */
    fun systemPrompt(): String = buildString {
        append("Você pode usar as ferramentas do Synapse para executar ações no celular. ")
        append("Para usar uma ferramenta, responda com um bloco exatamente assim:\n")
        append("```tool\n")
        append("{\"name\": \"open_app\", \"args\": {\"appName\": \"WhatsApp\"}}\n")
        append("```\n")
        append("Um bloco por ferramenta, na ordem em que devem rodar. ")
        append("Depois que as ferramentas rodarem, você recebe os resultados e responde ao usuário em português.\n")
        append("Ferramentas:\n")
        for (tool in tools) {
            append("- ${tool.name}: ${tool.description} Argumentos: ")
            append(tool.requiredArgs.joinToString(", "))
            if (tool.requiredArgs.isNotEmpty() && tool.optionalArgs.isNotEmpty()) append("; opcionais: ")
            if (tool.requiredArgs.isEmpty() && tool.optionalArgs.isNotEmpty()) append("opcionais: ")
            append(tool.optionalArgs.joinToString(", "))
            append(".\n")
        }
        append("Pedido curto de continuação (\\\"abra ele\\\", \\\"faz isso\\\", \\\"manda o link\\\", \\\"e o preço dele\\\", \\\"corrige esse código\\\") refere-se ao histórico recente da conversa: resolva a referência pelo contexto, use a ferramenta certa ou faça uma pergunta curta — nunca trate palavra genérica como nome de app ou de site; ")
        append("Regras: só use ferramentas para cumprir o pedido do usuário; ")
        append("nunca invente nomes de apps, horários ou dados; ")
        append("hour vai de 0 a 23, minute de 0 a 59, minutesFromNow é maior que 0; ")
        append("web_search, fetch_page e open_in_browser usam só URLs que o usuário pediu ou que a busca devolveu — nunca invente uma URL; ")
        append("browse_tap e browse_type só funcionam numa página já aberta com browse_open, e o índice vem da lista de elementos clicáveis; ")
        append("login, CAPTCHA e sites com proteção anti-robô travam o navegador vivo — nesse caso avise o usuário e peça para ele assumir o controle no Navegador, pelo menu de 3 riscos, em vez de fingir que conseguiu; ")
        append("se não precisar de nenhuma ferramenta, responda normalmente, sem bloco tool.")
    }
}
