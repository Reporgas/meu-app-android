package com.meuapp

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.content.FileProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.meuapp.actions.AppLauncher
import com.meuapp.actions.CallOutcome
import com.meuapp.actions.CommandParser
import com.meuapp.actions.ParsedAction
import com.meuapp.actions.PhoneActions
import com.meuapp.actions.RecentSiteResolver
import com.meuapp.ai.AiModel
import com.meuapp.ai.AiProvider
import com.meuapp.ai.AiRouter
import com.meuapp.ai.GeminiProvider
import com.meuapp.ai.ModelCatalog
import com.meuapp.ai.NvidiaProvider
import com.meuapp.ai.OpenRouterProvider
import com.meuapp.ai.PlanExecutor
import com.meuapp.ai.ProjectContext
import com.meuapp.ai.PlanStep
import com.meuapp.ai.StepOutcome
import com.meuapp.ai.ToolCall
import com.meuapp.ai.ToolCallParser
import com.meuapp.ai.ToolCatalog
import com.meuapp.ai.ToolExecutor
import com.meuapp.createapp.CheckIssue
import com.meuapp.createapp.GeneratedProject
import com.meuapp.createapp.ProjectGenerator
import com.meuapp.createapp.SelfCheck
import java.io.File
import com.meuapp.data.ChatMessage
import com.meuapp.data.ConversationSummary
import com.meuapp.data.MemoryStore
import com.meuapp.data.BackupCrypto
import com.meuapp.data.BackupSnapshot
import com.meuapp.data.ReminderStore
import com.meuapp.data.SettingsStore
import com.meuapp.skills.Skill
import com.meuapp.skills.SkillRegistry
import com.meuapp.skills.SkillRouter
import com.meuapp.web.LiveBrowserController
import com.meuapp.web.WebSearch
import com.meuapp.web.WebUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_BACKUP_BYTES = 32 * 1024 * 1024

enum class Tab { HOME, CHAT, APPS, CREATE, BROWSER, SKILLS, MEMORY, SETTINGS }

/** Uma linha do Console de Execução (v1.6.0): hora HH:mm, texto e
 * resultado. ok == null significa "em andamento" (renderiza "→");
 * true/false renderizam "✓"/"✗". Só entra log real de ferramenta
 * executada pelo ToolExecutor — nunca lista estática. */
data class ToolLogEntry(val time: String, val text: String, val ok: Boolean? = null)

data class SynapseUiState(
    val messages: List<ChatMessage> = emptyList(),
    /** Histórico do drawer (v1.7.1), mais recentes primeiro. */
    val conversations: List<ConversationSummary> = emptyList(),
    val activeConversationId: String = "",
    val activeConversationTitle: String = "Nova conversa",
    val facts: List<String> = emptyList(),
    val isSending: Boolean = false,
    val tab: Tab = Tab.CHAT,
    val hasGeminiKey: Boolean = false,
    val hasOpenRouterKey: Boolean = false,
    val hasNvidiaKey: Boolean = false,
    /** Model id from ModelCatalog, or ModelCatalog.SELECTION_AUTO. */
    val selectedModelId: String = ModelCatalog.SELECTION_AUTO,
    val neonUrl: String = "",
    val installedApps: List<com.meuapp.actions.InstalledApp> = emptyList(),
    val pendingCallConfirm: String? = null,
    val pendingCallPermission: String? = null,
    val generatedProject: GeneratedProject? = null,
    val isGenerating: Boolean = false,
    /** "Modo Real" (honest-feedback): direct, no flattery. Default ON. */
    val realMode: Boolean = true,
    /** Automatic skill activation: the router picks skills per request. Default ON. */
    val autoSkills: Boolean = true,
    /** Tema escuro (v1.5.5). Default ON — o tema de sempre do app. */
    val darkTheme: Boolean = true,
    /** Full skill catalog (28 skills) for the read-only Skills screen. */
    val skills: List<Skill> = emptyList(),
    /** URL atual do navegador vivo (Navegador). */
    val browserUrl: String = "",
    /** True enquanto uma página do navegador vivo está carregando. */
    val browserLoading: Boolean = false,
    /** True quando o usuário assumiu o controle do WebView (a IA fica de fora). */
    val browserUserControl: Boolean = false,
    /** Aviso de "sem chave de IA" no chat já foi dispensado pelo usuário. */
    val keyBannerDismissed: Boolean = false,
    /** Nome do arquivo anexado no chat (v1.5.4), ou null quando não há anexo. */
    val attachedFileName: String? = null,
    /** Tamanho do arquivo anexado, em bytes (0 quando não há anexo). */
    val attachedFileSizeBytes: Long = 0,
    /** Aviso do anexo (tipo não aceito, arquivo grande, erro de leitura) ou null. */
    val attachmentNotice: String? = null,
    /** Console de Execução (v1.6.0): linhas reais das ferramentas
     * executadas na última mensagem — limpo a cada novo envio. */
    val toolLog: List<ToolLogEntry> = emptyList(),
    /** Status discreto da geração (v1.7.0): Pensando/Escrevendo/ferramenta. */
    val generationStatus: String = "",
    /** Resultado da última exportação/restauração de backup, para Ajustes. */
    val backupNotice: String? = null,
    /** Prévia do backup aberto, aguardando confirmação para sobrescrever. */
    val backupPreview: BackupPreview? = null
)

/** Resumo do backup aberto, mostrado antes de qualquer sobrescrita. */
data class BackupPreview(
    val exportedAt: Long,
    val appVersion: String,
    val conversationCount: Int,
    val messageCount: Int,
    val factCount: Int,
    val keyCount: Int,
    val scheduledCount: Int
)

class SynapseViewModel(application: Application) : AndroidViewModel(application) {

    private val memory = MemoryStore(application)
    private val settings = SettingsStore(application)
    private val providers: Map<String, AiProvider> = mapOf(
        ModelCatalog.PROVIDER_GEMINI to GeminiProvider(),
        ModelCatalog.PROVIDER_OPENROUTER to OpenRouterProvider(),
        ModelCatalog.PROVIDER_NVIDIA to NvidiaProvider()
    )
    private val appLauncher = AppLauncher(application)
    private val phoneActions = PhoneActions(application)
    private val projectGenerator = ProjectGenerator(application)
    /** Navegador vivo (WebView) — criado aqui para o ToolExecutor e a tela usarem o mesmo. */
    val liveBrowser = LiveBrowserController(application)
    private val toolExecutor = ToolExecutor(
        appLauncher,
        phoneActions,
        memory,
        projectGenerator,
        onFactsChanged = { _state.update { it.copy(facts = memory.facts) } },
        onProjectGenerated = { project -> _state.update { it.copy(generatedProject = project) } },
        liveBrowser = liveBrowser,
        onBrowserOpened = { _state.update { it.copy(tab = Tab.BROWSER) } },
        isBrowserUserControlled = { _state.value.browserUserControl },
        openExternalUrl = { url -> openUrlInExternalBrowser(url) }
    )

    private val _state = MutableStateFlow(SynapseUiState())
    val state: StateFlow<SynapseUiState> = _state.asStateFlow()

    /** Skills auto-activated for the current AI turn (shown under each reply). */
    private var currentTurnSkills: List<Skill> = emptyList()

    /** Job da geração atual (v1.7.0): o botão Parar cancela este job. */
    private var sendJob: Job? = null
    private var streamingText: String = ""
    private var lastStreamingUiUpdate: Long = 0L

    /** Arquivo anexado no chat, só na memória (v1.5.4): nunca vai para o MemoryStore. */
    private data class AttachedFile(val name: String, val content: String)

    /** Anexo aguardando envio: vale para UMA mensagem; some ao enviar ou ao remover. */
    private var pendingAttachment: AttachedFile? = null

    /**
     * Sites aguardando escolha depois de "abra o site" com dois ou mais
     * domínios citados. A próxima mensagem curta ("o primeiro",
     * "tenisbard") resolve; qualquer outra coisa limpa a espera e
     * segue o fluxo normal. Só em memória, nunca salvo.
     */
    private var pendingSiteChoices: List<RecentSiteResolver.Site> = emptyList()

    /** Backup já descriptografado, só em memória, aguardando confirmação. */
    private var pendingBackup: BackupSnapshot? = null

    /**
     * Lê um arquivo escolhido no seletor do Android e deixa pronto para
     * ir junto com a próxima mensagem. Tipos aceitos: .kt, .java, .kts,
     * .txt, .md, .json, .xml, .gradle, .properties. Máximo 2 MB.
     * Tipo não aceito ou arquivo grande demais: avisa em português e
     * não anexa nada. O seletor (GetContent) não precisa de permissão
     * nova — o Android libera a leitura só daquele arquivo.
     */
    fun attachFile(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val supported = ".kt, .java, .kts, .txt, .md, .json, .xml, .gradle, .properties"
            val fail: (String) -> Unit = { notice ->
                pendingAttachment = null
                _state.update {
                    it.copy(
                        attachedFileName = null,
                        attachedFileSizeBytes = 0,
                        attachmentNotice = notice
                    )
                }
            }
            val (name, sizeBytes) = try {
                fileNameAndSize(uri)
            } catch (_: Exception) {
                fail("Não consegui ler esse arquivo. Tente de novo ou escolha outro arquivo.")
                return@launch
            }
            val extension = name.substringAfterLast('.', "").lowercase()
            if (extension !in ProjectContext.ATTACHMENT_EXTENSIONS) {
                fail("Tipo de arquivo não suportado. Tipos aceitos: $supported.")
                return@launch
            }
            if (sizeBytes > ProjectContext.MAX_ATTACHMENT_BYTES) {
                fail("Arquivo muito grande: o máximo é 2 MB. Escolha um arquivo menor ou mande só o trecho que precisa.")
                return@launch
            }
            val bytes = try {
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (_: Exception) {
                null
            } ?: run {
                fail("Não consegui ler esse arquivo. Tente de novo ou escolha outro arquivo.")
                return@launch
            }
            if (bytes.size > ProjectContext.MAX_ATTACHMENT_BYTES) {
                fail("Arquivo muito grande: o máximo é 2 MB. Escolha um arquivo menor ou mande só o trecho que precisa.")
                return@launch
            }
            val content = String(bytes, Charsets.UTF_8)
            pendingAttachment = AttachedFile(name, content)
            _state.update {
                it.copy(
                    attachedFileName = name,
                    attachedFileSizeBytes = bytes.size.toLong(),
                    attachmentNotice = null
                )
            }
        }
    }

    /** Nome e tamanho de um arquivo do seletor, ou o nome da Uri quando não há coluna. */
    private fun fileNameAndSize(uri: Uri): Pair<String, Long> {
        val fallback = uri.lastPathSegment?.substringAfterLast('/') ?: "arquivo"
        getApplication<Application>().contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (!cursor.moveToFirst()) return Pair(fallback, 0)
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            val name = if (nameIndex >= 0) cursor.getString(nameIndex) ?: fallback else fallback
            val size = if (sizeIndex >= 0) cursor.getLong(sizeIndex) else 0L
            return Pair(name, size)
        }
        return Pair(fallback, 0)
    }

    /** Remove o anexo antes de enviar (o X do chip na tela do chat). */
    fun removeAttachment() {
        pendingAttachment = null
        _state.update { it.copy(attachedFileName = null, attachedFileSizeBytes = 0, attachmentNotice = null) }
    }

    /** Carimbo de data/hora para o nome do TXT: 20261209-2130. */
    private fun txtStamp(): String =
        SimpleDateFormat("yyyyMMdd-HHmm", Locale("pt", "BR")).format(Date())

    /**
     * "Salvar como TXT" de uma resposta da IA (v1.5.4): grava o texto
     * num arquivo .txt de verdade no celular e abre a tela de envio
     * do Android (WhatsApp etc.) com o arquivo anexado. Nome:
     * synapse-resposta-AAAAMMDD-HHmm.txt.
     */
    fun shareAsTxt(text: String) {
        if (text.isBlank()) return
        shareTxtFile("synapse-resposta-${txtStamp()}.txt", text)
    }

    /**
     * Compartilhar texto nativo (v1.7.0): abre a tela de envio do
     * Android com o TEXTO da resposta (WhatsApp etc.), não arquivo.
     * Salvar como TXT continua disponível no menu da mensagem.
     */
    fun shareText(text: String) {
        if (text.isBlank()) return
        val app = getApplication<Application>()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Compartilhar resposta").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { app.startActivity(chooser) }
            .onFailure { e -> Log.e("Synapse", "Falha ao compartilhar texto", e) }
    }

    /** Atualiza mensagens + histórico do drawer a partir do MemoryStore. */
    private fun refreshConversationState() {
        val active = memory.activeConversation
        _state.update {
            it.copy(
                messages = memory.messages.toList(),
                conversations = memory.conversationSummaries(),
                activeConversationId = active.id,
                activeConversationTitle = active.title
            )
        }
    }

    /**
     * Nova conversa (v1.7.1): a anterior fica no histórico do drawer.
     * Fatos, chaves e ajustes ficam. Se havia geração em curso, o
     * parcial é guardado na conversa antiga antes de trocar.
     */
    fun newConversation() {
        val partial = if (_state.value.isSending) streamingText.trim() else ""
        if (_state.value.isSending) {
            sendJob?.cancel(); sendJob = null
            streamingText = ""; streamingStamp = 0L
            _state.update { it.copy(isSending = false, generationStatus = "") }
        }
        viewModelScope.launch(Dispatchers.IO) {
            if (partial.isNotBlank()) {
                memory.addMessage(ChatMessage("synapse", partial + "\n\n_[Geração interrompida]_"))
            }
            memory.startNewConversation()
            refreshConversationState()
            _state.update {
                it.copy(toolLog = emptyList(), generationStatus = "", isSending = false, tab = Tab.CHAT)
            }
        }
    }

    /** Abre uma conversa do histórico. Bloqueado durante geração para a resposta não cair na conversa errada. */
    fun openConversation(id: String) {
        if (_state.value.isSending) return
        viewModelScope.launch(Dispatchers.IO) {
            if (memory.openConversation(id)) {
                refreshConversationState()
                _state.update { it.copy(toolLog = emptyList(), generationStatus = "", tab = Tab.CHAT) }
            }
        }
    }

    fun deleteConversation(id: String) {
        if (_state.value.isSending && id == _state.value.activeConversationId) return
        viewModelScope.launch(Dispatchers.IO) {
            if (memory.deleteConversation(id)) refreshConversationState()
        }
    }

    fun renameConversation(id: String, title: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (memory.renameConversation(id, title)) refreshConversationState()
        }
    }

    /** Compartilha a conversa inteira como texto nativo. */
    fun shareConversation(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val text = memory.conversationText(id) ?: return@launch
            withContext(Dispatchers.Main) { shareText(text) }
        }
    }

    /** Busca no histórico por título e texto das mensagens. */
    fun searchConversations(query: String): List<ConversationSummary> =
        memory.searchConversations(query)

    /**
     * Parar (v1.7.0): cancela o job da geração e libera a UI na hora.
     * O texto parcial já recebido é guardado como resposta interrompida;
     * os provedores checam o cancelamento a cada trecho do streaming.
     */
    fun stopGeneration() {
        val job = sendJob ?: return
        job.cancel()
        sendJob = null
        val partial = streamingText.trim()
        streamingText = ""
        streamingStamp = 0L
        _state.update { it.copy(isSending = false, generationStatus = "") }
        viewModelScope.launch(Dispatchers.IO) {
            if (partial.isNotBlank()) {
                memory.addMessage(ChatMessage("synapse", partial + "\n\n_[Geração interrompida]_"))
            }
            refreshConversationState()
            _state.update { it.copy(isSending = false, generationStatus = "") }
        }
    }

    /**
     * Regenerar (v1.7.0): apaga as respostas depois do último pedido
     * do usuário e responde de novo, sem duplicar a mensagem dele.
     * Anexo não é reenviado (ele vale para uma mensagem só).
     */
    fun regenerateLast() {
        if (_state.value.isSending) return
        // Só regenera turno que a IA respondeu (modelo ou erro dela).
        // Linha de status/resposta local depois da resposta não bloqueia,
        // e turno só local não tem o que regenerar. Mesma regra da UI.
        val messages = _state.value.messages
        val lastUserIndex = messages.indexOfLast { it.role == "user" }
        if (lastUserIndex < 0) return
        val hasAiReply = messages.drop(lastUserIndex + 1).any {
            it.role == "synapse" && it.text.isNotBlank() &&
                (it.model.isNotBlank() || it.isError)
        }
        if (!hasAiReply) return
        viewModelScope.launch(Dispatchers.IO) {
            val userText = memory.truncateAfterLastUser() ?: return@launch
            val clean = userText.substringBefore("\n[Arquivo anexado:").trim()
            refreshConversationState()
            withContext(Dispatchers.Main) { startSend(clean, addUserMessage = false) }
        }
    }

    /**
     * "Criar TXT" do projeto gerado (v1.5.4): junta todos os arquivos
     * do projeto num só .txt, com o nome de cada arquivo antes do
     * conteúdo dele, e abre a tela de envio do Android.
     */
    fun shareProjectAsTxt() {
        val project = _state.value.generatedProject ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val out = StringBuilder()
            out.append("Projeto ${project.appName} — gerado pelo Synapse\n\n")
            for (path in project.files) {
                val content = runCatching { File(project.directory, path).readText() }.getOrNull()
                    ?: continue
                out.append("===== ARQUIVO: $path =====\n$content\n\n")
            }
            val safeName = project.appName.lowercase()
                .replace(Regex("[^a-z0-9_-]"), "-")
                .ifBlank { "app" }
            shareTxtFile("synapse-projeto-$safeName-${txtStamp()}.txt", out.toString())
        }
    }

    /**
     * Grava o conteúdo num .txt em cache/txt e abre a tela de envio
     * com o arquivo via FileProvider. Se o arquivo não puder ser
     * criado ou enviado, manda o texto direto pela mesma tela de
     * envio — o Gustavo sempre consegue mandar, com ou sem arquivo.
     */
    private fun shareTxtFile(fileName: String, content: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            val uri: Uri? = runCatching {
                val dir = File(app.cacheDir, "txt").apply { mkdirs() }
                val file = File(dir, fileName).apply { writeText(content) }
                FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
            }.getOrNull()
            val intent = if (uri != null) {
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, fileName)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, content)
                    putExtra(Intent.EXTRA_SUBJECT, fileName)
                }
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            // Causa do bug (v1.6.1): o FLAG_ACTIVITY_NEW_TASK estava só
            // no intent interno, mas o startActivity recebe o intent do
            // CHOOSER — e o createChooser cria um intent NOVO, sem as
            // flags do interno. Sem NEW_TASK no chooser, o startActivity
            // a partir do Application lança AndroidRuntimeException e o
            // runCatching mostrava "Não consegui abrir a tela de envio",
            // mesmo com o arquivo já salvo. A flag tem que ir no chooser.
            val chooser = Intent.createChooser(intent, "Enviar TXT").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching {
                app.startActivity(chooser)
            }.onFailure { e ->
                Log.e("Synapse", "Falha ao abrir a tela de envio do TXT", e)
                addSynapseMessage("Não consegui abrir a tela de envio. O arquivo $fileName foi salvo no celular — tente de novo.")
            }
        }
    }

    init {
        liveBrowser.onUrlChanged = { url -> _state.update { it.copy(browserUrl = url) } }
        liveBrowser.onLoadingChanged = { loading -> _state.update { it.copy(browserLoading = loading) } }
        viewModelScope.launch(Dispatchers.IO) {
            memory.load()
            _state.update {
                it.copy(
                    messages = memory.messages.toList(),
                    conversations = memory.conversationSummaries(),
                    activeConversationId = memory.activeConversation.id,
                    activeConversationTitle = memory.activeConversation.title,
                    facts = memory.facts,
                    hasGeminiKey = settings.hasGeminiKey,
                    hasOpenRouterKey = settings.hasOpenRouterKey,
                    hasNvidiaKey = settings.hasNvidiaKey,
                    neonUrl = settings.neonDatabaseUrl,
                    realMode = settings.realMode,
                    autoSkills = settings.autoSkills,
                    darkTheme = settings.darkTheme,
                    skills = SkillRegistry.all
                )
            }
            refreshApps()
        }
    }

    /** "Modo Real" master toggle (default ON). One toggle only — no per-skill toggles. */
    fun setRealMode(on: Boolean) {
        settings.realMode = on
        _state.update { it.copy(realMode = on) }
    }

    /** Automatic skill activation master toggle (default ON). */
    fun setAutoSkills(on: Boolean) {
        settings.autoSkills = on
        _state.update { it.copy(autoSkills = on) }
    }

    /** Tema escuro (v1.5.5). Ligado = tema escuro de sempre; desligado = tema claro. */
    fun setDarkTheme(on: Boolean) {
        settings.darkTheme = on
        _state.update { it.copy(darkTheme = on) }
    }

    /** Dispensa o aviso de "sem chave de IA" no topo do chat. */
    fun dismissKeyBanner() {
        _state.update { it.copy(keyBannerDismissed = true) }
    }

    /** Cria um alarme a partir da tela inicial; o resultado aparece no chat. */
    fun createAlarm(hour: Int, minute: Int, label: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = phoneActions.setAlarm(hour, minute, label)
            addSynapseMessage(result)
            _state.update { it.copy(tab = Tab.CHAT) }
        }
    }

    /** Cria um lembrete a partir da tela inicial; o resultado aparece no chat. */
    fun createReminder(text: String, delayMinutes: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = phoneActions.scheduleReminder(text, delayMinutes)
            addSynapseMessage(result)
            _state.update { it.copy(tab = Tab.CHAT) }
        }
    }

    fun setTab(tab: Tab) {
        _state.update { it.copy(tab = tab) }
        if (tab == Tab.APPS) refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val apps = appLauncher.installedApps()
            _state.update { it.copy(installedApps = apps) }
        }
    }

    fun openAppByName(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = appLauncher.openByName(name)
            addSynapseMessage(result)
        }
    }

    fun openAppPackage(packageName: String, label: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = appLauncher.openPackage(packageName, label)
            addSynapseMessage(result)
        }
    }

    /** Abre uma URL no navegador externo do celular (intent ACTION_VIEW). */
    private fun openUrlInExternalBrowser(url: String): String {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            getApplication<Application>().startActivity(intent)
            "Abrindo $url no navegador do celular."
        } catch (_: Exception) {
            "Não consegui abrir $url no navegador do celular."
        }
    }

    /** Usuário assume o controle do WebView (a IA para de dirigir a página). */
    fun setBrowserUserControl(on: Boolean) {
        _state.update { it.copy(browserUserControl = on) }
    }

    /** Abre uma URL no navegador vivo e mostra o Navegador. */
    fun navigateBrowser(rawUrl: String) {
        val url = WebUrl.normalize(rawUrl)
        if (url == null) {
            viewModelScope.launch { addSynapseMessage("Essa URL não parece válida: \"$rawUrl\".") }
            return
        }
        _state.update { it.copy(tab = Tab.BROWSER) }
        viewModelScope.launch {
            liveBrowser.load(url)
        }
    }

    /** Lê a página atual do navegador vivo e mostra o resumo no chat. */
    fun readBrowserPage() {
        viewModelScope.launch {
            if (!liveBrowser.hasPage) {
                addSynapseMessage("Nenhuma página aberta no navegador vivo ainda. Digite uma URL no Navegador, pelo menu de 3 riscos.")
                return@launch
            }
            addSynapseMessage("Lendo a página…")
            val page = liveBrowser.readPage()
            if (page == null) {
                addSynapseMessage("O navegador não respondeu à leitura. A página pode estar travada — tente assumir o controle no Navegador, pelo menu de 3 riscos.")
                return@launch
            }
            addSynapseMessage(
                "Página: ${page.title.ifBlank { page.url }}\n${page.text.take(2000)}"
            )
        }
    }

    /** Volta uma página no histórico do navegador vivo. */
    fun browserGoBack() {
        viewModelScope.launch {
            if (!liveBrowser.goBack()) {
                addSynapseMessage("Não há página anterior no navegador vivo.")
            }
        }
    }

    fun sendMessage(rawText: String) = startSend(rawText, addUserMessage = true)

    private fun startSend(rawText: String, addUserMessage: Boolean) {
        val text = rawText.trim()
        if (text.isEmpty() || _state.value.isSending) return
        sendJob = viewModelScope.launch {
            try {
            // Anexo vale para UMA mensagem: pega agora e limpa na hora —
            // o conteúdo do arquivo nunca vai para o MemoryStore, só o
            // nome dele aparece no balão do usuário.
            val attachment = pendingAttachment
            pendingAttachment = null
            _state.update {
                it.copy(attachedFileName = null, attachedFileSizeBytes = 0, attachmentNotice = null, toolLog = emptyList())
            }
            val displayText = if (attachment == null) text
            else "$text\n[Arquivo anexado: ${attachment.name}]"
            // Contexto ANTES desta mensagem: é dele que "abra o site" /
            // "abre esse" tira o domínio citado, sem se confundir com
            // o próprio comando que acabou de chegar.
            val contextMessages = memory.messages.map { it.text }
            if (addUserMessage) addMessage(ChatMessage("user", displayText))
            _state.update { it.copy(isSending = true, generationStatus = "Pensando…") }
            val attachmentBlock = if (attachment == null) {
                ""
            } else {
                ProjectContext.attachmentBlock(attachment.name, attachment.content)
            }
            if (attachment != null && attachment.content.length > ProjectContext.MAX_ATTACHMENT_CHARS) {
                addSynapseMessage(
                    "O arquivo ${attachment.name} era grande demais e foi cortado (começo e fim enviados, meio cortado). " +
                        "Se precisar do meio, mande o arquivo em partes menores."
                )
            }

            // Comandos locais só para pedido curto e imperativo, sem
            // anexo e sem regenerar: prompt, texto longo, markdown,
            // pergunta ou arquivo vão para a IA. O CommandParser também
            // rejeita texto longo, defesa em profundidade contra o bug
            // de "ligar para 20261211" ao colar o prompt mestre.
            val parts = if (attachment != null || !addUserMessage) {
                emptyList()
            } else {
                CommandParser.splitChained(text)
            }
            val replies = mutableListOf<String>()
            var needsAi = true

            // Resposta curta à pergunta "qual site?": "o primeiro",
            // "2", "tenisbard". Se não escolher nada, a espera cai e
            // a mensagem segue o fluxo normal (local inequívoco ou IA).
            if (pendingSiteChoices.isNotEmpty() && attachment == null && addUserMessage) {
                val chosen = RecentSiteResolver.choose(text, pendingSiteChoices)
                pendingSiteChoices = emptyList()
                if (chosen != null) {
                    navigateBrowser(chosen.url)
                    replies.add("Abrindo ${chosen.host} no navegador do Synapse.")
                }
            }

            // Continuação com pronome sem site citado ("abra ele" falando
            // de um app, de um código, de um preço): o interpretador
            // local não sabe do que se trata. Nada roda local; a IA
            // recebe o histórico recente e decide ferramenta ou pergunta.
            val pronounWithoutSite = parts.any { part ->
                val action = CommandParser.parse(part)
                action is ParsedAction.OpenRecentSite && !action.explicitWeb &&
                    RecentSiteResolver.resolve(contextMessages) is RecentSiteResolver.Resolution.None
            }

            for (part in if (pronounWithoutSite || replies.isNotEmpty()) emptyList() else parts) {
                val action = CommandParser.parse(part)
                if (action is ParsedAction.Unknown) continue
                needsAi = false
                when (action) {
                    is ParsedAction.OpenApp -> replies.add(appLauncher.openByName(action.appName))
                    is ParsedAction.OpenSite -> {
                        navigateBrowser(action.url)
                        replies.add("Abrindo ${action.host} no navegador do Synapse.")
                    }
                    is ParsedAction.OpenBrowser -> {
                        _state.update { it.copy(tab = Tab.BROWSER) }
                        replies.add("Abrindo o navegador do Synapse. Para abrir um site, é só me dizer o endereço.")
                    }
                    is ParsedAction.OpenRecentSite -> {
                        when (val resolution = RecentSiteResolver.resolve(contextMessages)) {
                            is RecentSiteResolver.Resolution.One -> {
                                navigateBrowser(resolution.site.url)
                                replies.add("Abrindo ${resolution.site.host} no navegador do Synapse.")
                            }
                            is RecentSiteResolver.Resolution.Ambiguous -> {
                                pendingSiteChoices = resolution.sites
                                val options = resolution.sites
                                    .mapIndexed { index, site -> "${index + 1}. ${site.host}" }
                                    .joinToString("\n")
                                replies.add(
                                    "Qual site você quer abrir?\n$options\n" +
                                        "Responda o número ou o nome do site."
                                )
                            }
                            is RecentSiteResolver.Resolution.None -> {
                                // explicitWeb: pediu site/link e não há
                                // nenhum citado — pede o endereço, sem
                                // falar em app instalado. Pronome sem
                                // site já foi desviado para a IA acima.
                                replies.add(
                                    "Não tenho um site citado aqui na conversa. " +
                                        "Me manda o link ou o nome do site que eu abro."
                                )
                            }
                        }
                    }
                    is ParsedAction.SetAlarm -> replies.add(phoneActions.setAlarm(action.hour, action.minute, action.label))
                    is ParsedAction.Reminder -> replies.add(phoneActions.scheduleReminder(action.text, action.delayMinutes))
                    is ParsedAction.ReminderAt -> replies.add(phoneActions.scheduleReminderAtTime(action.text, action.hour, action.minute))
                    is ParsedAction.Call -> {
                        // Sensitive action: ask for confirmation inside the app first.
                        _state.update { it.copy(pendingCallConfirm = action.displayNumber) }
                        replies.add("Você quer mesmo ligar para ${action.displayNumber}? Confirme na tela.")
                    }
                    is ParsedAction.SaveFact -> {
                        memory.addFact(action.fact)
                        _state.update { it.copy(facts = memory.facts) }
                        replies.add("Anotei: \"${action.fact}\".")
                    }
                    is ParsedAction.ListFacts -> {
                        replies.add(
                            if (memory.facts.isEmpty()) "Ainda não guardei nenhum fato. Me diga \"lembre-se que...\" e eu anoto."
                            else "O que eu guardei:\n" + memory.facts.joinToString("\n") { "- $it" }
                        )
                    }
                    is ParsedAction.Unknown -> Unit
                }
            }

            if (replies.isNotEmpty()) {
                addSynapseMessage(replies.joinToString("\n"))
                _state.update { it.copy(isSending = false, generationStatus = "") }
                return@launch
            }

            if (!needsAi) {
                _state.update { it.copy(isSending = false, generationStatus = "") }
                return@launch
            }

            // --- AI chat: pick a model (manual chip or router) and a provider. ---
            val resolved = resolveModelAndKey(text)
            if (resolved == null) {
                _state.update { it.copy(isSending = false, generationStatus = "") }
                return@launch
            }
            val (model, apiKey, provider) = resolved

            // Skills: route once per turn (at most 2), build the system prompt
            // from the Modo Real block + routed skill bodies + tool schema.
            val skillSystem = buildSkillSystem(text)
            currentTurnSkills = skillSystem.routed

            // Research mode: up to 3 sequential passes (split -> answer -> synthesize).
            if (AiRouter.shouldUseResearchMode(text)) {
                if (runResearchMode(model, apiKey, provider, text, skillSystem, attachmentBlock)) {
                    _state.update { it.copy(isSending = false, generationStatus = "") }
                    return@launch
                }
                // No sub-questions found: fall through to normal chat.
            }

            // Multi-step mode: plan -> act -> observe -> summary.
            if (AiRouter.isMultiStepRequest(text)) {
                if (runPlanMode(model, apiKey, provider, text, skillSystem, attachmentBlock)) {
                    _state.update { it.copy(isSending = false, generationStatus = "") }
                    return@launch
                }
                // Empty plan: fall through to normal chat.
            }

            // Normal chat, with the tool-calling loop.
            runChatWithTools(model, apiKey, provider, skillSystem, attachmentBlock)
            _state.update { it.copy(isSending = false, generationStatus = "") }
            } catch (_: CancellationException) {
                // Parar já liberou a UI e guardou o parcial em stopGeneration().
            }
        }
    }

    /**
     * The extra system prompt for one turn, built from the automatic skills.
     *
     * [base] is always injected: the Modo Real block while that toggle is on
     * (default), otherwise just the answer-in-Portuguese rule — plus the
     * bodies of the routed skills (at most 2, truncated to the budget).
     * [tools] is the tool schema, appended only where the model may call
     * tools (chat and plan modes, not research mode).
     */
    private data class SkillSystem(val base: String, val tools: String, val routed: List<Skill>)

    private suspend fun buildSkillSystem(text: String): SkillSystem {
        val state = _state.value
        val taskType = SkillRouter.taskTypeFor(text)
        // v1.7.0 velocidade: conversa curta/comum não carrega corpo de
        // skill; chat comum usa no máximo 1, código/pesquisa/plano até 2.
        val routedAll = if (state.autoSkills && text.trim().length >= 24) {
            SkillRouter.route(text, taskType)
        } else {
            emptyList()
        }
        val routed = routedAll.take(
            if (taskType == com.meuapp.skills.TaskType.CHAT) 1 else 2
        )
        val bodies = withContext(Dispatchers.IO) {
            routed.mapNotNull { scored ->
                SkillRegistry.loadBody(getApplication<Application>().assets, scored.skill.slug)
                    ?.let { body -> scored.skill to body }
            }
        }
        val base = buildString {
            if (state.realMode) append(SkillRegistry.MODO_REAL_BLOCK)
            else append(SkillRegistry.ANSWER_LANGUAGE)
            val block = SkillRouter.formatSkillsBlock(bodies)
            if (block.isNotBlank()) append("\n\n").append(block)
        }
        return SkillSystem(base, ToolCatalog.systemPrompt(), bodies.map { it.first })
    }

    /** A resolved model + key + provider, or null (guidance already shown). */
    private data class ResolvedModel(val model: AiModel, val apiKey: String, val provider: AiProvider)

    /** Verified free models available for the automatic 429 fallback, in preference order. */
    private fun freeFallbackCandidates(excludeId: String): List<ResolvedModel> {
        // Free fallback chain, fastest first (v1.7.0). Never a paid model.
        val out = mutableListOf<ResolvedModel>()
        fun add(id: String, key: String) {
            ModelCatalog.byId(id)?.takeIf { it.id != excludeId }?.let { model ->
                providers[model.providerId]?.let { out.add(ResolvedModel(model, key, it)) }
            }
        }
        // v1.7.0: fallback rápido primeiro. Ultra (550B, lento) só no fim
        // da fila — 429 não pode virar espera dobrada no modelo gigante.
        if (settings.hasNvidiaKey) add("nvidia/nemotron-3.5-super-vl-120b-a12b", settings.nvidiaApiKey)
        if (settings.hasGeminiKey) add("gemini-3.8-flash", settings.geminiApiKey)
        if (settings.hasOpenRouterKey) {
            add("nvidia/nemotron-3.5-super-vl:free", settings.openRouterApiKey)
            add("meta/muse-ember-1.1:free", settings.openRouterApiKey)
        }
        if (settings.hasNvidiaKey) add("nvidia/nemotron-3-ultra-550b-a55b", settings.nvidiaApiKey)
        if (settings.hasOpenRouterKey) add("nvidia/nemotron-3-ultra-550b-a55b:free", settings.openRouterApiKey)
        return out
    }

    private fun isQuotaError(text: String): Boolean {
        val lower = text.lowercase()
        return "429" in text || "sem cota" in lower || "resource_exhausted" in lower
    }

    /**
     * One provider call with a single automatic fallback: if the chosen
     * model fails with 429 (sem cota — e.g. a free key calling a paid
     * model), retry once with a verified free model and say so in chat.
     * Takes and returns a [ResolvedModel] so the fallback carries its own
     * key and provider — the reply label always names the model that
     * actually answered.
     */
    private suspend fun chatWithFallback(
        resolved: ResolvedModel,
        messages: List<ChatMessage>,
        facts: List<String>,
        extraSystem: String = "",
        onPartial: (String) -> Unit = {}
    ): Pair<ResolvedModel, Result<String>> {
        val first = resolved.provider.chat(resolved.model, messages, facts, resolved.apiKey, extraSystem, onPartial)
        if (first.isSuccess) return resolved to first
        val errText = first.exceptionOrNull()?.message.orEmpty()
        if (!isQuotaError(errText)) return resolved to first
        val fallback = freeFallbackCandidates(excludeId = resolved.model.id).firstOrNull()
            ?: return resolved to first
        val second = fallback.provider.chat(fallback.model, messages, facts, fallback.apiKey, extraSystem, onPartial)
        if (second.isSuccess) {
            addSynapseMessage(
                "O ${resolved.model.displayName} estava sem cota, então respondi com o ${fallback.model.displayName} (grátis)."
            )
        }
        return fallback to second
    }

    private suspend fun resolveModelAndKey(text: String, silent: Boolean = false): ResolvedModel? {
        val model = resolveModel(text)
        if (model == null) {
            if (!silent) addSynapseMessage(AiRouter.noKeyGuidance)
            return null
        }
        val keyNeeded = AiRouter.keyNeededFor(model)
        val hasKey = when (keyNeeded) {
            "gemini" -> settings.hasGeminiKey
            "openrouter" -> settings.hasOpenRouterKey
            "nvidia" -> settings.hasNvidiaKey
            else -> true
        }
        if (!hasKey) {
            if (!silent) addSynapseMessage(AiRouter.missingKeyMessage(model))
            return null
        }
        val apiKey = when (keyNeeded) {
            "gemini" -> settings.geminiApiKey
            "nvidia" -> settings.nvidiaApiKey
            else -> settings.openRouterApiKey
        }
        val provider = providers[model.providerId]
        if (provider == null) {
            if (!silent) {
                addSynapseMessage("Não encontrei o provedor do ${model.displayName}. Tente o modo Automático.")
            }
            return null
        }
        return ResolvedModel(model, apiKey, provider)
    }

    /**
     * Full project context for code tasks: when the user asks to improve
     * or create an app and a project was already generated on the phone,
     * its complete files go to the model (Ultra has 1M tokens of context).
     * Returns "" when there is no project or the request is not code.
     */
    private fun projectContextBlock(text: String): String {
        val project = _state.value.generatedProject ?: return ""
        if (!AiRouter.isCodeTask(text)) return ""
        return ProjectContext.codeSystemBlock(ProjectContext.buildProjectContext(project))
    }

    /**
     * Tool-calling loop: the model may answer with ```tool blocks; each
     * one is executed with the phone's own actions and the results are
     * fed back to the model for a final answer in Portuguese. At most
     * 2 rounds of tool calls per user message.
     */
    /** Hora atual "HH:mm" para o Console de Execução. */
    private fun nowTime(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    /** Descrição legível de uma chamada de ferramenta, com o argumento
     * principal real (nome do app, query, URL...). Usada na linha "→"
     * do Console de Execução, antes da ferramenta rodar. */
    private fun describeToolCall(call: ToolCall): String = when (call.name) {
        "open_app" -> "Abrindo ${call.stringArg("appName").orEmpty()}..."
        "list_apps" -> if (call.stringArg("query").isNullOrBlank()) "Listando apps instalados..."
            else "Listando apps: ${call.stringArg("query")}..."
        "set_alarm" -> {
            val h = call.intArg("hour")
            val m = call.intArg("minute")
            if (h != null && m != null) "Criando alarme ${h}:${m.toString().padStart(2, '0')}..."
            else "Criando alarme..."
        }
        "set_reminder" -> "Criando lembrete..."
        "save_fact" -> "Salvando fato..."
        "recall_facts" -> "Buscando fatos salvos..."
        "create_app_draft" -> "Gerando projeto ${call.stringArg("name").orEmpty()}..."
        "web_search" -> "Buscando na web: ${call.stringArg("query").orEmpty()}..."
        "fetch_page" -> "Lendo página..."
        "open_in_browser" -> "Abrindo no navegador..."
        "browse_open" -> "Abrindo no navegador vivo..."
        "browse_read" -> "Lendo a página atual..."
        "browse_tap" -> "Tocando no elemento ${call.intArg("index")}..."
        "browse_type" -> "Digitando no navegador vivo..."
        "browse_navigate" -> "Navegando no navegador vivo..."
        else -> call.name
    }

    /** Console de Execução: registra a linha "→ ..." de uma ferramenta
     * que começou a rodar e devolve o índice dela, para [logToolDone]
     * atualizar a mesma linha quando terminar. */
    private fun logToolStart(call: ToolCall): Int {
        _state.update { it.copy(generationStatus = "Usando ferramenta: ${describeToolCall(call)}") }
        var index = -1
        _state.update { state ->
            index = state.toolLog.size
            state.copy(toolLog = state.toolLog + ToolLogEntry(nowTime(), describeToolCall(call), null))
        }
        return index
    }

    /** Console de Execução: fecha a linha iniciada por [logToolStart]
     * com o resultado real (statusLine do ToolExecutor, sem o prefixo
     * ✓/✗ — o ícone vem do ok na UI). */
    private fun logToolDone(index: Int, ok: Boolean, statusLine: String) {
        val doneText = statusLine.removePrefix("✓ ").removePrefix("✗ ").trim()
        _state.update { state ->
            val logs = state.toolLog.toMutableList()
            if (index in logs.indices) {
                logs[index] = logs[index].copy(time = nowTime(), text = doneText, ok = ok)
            }
            state.copy(toolLog = logs)
        }
    }

    private suspend fun runChatWithTools(
        model: AiModel,
        apiKey: String,
        provider: AiProvider,
        skillSystem: SkillSystem,
        attachmentBlock: String = ""
    ) {
        val extraSystem = skillSystem.base + "\n\n" + skillSystem.tools +
            projectContextBlock(memory.messages.lastOrNull { it.role == "user" }?.text.orEmpty()) +
            attachmentBlock
        // The model that actually answers (may be the free fallback after a 429).
        var answering = ResolvedModel(model, apiKey, provider)
        // Streaming: uma única bolha placeholder cresce na tela enquanto
        // a IA responde; o texto final (sem blocos de ferramenta) a
        // substitui pelo fluxo existente abaixo. Se o provedor cair para
        // o fallback no 429, o mesmo placeholder continua crescendo.
        beginStreaming(answering.model.displayName)
        val onPartial: (String) -> Unit = { partial -> updateStreaming(partial, answering.model.displayName) }
        val (firstResolved, first) = chatWithFallback(
            answering, memory.messages, memory.facts, extraSystem, onPartial
        )
        answering = firstResolved
        val firstReply = first.getOrNull()
        if (firstReply == null) {
            addSynapseErrorMessage(AiRouter.friendlyError(answering.model, first.exceptionOrNull() ?: Exception("erro")))
            return
        }
        val parsed = ToolCallParser.parse(firstReply)
        val visibleFirst = ToolCallParser.stripToolBlocks(firstReply)
        if (parsed.calls.isEmpty()) {
            if (visibleFirst.isNotBlank()) addSynapseMessage(visibleFirst, answering.model.displayName)
            if (parsed.rejected.isNotEmpty()) {
                addSynapseMessage("Não consegui usar uma ferramenta: ${parsed.rejected.joinToString(" ")}")
            }
            return
        }
        val results = mutableListOf<String>()
        for (call in parsed.calls) {
            val logIndex = logToolStart(call)
            val result = toolExecutor.execute(call)
            logToolDone(logIndex, result.ok, result.statusLine)
            addSynapseMessage(result.statusLine)
            results.add("- ${call.name}: ${result.text}")
            if (result.failedDraft != null && result.draftIssues.isNotEmpty()) {
                val fix = attemptCodeFix(
                    result.failedDraft, result.draftIssues.first(), answering.model, answering.apiKey, answering.provider
                )
                addSynapseMessage(fix)
            }
        }
        if (visibleFirst.isNotBlank()) addSynapseMessage(visibleFirst, answering.model.displayName)
        val followUp = ChatMessage(
            "user",
            "Resultados das ferramentas que você pediu:\n${results.joinToString("\n")}\n\n" +
                "Responda ao usuário em português, de forma direta, usando esses resultados. " +
                "Não repita as chamadas de ferramenta."
        )
        val (secondResolved, second) = chatWithFallback(
            answering, memory.messages + followUp, memory.facts, extraSystem, onPartial
        )
        answering = secondResolved
        val secondReply = second.getOrNull()
        if (secondReply == null) {
            addSynapseErrorMessage(AiRouter.friendlyError(answering.model, second.exceptionOrNull() ?: Exception("erro")))
            return
        }
        val parsed2 = ToolCallParser.parse(secondReply)
        if (parsed2.calls.isEmpty()) {
            val visible = ToolCallParser.stripToolBlocks(secondReply)
            if (visible.isNotBlank()) addSynapseMessage(visible, answering.model.displayName)
            return
        }
        // Second round of tool calls: execute once more, no further follow-up.
        val results2 = mutableListOf<String>()
        for (call in parsed2.calls) {
            val logIndex = logToolStart(call)
            val result = toolExecutor.execute(call)
            logToolDone(logIndex, result.ok, result.statusLine)
            addSynapseMessage(result.statusLine)
            results2.add("- ${call.name}: ${result.text}")
        }
        val visible2 = ToolCallParser.stripToolBlocks(secondReply)
        if (visible2.isNotBlank()) addSynapseMessage(visible2, answering.model.displayName)
        else addSynapseMessage("Pronto — executei: ${results2.joinToString("; ")}", answering.model.displayName)
    }

    /**
     * Plan → act → observe loop for multi-step requests. Asks the model
     * for a short numbered plan, executes it step by step (one retry per
     * failed step), shows progress, and asks the model for a final summary.
     * Returns false only when the model produced no usable plan, so the
     * caller can fall back to normal chat.
     */
    private suspend fun runPlanMode(
        model: AiModel,
        apiKey: String,
        provider: AiProvider,
        userText: String,
        skillSystem: SkillSystem,
        attachmentBlock: String = ""
    ): Boolean {
        val planInstruction = projectContextBlock(userText) + attachmentBlock + "\n\n" +
            "PLANO: responda SOMENTE com um plano numerado de no máximo 6 passos " +
            "para cumprir o pedido do usuário. Cada passo é uma chamada de ferramenta no formato " +
            "```tool {\"name\": \"...\", \"args\": {...}}``` (uma por passo) ou uma frase curta. " +
            "Não escreva nada fora da lista numerada."
        val (planResolved, planResult) = chatWithFallback(
            ResolvedModel(model, apiKey, provider),
            memory.messages, memory.facts,
            skillSystem.base + "\n\n" + skillSystem.tools + "\n\n" + planInstruction
        )
        val planText = planResult.getOrNull()
        if (planText == null) {
            addSynapseErrorMessage(AiRouter.friendlyError(planResolved.model, planResult.exceptionOrNull() ?: Exception("erro")))
            return true
        }
        val steps = PlanExecutor.parsePlan(planText)
        if (steps.isEmpty()) return false
        addSynapseMessage("Montei um plano com ${steps.size} passos. Executando…")
        val runStep: suspend (PlanStep) -> StepOutcome = { step ->
            when (step) {
                is PlanStep.Note -> StepOutcome(true, step.text)
                is PlanStep.Tool -> {
                    val result = toolExecutor.execute(step.call)
                    var summary = result.text
                    if (result.failedDraft != null && result.draftIssues.isNotEmpty()) {
                        val fix = attemptCodeFix(
                            result.failedDraft, result.draftIssues.first(), model, apiKey, provider
                        )
                        summary += " $fix"
                    }
                    StepOutcome(result.ok, summary)
                }
            }
        }
        val outcomes = PlanExecutor.execute(
            steps,
            onProgress = { index, total, step ->
                addSynapseMessage("Passo $index/$total: ${step.description}…")
            },
            runStep = runStep
        )
        outcomes.forEachIndexed { index, outcome ->
            if (!outcome.ok) {
                addSynapseMessage("✗ Passo ${index + 1}/${steps.size}: ${outcome.summary}")
            }
        }
        val summaryPrompt = "Resuma em português, em poucas frases, o que foi feito neste plano e " +
            "o que falhou (se algo falhou):\n" +
            outcomes.mapIndexed { index, outcome ->
                "Passo ${index + 1}: ${if (outcome.ok) "ok" else "falhou"} — ${outcome.summary}"
            }.joinToString("\n")
        val (summaryResolved, summary) = chatWithFallback(
            ResolvedModel(model, apiKey, provider),
            memory.messages + ChatMessage("user", summaryPrompt), memory.facts,
            skillSystem.base
        )
        val summaryText = summary.getOrNull()
        if (summaryText != null) {
            addSynapseMessage(ToolCallParser.stripToolBlocks(summaryText), summaryResolved.model.displayName)
        } else {
            addSynapseMessage(
                "Plano executado: ${outcomes.count { it.ok }} de ${outcomes.size} passos concluídos.",
                model.displayName
            )
        }
        return true
    }

    /**
     * Multi-pass research: at most 3 sequential model calls — split the
     * question into sub-questions, answer them, then synthesize one final
     * answer. Returns false only when no sub-questions came back, so the
     * caller can fall back to normal chat.
     */
    private suspend fun runResearchMode(
        model: AiModel,
        apiKey: String,
        provider: AiProvider,
        userText: String,
        skillSystem: SkillSystem,
        attachmentBlock: String = ""
    ): Boolean {
        addSynapseMessage("Pesquisando (passo 1/3)…")
        val (splitResolved, splitResult) = chatWithFallback(
            ResolvedModel(model, apiKey, provider),
            listOf(ChatMessage("user", "Divida esta pergunta em até 3 sub-perguntas numeradas, sem responder ainda: \"$userText\"")),
            memory.facts, skillSystem.base
        )
        val splitText = splitResult.getOrNull()
        if (splitText == null) {
            addSynapseErrorMessage(AiRouter.friendlyError(splitResolved.model, splitResult.exceptionOrNull() ?: Exception("erro")))
            return true
        }
        val subQuestions = PlanExecutor.parseNumberedItems(splitText, 3)
        if (subQuestions.isEmpty()) return false
        addSynapseMessage("Pesquisando (passo 2/3)…")
        // Pergunta de web: busca de verdade antes de responder, para as
        // sub-perguntas serem respondidas com o que está na internet agora
        // (e não só com o que o modelo lembra). Sem chave, sem cadastro.
        val webContext = if (AiRouter.isWebTask(userText)) {
            withContext(Dispatchers.IO) { WebSearch.search(userText).getOrNull() }
                ?.takeIf { it.isNotEmpty() }
                ?.let { results ->
                    "\n\nResultados da busca na web (use-os e cite as fontes quando responder):\n" +
                        results.joinToString("\n") { "- ${it.title} — ${it.url}\n  ${it.snippet}" }
                }.orEmpty()
        } else {
            ""
        }
        val (answerResolved, answerResult) = chatWithFallback(
            ResolvedModel(model, apiKey, provider),
            listOf(
                ChatMessage(
                    "user",
                    "Responda cada uma destas sub-perguntas de forma direta e completa, em português:\n" +
                        subQuestions.mapIndexed { index, question -> "${index + 1}. $question" }.joinToString("\n") +
                        webContext
                )
            ),
            memory.facts, skillSystem.base + attachmentBlock
        )
        val answers = answerResult.getOrNull()
        if (answers == null) {
            addSynapseErrorMessage(AiRouter.friendlyError(answerResolved.model, answerResult.exceptionOrNull() ?: Exception("erro")))
            return true
        }
        addSynapseMessage("Pesquisando (passo 3/3)…")
        val (synthesisResolved, synthesisResult) = chatWithFallback(
            ResolvedModel(model, apiKey, provider),
            listOf(
                ChatMessage(
                    "user",
                    "Junte as respostas abaixo em uma única resposta final, clara e organizada, em português. " +
                        "Pergunta original: \"$userText\"\n\nRespostas:\n$answers"
                )
            ),
            memory.facts, skillSystem.base + attachmentBlock
        )
        val final = synthesisResult.getOrNull()
        if (final == null) {
            addSynapseErrorMessage(AiRouter.friendlyError(synthesisResolved.model, synthesisResult.exceptionOrNull() ?: Exception("erro")))
            return true
        }
        addSynapseMessage(ToolCallParser.stripToolBlocks(final), synthesisResolved.model.displayName)
        return true
    }

    /**
     * One attempt to fix a file that failed the self-check: sends the
     * file and the issue to the model, writes back the corrected file
     * from the fenced block it returns, and re-checks the project.
     */
    private suspend fun attemptCodeFix(
        project: GeneratedProject,
        issue: CheckIssue,
        model: AiModel,
        apiKey: String,
        provider: AiProvider
    ): String {
        val file = File(project.directory, issue.file)
        val content = runCatching { file.readText() }.getOrNull()
            ?: return "Não consegui ler o arquivo ${issue.file} para corrigir."
        // BUG corrigido na v1.5.3: o prompt pedia o arquivo corrigido sem
        // mandar o conteúdo dele — o modelo tinha que adivinhar o código.
        // Agora o arquivo completo vai junto (o Ultra tem 1M de contexto).
        val prompt = "O arquivo ${issue.file} do projeto ${project.appName} tem este problema: ${issue.message}.\n\n" +
            "Conteúdo atual do arquivo:\n```\n$content\n```\n\n" +
            "Devolva o arquivo COMPLETO corrigido dentro de um bloco de código (```), sem escrever nada fora do bloco."
        val (_, fixCall) = chatWithFallback(
            ResolvedModel(model, apiKey, provider),
            listOf(ChatMessage("user", prompt)),
            memory.facts
        )
        val reply = fixCall.getOrNull()
            ?: return "Tentei corrigir ${issue.file}, mas o modelo não respondeu. Problema: ${issue.message}"
        val fixed = SelfCheck.extractFencedCode(reply)
        if (fixed.isNullOrBlank()) {
            return "Tentei corrigir ${issue.file}, mas o modelo não devolveu o arquivo corrigido. Problema: ${issue.message}"
        }
        runCatching { file.writeText(fixed) }.onFailure {
            return "Não consegui salvar a correção de ${issue.file}."
        }
        val recheck = SelfCheck.check(project)
        return if (recheck.passed) {
            "Corrigi ${issue.file} e a verificação passou. O projeto está pronto."
        } else {
            val remaining = recheck.issues.joinToString("; ") { "${it.file}: ${it.message}" }
            "Corrigi ${issue.file}, mas a verificação ainda encontrou problemas: $remaining"
        }
    }

    /** Model chosen by the picker chip, or the router in "Automático" mode. */
    private fun resolveModel(text: String): AiModel? {
        val selected = _state.value.selectedModelId
        if (selected != ModelCatalog.SELECTION_AUTO) {
            return ModelCatalog.byId(selected)
        }
        return AiRouter.chooseAuto(text, settings.hasGeminiKey, settings.hasOpenRouterKey, settings.hasNvidiaKey)
    }

    /** Model picker on the chat screen. "auto" restores automatic routing. */
    fun selectModel(modelId: String) {
        val valid = modelId == ModelCatalog.SELECTION_AUTO || ModelCatalog.byId(modelId) != null
        if (valid) _state.update { it.copy(selectedModelId = modelId) }
    }

    /** User confirmed the call in the in-app dialog. */
    fun confirmCall() {
        val number = _state.value.pendingCallConfirm ?: return
        _state.update { it.copy(pendingCallConfirm = null) }
        viewModelScope.launch(Dispatchers.IO) {
            when (val outcome = phoneActions.startCall(number)) {
                is CallOutcome.NeedsPermission -> _state.update { it.copy(pendingCallPermission = number) }
                is CallOutcome.Started -> addSynapseMessage(outcome.text)
                is CallOutcome.Dialer -> addSynapseMessage(outcome.text)
            }
        }
    }

    fun cancelCall() {
        _state.update { it.copy(pendingCallConfirm = null) }
    }

    /** Result of the runtime permission request for CALL_PHONE. */
    fun onCallPermissionResult(granted: Boolean) {
        val number = _state.value.pendingCallPermission ?: return
        _state.update { it.copy(pendingCallPermission = null) }
        viewModelScope.launch(Dispatchers.IO) {
            if (granted) {
                when (val outcome = phoneActions.startCall(number)) {
                    is CallOutcome.Started -> addSynapseMessage(outcome.text)
                    is CallOutcome.Dialer -> addSynapseMessage(outcome.text)
                    is CallOutcome.NeedsPermission -> addSynapseMessage(phoneActions.openDialer(number).let {
                        (it as? CallOutcome.Dialer)?.text ?: "Não consegui ligar."
                    })
                }
            } else {
                when (val outcome = phoneActions.openDialer(number)) {
                    is CallOutcome.Dialer -> addSynapseMessage(outcome.text)
                    else -> Unit
                }
            }
        }
    }

    /**
     * Exporta backup criptografado (v1.7.3) para o arquivo escolhido no
     * seletor do Android (Downloads, Drive, cartão). A senha é definida
     * pelo Gustavo na tela e nunca é guardada.
     */
    fun exportBackup(uri: Uri, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val snapshot = BackupSnapshot(
                    exportedAt = System.currentTimeMillis(),
                    appVersion = "1.7.3",
                    settings = settings.snapshot(),
                    conversations = memory.backupConversations(),
                    activeConversationId = memory.backupActiveConversationId(),
                    facts = memory.backupFacts(),
                    scheduledItems = ReminderStore.load(getApplication()),
                    customSkills = emptyList()
                )
                val encrypted = BackupCrypto.encrypt(
                    snapshot.toJson().toString().toByteArray(Charsets.UTF_8),
                    password
                )
                val app = getApplication<Application>()
                app.contentResolver.openOutputStream(uri, "wt")?.use { it.write(encrypted) }
                    ?: throw IllegalStateException("sem saída")
                _state.update {
                    it.copy(
                        backupNotice = "Backup criptografado salvo com ${snapshot.conversations.size} conversa(s), " +
                            "${snapshot.facts.size} fato(s) e ${snapshot.keyCount} chave(s). " +
                            "Guarde o arquivo e a senha: sem a senha, ninguém abre o backup, nem o Synapse."
                    )
                }
            } catch (e: IllegalArgumentException) {
                _state.update { it.copy(backupNotice = e.message) }
            } catch (_: Exception) {
                _state.update {
                    it.copy(backupNotice = "Não consegui salvar o backup. Tente de novo e escolha outra pasta.")
                }
            }
        }
    }

    /**
     * Abre e descriptografa o backup escolhido e mostra a prévia.
     * Nada é sobrescrito aqui: só em [confirmRestoreBackup].
     */
    fun openBackup(uri: Uri, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val app = getApplication<Application>()
                val bytes = app.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw BackupCrypto.BackupException("Não consegui ler esse arquivo.")
                if (bytes.size > MAX_BACKUP_BYTES) {
                    throw BackupCrypto.BackupException("Esse arquivo é grande demais para ser um backup do Synapse.")
                }
                val plain = BackupCrypto.decrypt(bytes, password)
                val snapshot = BackupSnapshot.fromJson(
                    org.json.JSONObject(String(plain, Charsets.UTF_8))
                ) ?: throw BackupCrypto.BackupException("O conteúdo não é um backup válido do Synapse.")
                pendingBackup = snapshot
                _state.update {
                    it.copy(
                        backupNotice = null,
                        backupPreview = BackupPreview(
                            exportedAt = snapshot.exportedAt,
                            appVersion = snapshot.appVersion,
                            conversationCount = snapshot.conversations.size,
                            messageCount = snapshot.messageCount,
                            factCount = snapshot.facts.size,
                            keyCount = snapshot.keyCount,
                            scheduledCount = snapshot.scheduledItems.size
                        )
                    )
                }
            } catch (e: BackupCrypto.BackupException) {
                pendingBackup = null
                _state.update { it.copy(backupNotice = e.message, backupPreview = null) }
            } catch (_: Exception) {
                pendingBackup = null
                _state.update {
                    it.copy(
                        backupNotice = "Não consegui abrir o backup. Confira o arquivo e a senha.",
                        backupPreview = null
                    )
                }
            }
        }
    }

    fun cancelRestoreBackup() {
        pendingBackup = null
        _state.update { it.copy(backupPreview = null) }
    }

    /** Sobrescreve chaves, ajustes, memória e histórico com o backup confirmado. */
    fun confirmRestoreBackup() {
        val snapshot = pendingBackup ?: return
        pendingBackup = null
        viewModelScope.launch(Dispatchers.IO) {
            settings.restore(snapshot.settings)
            memory.restoreBackup(
                snapshot.conversations,
                snapshot.activeConversationId,
                snapshot.facts
            )
            ReminderStore.restoreAll(getApplication(), snapshot.scheduledItems)
            refreshConversationState()
            _state.update {
                it.copy(
                    facts = memory.facts,
                    hasGeminiKey = settings.hasGeminiKey,
                    hasOpenRouterKey = settings.hasOpenRouterKey,
                    hasNvidiaKey = settings.hasNvidiaKey,
                    neonUrl = settings.neonDatabaseUrl,
                    realMode = settings.realMode,
                    autoSkills = settings.autoSkills,
                    darkTheme = settings.darkTheme,
                    keyBannerDismissed = false,
                    backupPreview = null,
                    backupNotice = "Backup restaurado: ${snapshot.conversations.size} conversa(s), " +
                        "${snapshot.facts.size} fato(s) e ${snapshot.keyCount} chave(s) de volta."
                )
            }
        }
    }


    fun saveSettings(
        geminiKey: String,
        neonUrl: String,
        clearKey: Boolean,
        openRouterKey: String = "",
        clearOpenRouterKey: Boolean = false,
        nvidiaKey: String = "",
        clearNvidiaKey: Boolean = false
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            when {
                clearKey -> settings.clearKey()
                geminiKey.isNotBlank() -> settings.geminiApiKey = geminiKey
                // Blank key field with no "clear" tick keeps the saved key.
            }
            when {
                clearOpenRouterKey -> settings.clearOpenRouterKey()
                openRouterKey.isNotBlank() -> settings.openRouterApiKey = openRouterKey
            }
            // BUG corrigido na v1.5.3: os parâmetros nvidiaKey/clearNvidiaKey
            // eram recebidos mas nunca salvos — a chave digitada em Ajustes
            // era descartada e o Nemotron via NVIDIA nunca ativava.
            when {
                clearNvidiaKey -> settings.clearNvidiaKey()
                nvidiaKey.isNotBlank() -> settings.nvidiaApiKey = nvidiaKey
            }
            settings.neonDatabaseUrl = neonUrl
            _state.update {
                it.copy(
                    hasGeminiKey = settings.hasGeminiKey,
                    hasOpenRouterKey = settings.hasOpenRouterKey,
                    hasNvidiaKey = settings.hasNvidiaKey,
                    neonUrl = settings.neonDatabaseUrl
                )
            }
            val keys = listOfNotNull(
                "Gemini".takeIf { settings.hasGeminiKey },
                "OpenRouter".takeIf { settings.hasOpenRouterKey },
                "NVIDIA".takeIf { settings.hasNvidiaKey }
            )
            addSynapseMessage(
                if (keys.isNotEmpty()) "Ajustes salvos. Chave(s) guardada(s) só neste celular: ${keys.joinToString(" e ")}."
                else "Ajustes salvos. Sem chave da IA, o chat continua funcionando para comandos e ações no celular."
            )
        }
    }

    fun removeFact(fact: String) {
        viewModelScope.launch(Dispatchers.IO) {
            memory.removeFact(fact)
            _state.update { it.copy(facts = memory.facts) }
        }
    }

    fun clearMemory() {
        viewModelScope.launch(Dispatchers.IO) {
            memory.clearAll()
            refreshConversationState()
            _state.update {
                it.copy(
                    messages = listOf(ChatMessage("synapse", "Memória apagada. Pode começar de novo.")),
                    facts = emptyList()
                )
            }
        }
    }

    fun generateApp(appName: String, packageName: String, description: String) {
        if (appName.isBlank() || packageName.isBlank()) return
        _state.update { it.copy(isGenerating = true) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                generateAppInternal(appName, packageName, description)
            } catch (e: Exception) {
                // Uma falha na geração ou na verificação nunca pode derrubar o app:
                // mostra o erro no chat e libera o botão para tentar de novo.
                _state.update { it.copy(isGenerating = false) }
                addSynapseErrorMessage(
                    "Não consegui gerar o projeto: ${e.message ?: "erro desconhecido"}. " +
                        "Tenta de novo ou me diz o que apareceu."
                )
            }
        }
    }

    private suspend fun generateAppInternal(appName: String, packageName: String, description: String) {
            val project = projectGenerator.generate(appName.trim(), packageName.trim().lowercase(), description.trim())
            _state.update { it.copy(generatedProject = project, isGenerating = false) }
            val check = SelfCheck.check(project)
            if (check.passed) {
                addSynapseMessage(
                    "Projeto \"${project.appName}\" gerado no celular, com ${project.files.size} arquivos. " +
                        "Verificação automática: passou (todos os arquivos existem e o código está equilibrado). " +
                        "Veja os passos em Projetos e criar app, no menu de 3 riscos para enviar ao GitHub e compilar na nuvem."
                )
                return
            }
            val issueText = check.issues.joinToString("; ") { "${it.file}: ${it.message}" }
            // One attempt to fix with the model, if a key is configured.
            val resolved = resolveModelAndKey("corrija o código deste app", silent = true)
            if (resolved == null) {
                addSynapseMessage(
                    "Projeto \"${project.appName}\" gerado com ${project.files.size} arquivos, mas a verificação encontrou problemas: $issueText. " +
                        "Configure uma chave em Ajustes para eu tentar corrigir, ou revise os arquivos em Projetos e criar app, no menu de 3 riscos."
                )
                return
            }
            val fix = attemptCodeFix(
                project, check.issues.first(), resolved.model, resolved.apiKey, resolved.provider
            )
            addSynapseMessage(
                "Projeto \"${project.appName}\" gerado com ${project.files.size} arquivos. " +
                    "Verificação encontrou: $issueText. $fix"
            )
    }

    /**
     * Streaming (Tarefa 1): o placeholder da resposta vive SÓ no _state —
     * nunca vai para o MemoryStore. Cada onPartial atualiza o texto dele
     * (identificado pelo carimbo de tempo); se um refresh de _state a
     * partir da memória o tiver descartado (ex.: aviso de fallback de
     * cota), o próximo parcial o reanexa com o texto atual. Quando a
     * resposta final chega, addSynapseMessage() recarrega _state a partir
     * da memória e o placeholder some, dando lugar à mensagem final.
     */
    private var streamingStamp = 0L

    private fun beginStreaming(modelLabel: String) {
        streamingStamp = System.currentTimeMillis()
        streamingText = ""
        lastStreamingUiUpdate = 0L
        val placeholder = ChatMessage("synapse", "", time = streamingStamp, model = modelLabel)
        _state.update {
            it.copy(messages = it.messages + placeholder, generationStatus = "Pensando…")
        }
    }

    private fun updateStreaming(partial: String, modelLabel: String) {
        if (streamingStamp == 0L || !_state.value.isSending) return
        streamingText = partial
        // v1.7.0: no máximo ~12 atualizações de tela por segundo no
        // streaming; o texto final sempre substitui o placeholder.
        val now = System.currentTimeMillis()
        if (now - lastStreamingUiUpdate < 80L) return
        lastStreamingUiUpdate = now
        _state.update { state ->
            val msgs = state.messages
            val idx = msgs.indexOfLast { it.time == streamingStamp && it.role == "synapse" }
            if (idx >= 0) {
                val updated = msgs.toMutableList()
                updated[idx] = updated[idx].copy(text = partial, model = modelLabel)
                state.copy(messages = updated, generationStatus = "Escrevendo…")
            } else {
                state.copy(
                    messages = msgs + ChatMessage("synapse", partial, time = streamingStamp, model = modelLabel),
                    generationStatus = "Escrevendo…"
                )
            }
        }
    }

    private suspend fun addMessage(message: ChatMessage) {
        withContext(Dispatchers.IO) {
            // Consecutive identical system messages (ex.: "Ajustes salvos"
            // tapped twice in a row) collapse into one bubble instead of
            // repeating in the chat. User messages are never deduped.
            val last = memory.messages.lastOrNull()
            if (message.role == "synapse" && last?.role == "synapse" && last.text == message.text) {
                return@withContext
            }
            memory.addMessage(message)
        }
        refreshConversationState()
    }

    private suspend fun addSynapseMessage(text: String) {
        addMessage(ChatMessage("synapse", text))
    }

    /** Error replies (quota, invalid key, model not found): rendered as an error card, not a plain bubble. */
    private suspend fun addSynapseErrorMessage(text: String) {
        streamingText = ""
        addMessage(ChatMessage("synapse", text, isError = true))
    }

    private suspend fun addSynapseMessage(text: String, modelLabel: String) {
        streamingText = ""
        // Model replies carry the skills auto-activated for this turn.
        val skillsLabel = currentTurnSkills.joinToString(" • ") { it.name }
        addMessage(ChatMessage("synapse", text, model = modelLabel, skills = skillsLabel))
    }
}
