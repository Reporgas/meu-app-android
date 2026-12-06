package com.meuapp

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class AgentInfo(
    val name: String,
    val category: String,
    val pricing: String,
    val summary: String,
    val capabilities: List<String>,
    val bestFor: String,
    val url: String
)

data class CommandItem(
    val title: String,
    val description: String,
    val template: String
)

class MainActivity : Activity() {

    private val bgDark = Color.parseColor("#0B0D14")
    private val cardBg = Color.parseColor("#151926")
    private val cardHighlight = Color.parseColor("#1D2336")
    private val accentPurple = Color.parseColor("#8B5CF6")
    private val accentCyan = Color.parseColor("#22D3EE")
    private val textPrimary = Color.parseColor("#F3F4F6")
    private val textSecondary = Color.parseColor("#9CA3AF")
    private val strokeColor = Color.parseColor("#2A3147")

    private lateinit var contentContainer: LinearLayout
    private lateinit var tabAgentsBtn: Button
    private lateinit var tabChatBtn: Button
    private lateinit var tabReaBtn: Button

    private var currentTab = 0
    private var selectedCategory = "Todos"
    private var searchQuery = ""
    private var expandedAgentName: String? = null
    private var pendingChatPrompt: String = ""
    private var lastAiResponse: String = ""
    private var currentApkName: String = "muse.apk"

    private val chatHistory = mutableListOf<Pair<String, String>>()

    private val agentsCatalog = listOf(
        AgentInfo(
            name = "Claude Code",
            category = "Código",
            pricing = "Pago (Pro/Max) ou API",
            summary = "Agente autônomo de programação que lê projetos inteiros e executa mudanças multiarquivo.",
            capabilities = listOf(
                "Lê e entende repositórios completos",
                "Edita múltiplos arquivos, roda testes e corrige erros sozinho",
                "Suporta times de agentes paralelos",
                "Conecta ferramentas externas via MCP"
            ),
            bestFor = "Arquitetura, refatoração pesada e projetos complexos.",
            url = "https://claude.ai/code"
        ),
        AgentInfo(
            name = "ChatGPT Agent",
            category = "Autônomos",
            pricing = "Plus / Pro",
            summary = "Agente de uso geral com navegador próprio para agir na web e fazer pesquisa profunda.",
            capabilities = listOf(
                "Navegação autônoma com Computer Use (clica e preenche formulários)",
                "Compila relatórios longos verificando dezenas de fontes",
                "Conecta com Google Drive e ferramentas corporativas",
                "Alterna entre chat, raciocínio e execução autônoma"
            ),
            bestFor = "Tarefas 'faça por mim' na internet e relatórios completos.",
            url = "https://chatgpt.com"
        ),
        AgentInfo(
            name = "Manus",
            category = "Autônomos",
            pricing = "Freemium / Planos",
            summary = "Agente autônomo focado em executar projetos de ponta a ponta na nuvem.",
            capabilities = listOf(
                "Planeja etapas e executa ações reais em ambiente isolado",
                "Cria sites, planilhas, scripts e pesquisas estruturadas",
                "Funciona direto pelo navegador do celular"
            ),
            bestFor = "Criar protótipos e automações completas sem precisar de PC.",
            url = "https://manus.im"
        ),
        AgentInfo(
            name = "Gemini Deep Research",
            category = "Pesquisa",
            pricing = "Grátis / AI Pro",
            summary = "Pesquisador autônomo que investiga múltiplas fontes e entrega dossiês estruturados.",
            capabilities = listOf(
                "Quebra perguntas complexas em subpesquisas",
                "Consolida fontes da web com citações",
                "Integra com Google Docs e ecossistema Google"
            ),
            bestFor = "Estudos de mercado, dossiês técnicos e comparações profundas.",
            url = "https://gemini.google.com"
        ),
        AgentInfo(
            name = "Perplexity",
            category = "Pesquisa",
            pricing = "Grátis / Pro",
            summary = "Motor de resposta e pesquisa focado em velocidade e fontes verificáveis.",
            capabilities = listOf(
                "Busca na web em tempo real com links clicáveis",
                "Modo Deep Research para investigações longas",
                "Ótimo aplicativo nativo para celular"
            ),
            bestFor = "Descobrir ferramentas novas, comparar preços e checar fatos.",
            url = "https://www.perplexity.ai"
        ),
        AgentInfo(
            name = "Cursor Cloud Agents",
            category = "Código",
            pricing = "Freemium / Pro",
            summary = "IDE e agentes em nuvem que transformam tarefas em código e apps publicados.",
            capabilities = listOf(
                "Agentes em nuvem criam PRs em segundo plano",
                "Live Apps para publicar e testar interfaces rapidamente",
                "Suporte a múltiplos modelos de IA"
            ),
            bestFor = "Desenvolvimento ágil com agentes trabalhando em paralelo.",
            url = "https://cursor.com"
        ),
        AgentInfo(
            name = "n8n AI Agents",
            category = "Automação",
            pricing = "Open-source (Self-host grátis)",
            summary = "Construtor visual de fluxos e agentes conectados a centenas de APIs.",
            capabilities = listOf(
                "Editor visual de arrastar e soltar + código JavaScript/Python",
                "Conecta WhatsApp, Telegram, Gmail, Sheets e webhooks",
                "Controle total dos dados com hospedagem própria"
            ),
            bestFor = "Criar bots 24/7 e automações reais sem pagar mensalidade alta.",
            url = "https://n8n.io"
        ),
        AgentInfo(
            name = "Mastra",
            category = "Frameworks",
            pricing = "Grátis (Apache 2.0)",
            summary = "Framework TypeScript completo para colocar agentes em produção.",
            capabilities = listOf(
                "Workflows em grafo com pausa para aprovação humana",
                "Memória observacional comprimida de longo prazo",
                "Roteamento unificado para centenas de modelos de IA",
                "Guardrails, avaliações e estúdio visual local"
            ),
            bestFor = "Construir produtos completos de agentes em TypeScript/JS.",
            url = "https://mastra.ai"
        ),
        AgentInfo(
            name = "LangGraph",
            category = "Frameworks",
            pricing = "Grátis (MIT)",
            summary = "Framework Python/JS para fluxos multiagente complexos com estado durável.",
            capabilities = listOf(
                "Controle exato de ciclos, memória e recuperação de falhas",
                "Interrupções nativas para revisão humana",
                "Amplo ecossistema de integrações e ferramentas"
            ),
            bestFor = "Sistemas de agentes robustos em Python.",
            url = "https://www.langchain.com/langgraph"
        ),
        AgentInfo(
            name = "CrewAI",
            category = "Frameworks",
            pricing = "Grátis (MIT)",
            summary = "Framework focado em montar equipes de agentes com papéis definidos.",
            capabilities = listOf(
                "Define papéis (Pesquisador, Revisor, Programador) facilmente",
                "Delegação automática de tarefas entre agentes",
                "Curva de aprendizado rápida para protótipos"
            ),
            bestFor = "Protótipos multiagente rápidos em Python/Colab.",
            url = "https://www.crewai.com"
        ),
        AgentInfo(
            name = "REA (Reverse Engineer Anything)",
            category = "Eng. Reversa",
            pricing = "Open-source / MCP & CLI",
            summary = "Agente e servidor MCP especializado em analisar APKs, Electron, web apps e binários.",
            capabilities = listOf(
                "Inspeciona pacotes Android (APK) com JADX",
                "Analisa apps JavaScript/Electron (.asar) direto via CLI",
                "Inspeciona capturas HAR/SAZ e gera AgentEnv bundles",
                "Integra com Ghidra, IDA e Kuna para binários nativos"
            ),
            bestFor = "Estudar arquitetura de apps, APIs e engenharia reversa guiada.",
            url = "https://github.com/morluto/rea"
        )
    )

    private val reaCommands = listOf(
        CommandItem(
            title = "1. Preparar Termux (Node + Java 17)",
            description = "Instala os requisitos básicos no celular para rodar JADX e REA.",
            template = "pkg update -y && pkg upgrade -y && pkg install -y nodejs-lts openjdk-17 wget unzip"
        ),
        CommandItem(
            title = "2. Descompilar APK sem travar nos recursos",
            description = "Usa --no-res para pular tabelas compactadas (comum em apps grandes/Meta).",
            template = "~/jadx/bin/jadx --no-res -d ~/storage/downloads/apk_codigo ~/storage/downloads/{APK}"
        ),
        CommandItem(
            title = "3. Extrair assets e libs sem perguntar [y/n]",
            description = "Descompacta o APK como ZIP sobrescrevendo nomes duplicados automaticamente.",
            template = "unzip -oq ~/storage/downloads/{APK} -d ~/storage/downloads/apk_bruto"
        ),
        CommandItem(
            title = "4. Encontrar todas as telas (Activities/Fragments)",
            description = "Lista as principais telas dentro do código Java extraído.",
            template = "cd ~/storage/downloads/apk_codigo/sources && find . -iname \"*Activity.java\" -o -iname \"*Fragment.java\" | head -n 40"
        ),
        CommandItem(
            title = "5. Buscar endpoints e URLs de API",
            description = "Localiza endereços https:// chamados pelo aplicativo.",
            template = "grep -rn \"https://\" ~/storage/downloads/apk_codigo/sources/com/ | head -n 30"
        ),
        CommandItem(
            title = "6. Verificar status do REA CLI",
            description = "Checa se o provedor JADX está reconhecido no ambiente.",
            template = "npx -y rea-agents@latest doctor --provider jadx --json"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgDark)
            fitsSystemWindows = true
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Cabeçalho
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(10))
        }

        val titleText = TextView(this).apply {
            text = "Synapse"
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(textPrimary)
        }

        val subtitleText = TextView(this).apply {
            text = "Radar de Agentes de IA • Pesquisador • Kit REA Mobile"
            textSize = 12f
            setTextColor(accentCyan)
        }

        header.addView(titleText)
        header.addView(subtitleText)
        root.addView(header)

        // Barra de navegação superior (3 abas)
        val navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(4), dp(12), dp(8))
        }

        tabAgentsBtn = createNavButton("Agentes") { switchTab(0) }
        tabChatBtn = createNavButton("Synapse IA") { switchTab(1) }
        tabReaBtn = createNavButton("REA / APK") { switchTab(2) }

        navBar.addView(tabAgentsBtn)
        navBar.addView(tabChatBtn)
        navBar.addView(tabReaBtn)
        root.addView(navBar)

        // Área principal dinâmica
        contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        root.addView(contentContainer)

        setContentView(root)
        switchTab(0)
    }

    private fun createNavButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            val lp = LinearLayout.LayoutParams(0, dp(40), 1f)
            lp.setMargins(dp(4), 0, dp(4), 0)
            layoutParams = lp
            setOnClickListener { onClick() }
        }
    }

    private fun switchTab(index: Int) {
        currentTab = index
        updateTabStyles()
        contentContainer.removeAllViews()
        when (index) {
            0 -> renderAgentsTab()
            1 -> renderChatTab()
            2 -> renderReaTab()
        }
    }

    private fun updateTabStyles() {
        val buttons = listOf(tabAgentsBtn, tabChatBtn, tabReaBtn)
        buttons.forEachIndexed { idx, btn ->
            if (idx == currentTab) {
                btn.background = roundedBg(accentPurple, 12)
                btn.setTextColor(Color.WHITE)
            } else {
                btn.background = roundedBg(cardBg, 12, strokeColor)
                btn.setTextColor(textSecondary)
            }
        }
    }

    // ==========================================
    // ABA 1: RADAR DOS MELHORES AGENTES DE IA
    // ==========================================
    private fun renderAgentsTab() {
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            setPadding(dp(14), dp(4), dp(14), dp(10))
        }

        // Campo de busca
        val searchInput = EditText(this).apply {
            hint = "Buscar agente ou função (ex: código, grátis, APK...)"
            setHintTextColor(textSecondary)
            setTextColor(textPrimary)
            setText(searchQuery)
            textSize = 14f
            background = roundedBg(cardBg, 12, strokeColor)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
        }
        wrapper.addView(searchInput)

        // Filtros por categoria
        val categories = listOf("Todos", "Código", "Autônomos", "Pesquisa", "Automação", "Frameworks", "Eng. Reversa")
        val chipScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
        }
        val chipRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        chipScroll.addView(chipRow)
        wrapper.addView(chipScroll)

        // Lista rolável de agentes
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        val listContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scrollView.addView(listContainer)
        wrapper.addView(scrollView)

        fun refreshChipsAndList() {
            chipRow.removeAllViews()
            categories.forEach { cat ->
                val chip = TextView(this).apply {
                    text = cat
                    textSize = 12f
                    setTypeface(null, Typeface.BOLD)
                    setPadding(dp(12), dp(7), dp(12), dp(7))
                    val active = (cat == selectedCategory)
                    background = roundedBg(if (active) accentCyan else cardBg, 20, if (active) null else strokeColor)
                    setTextColor(if (active) bgDark else textSecondary)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { rightMargin = dp(8) }
                    setOnClickListener {
                        selectedCategory = cat
                        refreshChipsAndList()
                    }
                }
                chipRow.addView(chip)
            }

            listContainer.removeAllViews()
            val q = searchQuery.trim().lowercase()
            val filtered = agentsCatalog.filter { agent ->
                val matchesCat = (selectedCategory == "Todos" || agent.category == selectedCategory)
                val matchesQuery = q.isEmpty() ||
                    agent.name.lowercase().contains(q) ||
                    agent.category.lowercase().contains(q) ||
                    agent.summary.lowercase().contains(q) ||
                    agent.pricing.lowercase().contains(q) ||
                    agent.capabilities.any { it.lowercase().contains(q) }
                matchesCat && matchesQuery
            }

            if (filtered.isEmpty()) {
                val emptyTv = TextView(this).apply {
                    text = "Nenhum agente encontrado no catálogo local.\nUse a aba 'Synapse IA' para pesquisar qualquer agente novo!"
                    setTextColor(textSecondary)
                    textSize = 14f
                    gravity = Gravity.CENTER
                    setPadding(dp(16), dp(32), dp(16), dp(16))
                }
                listContainer.addView(emptyTv)
                return
            }

            filtered.forEach { agent ->
                val isExpanded = (expandedAgentName == agent.name)
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = roundedBg(if (isExpanded) cardHighlight else cardBg, 14, if (isExpanded) accentPurple else strokeColor)
                    setPadding(dp(14), dp(14), dp(14), dp(14))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(10) }
                    setOnClickListener {
                        expandedAgentName = if (isExpanded) null else agent.name
                        refreshChipsAndList()
                    }
                }

                val topRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }

                val nameTv = TextView(this).apply {
                    text = agent.name
                    textSize = 17f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(textPrimary)
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }

                val badgeTv = TextView(this).apply {
                    text = agent.category
                    textSize = 11f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(accentCyan)
                    background = roundedBg(bgDark, 8, strokeColor)
                    setPadding(dp(8), dp(4), dp(8), dp(4))
                }

                topRow.addView(nameTv)
                topRow.addView(badgeTv)
                card.addView(topRow)

                val priceTv = TextView(this).apply {
                    text = "Modelo/Custo: ${agent.pricing}"
                    textSize = 12f
                    setTextColor(accentPurple)
                    setPadding(0, dp(4), 0, dp(4))
                }
                card.addView(priceTv)

                val summaryTv = TextView(this).apply {
                    text = agent.summary
                    textSize = 13f
                    setTextColor(textSecondary)
                }
                card.addView(summaryTv)

                if (!isExpanded) {
                    val hintTv = TextView(this).apply {
                        text = "Toque para ver tudo o que faz ▾"
                        textSize = 11f
                        setTextColor(accentCyan)
                        setPadding(0, dp(8), 0, 0)
                    }
                    card.addView(hintTv)
                } else {
                    val capTitle = TextView(this).apply {
                        text = "Tudo o que faz:"
                        textSize = 13f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(textPrimary)
                        setPadding(0, dp(10), 0, dp(4))
                    }
                    card.addView(capTitle)

                    agent.capabilities.forEach { cap ->
                        val itemTv = TextView(this).apply {
                            text = "• $cap"
                            textSize = 13f
                            setTextColor(textPrimary)
                            setPadding(dp(4), dp(2), 0, dp(2))
                        }
                        card.addView(itemTv)
                    }

                    val bestForTv = TextView(this).apply {
                        text = "Ideal para: ${agent.bestFor}"
                        textSize = 12f
                        setTextColor(accentCyan)
                        setPadding(0, dp(8), 0, dp(10))
                    }
                    card.addView(bestForTv)

                    val actionsRow = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                    }

                    val askAiBtn = Button(this).apply {
                        text = "Investigar com IA"
                        isAllCaps = false
                        textSize = 12f
                        setTextColor(Color.WHITE)
                        background = roundedBg(accentPurple, 10)
                        layoutParams = LinearLayout.LayoutParams(0, dp(38), 1f).apply { rightMargin = dp(6) }
                        setOnClickListener {
                            pendingChatPrompt = "Me explique em detalhes tudo o que o agente ${agent.name} faz, como usar no celular ou de graça, pontos fortes, limitações e alternativas."
                            switchTab(1)
                        }
                    }

                    val openUrlBtn = Button(this).apply {
                        text = "Site Oficial"
                        isAllCaps = false
                        textSize = 12f
                        setTextColor(textPrimary)
                        background = roundedBg(bgDark, 10, strokeColor)
                        layoutParams = LinearLayout.LayoutParams(0, dp(38), 1f).apply { leftMargin = dp(6) }
                        setOnClickListener {
                            try {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(agent.url)))
                            } catch (_: Exception) {
                                Toast.makeText(this@MainActivity, "Não foi possível abrir o link.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }

                    actionsRow.addView(askAiBtn)
                    actionsRow.addView(openUrlBtn)
                    card.addView(actionsRow)
                }

                listContainer.addView(card)
            }
        }

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString() ?: ""
                refreshChipsAndList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        refreshChipsAndList()
        contentContainer.addView(wrapper)
    }

    // ==========================================
    // ABA 2: CHAT IA AO VIVO (GEMINI API GRÁTIS)
    // ==========================================
    private fun renderChatTab() {
        val prefs = getSharedPreferences("synapse_prefs", Context.MODE_PRIVATE)
        val savedKey = prefs.getString("gemini_api_key", "") ?: ""

        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            setPadding(dp(14), dp(4), dp(14), dp(10))
        }

        // Caixa da API Key
        val keyRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }

        val apiKeyInput = EditText(this).apply {
            hint = "Cole sua Gemini API Key grátis (aistudio.google.com)"
            setHintTextColor(textSecondary)
            setTextColor(textPrimary)
            setText(savedKey)
            textSize = 12f
            isSingleLine = true
            background = roundedBg(cardBg, 10, strokeColor)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { rightMargin = dp(6) }
        }

        val saveKeyBtn = Button(this).apply {
            text = "Salvar"
            isAllCaps = false
            textSize = 12f
            setTextColor(bgDark)
            background = roundedBg(accentCyan, 10)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(40))
            setOnClickListener {
                val key = apiKeyInput.text.toString().trim()
                prefs.edit().putString("gemini_api_key", key).apply()
                Toast.makeText(this@MainActivity, "API Key salva!", Toast.LENGTH_SHORT).show()
            }
        }

        keyRow.addView(apiKeyInput)
        keyRow.addView(saveKeyBtn)
        wrapper.addView(keyRow)

        // Atalhos rápidos de pesquisa
        val quickPrompts = listOf(
            "Melhores agentes grátis" to "Quais são os melhores agentes de IA gratuitos ou open-source para usar pelo celular hoje e o que cada um faz?",
            "Comparar agentes" to "Compare Claude Code, Manus, ChatGPT Agent e n8n em formato simples: pontos fortes, limites e qual escolher.",
            "Explicar APK/Código" to "Como posso analisar rapidamente um código descompilado de APK para descobrir suas telas e APIs principais?"
        )

        val quickScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }
        val quickRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        quickScroll.addView(quickRow)
        wrapper.addView(quickScroll)

        // Histórico do chat
        val chatScroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply { bottomMargin = dp(8) }
        }
        val chatList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        chatScroll.addView(chatList)
        wrapper.addView(chatScroll)

        fun refreshChatMessages() {
            chatList.removeAllViews()
            if (chatHistory.isEmpty()) {
                val welcome = TextView(this).apply {
                    text = "Pergunte sobre qualquer agente de IA, peça comparações ou cole trechos de código para o Synapse explicar.\n\nDica: pegue sua chave gratuita em aistudio.google.com/apikey e clique em Salvar."
                    textSize = 13f
                    setTextColor(textSecondary)
                    background = roundedBg(cardBg, 12, strokeColor)
                    setPadding(dp(14), dp(14), dp(14), dp(14))
                }
                chatList.addView(welcome)
                return
            }

            chatHistory.forEach { (sender, msg) ->
                val isUser = (sender == "Você")
                val bubble = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = roundedBg(if (isUser) accentPurple else cardBg, 12, if (isUser) null else strokeColor)
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(8) }
                }

                val senderTv = TextView(this).apply {
                    text = sender
                    textSize = 11f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(if (isUser) Color.WHITE else accentCyan)
                }

                val msgTv = TextView(this).apply {
                    text = msg
                    textSize = 13f
                    setTextColor(Color.WHITE)
                    setPadding(0, dp(4), 0, 0)
                    setTextIsSelectable(true)
                }

                bubble.addView(senderTv)
                bubble.addView(msgTv)

                if (!isUser) {
                    val copyBtn = TextView(this).apply {
                        text = "Copiar resposta"
                        textSize = 11f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(accentCyan)
                        setPadding(0, dp(8), 0, 0)
                        setOnClickListener { copyToClipboard("Resposta Synapse", msg) }
                    }
                    bubble.addView(copyBtn)
                }

                chatList.addView(bubble)
            }

            chatScroll.post { chatScroll.fullScroll(View.FOCUS_DOWN) }
        }

        // Área de envio
        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val promptInput = EditText(this).apply {
            hint = "Digite sua pergunta sobre agentes ou código..."
            setHintTextColor(textSecondary)
            setTextColor(textPrimary)
            setText(pendingChatPrompt)
            pendingChatPrompt = ""
            textSize = 14f
            maxLines = 4
            background = roundedBg(cardBg, 12, strokeColor)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { rightMargin = dp(6) }
        }

        val sendBtn = Button(this).apply {
            text = "Enviar"
            isAllCaps = false
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = roundedBg(accentPurple, 12)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(44))
        }

        quickPrompts.forEach { (label, fullPrompt) ->
            val chip = TextView(this).apply {
                text = label
                textSize = 11f
                setTextColor(textPrimary)
                background = roundedBg(cardBg, 16, strokeColor)
                setPadding(dp(10), dp(6), dp(10), dp(6))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(6) }
                setOnClickListener { promptInput.setText(fullPrompt) }
            }
            quickRow.addView(chip)
        }

        sendBtn.setOnClickListener {
            val apiKey = apiKeyInput.text.toString().trim()
            val userText = promptInput.text.toString().trim()
            if (userText.isEmpty()) return@setOnClickListener
            if (apiKey.isEmpty()) {
                Toast.makeText(this, "Cole e salve sua Gemini API Key gratuita primeiro.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            prefs.edit().putString("gemini_api_key", apiKey).apply()
            promptInput.setText("")
            chatHistory.add("Você" to userText)
            chatHistory.add("Synapse" to "Pesquisando e analisando...")
            refreshChatMessages()
            sendBtn.isEnabled = false

            Thread {
                val systemContext = "Você é o Synapse, um especialista mobile em agentes de IA, frameworks open-source e análise de aplicativos Android/REA. Responda em português de forma clara, direta e prática."
                val answer = callGeminiWithFallback(apiKey, "$systemContext\n\nPergunta do usuário:\n$userText")
                runOnUiThread {
                    if (chatHistory.isNotEmpty() && chatHistory.last().first == "Synapse") {
                        chatHistory.removeAt(chatHistory.size - 1)
                    }
                    lastAiResponse = answer
                    chatHistory.add("Synapse" to answer)
                    refreshChatMessages()
                    sendBtn.isEnabled = true
                }
            }.start()
        }

        inputRow.addView(promptInput)
        inputRow.addView(sendBtn)
        wrapper.addView(inputRow)

        refreshChatMessages()
        contentContainer.addView(wrapper)
    }

    private fun callGeminiWithFallback(apiKey: String, prompt: String): String {
        val models = listOf("gemini-3.8-flash", "gemini-3.5-flash-lite")
        var lastError = "Erro desconhecido ao consultar a API."
        for (model in models) {
            val (ok, result) = callGeminiModel(apiKey, model, prompt)
            if (ok) return result
            lastError = result
        }
        return lastError
    }

    private fun callGeminiModel(apiKey: String, model: String, prompt: String): Pair<Boolean, String> {
        return try {
            val endpoint = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 45000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }

            val payload = JSONObject().put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt))
                    )
                )
            )

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else ""
            conn.disconnect()

            if (code in 200..299) {
                val json = JSONObject(body)
                val text = json.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text", "")
                    .orEmpty()
                if (text.isNotEmpty()) Pair(true, text) else Pair(false, "A IA retornou uma resposta vazia.")
            } else {
                Pair(false, "Erro HTTP $code ($model): $body")
            }
        } catch (e: Exception) {
            Pair(false, "Falha de conexão ($model): ${e.message}")
        }
    }

    // ==========================================
    // ABA 3: KIT DE COMANDOS REA / APK NO CELULAR
    // ==========================================
    private fun renderReaTab() {
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            setPadding(dp(14), dp(4), dp(14), dp(10))
        }

        val apkLabel = TextView(this).apply {
            text = "Nome do arquivo .apk em Downloads:"
            textSize = 12f
            setTextColor(accentCyan)
            setPadding(0, 0, 0, dp(4))
        }
        wrapper.addView(apkLabel)

        val apkInput = EditText(this).apply {
            setText(currentApkName)
            setTextColor(textPrimary)
            setHintTextColor(textSecondary)
            hint = "Ex: muse.apk"
            textSize = 14f
            isSingleLine = true
            background = roundedBg(cardBg, 10, strokeColor)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
        }
        wrapper.addView(apkInput)

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        val cmdList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scrollView.addView(cmdList)
        wrapper.addView(scrollView)

        fun renderCommands() {
            cmdList.removeAllViews()
            val safeApk = currentApkName.trim().ifEmpty { "app.apk" }
            reaCommands.forEach { item ->
                val resolvedCmd = item.template.replace("{APK}", safeApk)
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = roundedBg(cardBg, 14, strokeColor)
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(10) }
                }

                val titleTv = TextView(this).apply {
                    text = item.title
                    textSize = 15f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(textPrimary)
                }

                val descTv = TextView(this).apply {
                    text = item.description
                    textSize = 12f
                    setTextColor(textSecondary)
                    setPadding(0, dp(2), 0, dp(8))
                }

                val codeTv = TextView(this).apply {
                    text = resolvedCmd
                    textSize = 12f
                    typeface = Typeface.MONOSPACE
                    setTextColor(accentCyan)
                    background = roundedBg(bgDark, 8, strokeColor)
                    setPadding(dp(10), dp(8), dp(10), dp(8))
                }

                val copyBtn = Button(this).apply {
                    text = "Copiar comando"
                    isAllCaps = false
                    textSize = 12f
                    setTextColor(Color.WHITE)
                    background = roundedBg(accentPurple, 10)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(38)
                    ).apply { topMargin = dp(8) }
                    setOnClickListener { copyToClipboard(item.title, resolvedCmd) }
                }

                card.addView(titleTv)
                card.addView(descTv)
                card.addView(codeTv)
                card.addView(copyBtn)
                cmdList.addView(card)
            }
        }

        apkInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentApkName = s?.toString() ?: "muse.apk"
                renderCommands()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        renderCommands()
        contentContainer.addView(wrapper)
    }

    private fun copyToClipboard(label: String, text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(this, "Copiado para a área de transferência!", Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun roundedBg(fillColor: Int, radiusDp: Int = 14, borderColor: Int? = null): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fillColor)
            cornerRadius = dp(radiusDp).toFloat()
            if (borderColor != null) {
                setStroke(dp(1), borderColor)
            }
        }
    }
}
