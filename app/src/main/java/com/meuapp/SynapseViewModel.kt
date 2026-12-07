package com.meuapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.meuapp.actions.AppLauncher
import com.meuapp.actions.CallOutcome
import com.meuapp.actions.CommandParser
import com.meuapp.actions.ParsedAction
import com.meuapp.actions.PhoneActions
import com.meuapp.ai.GeminiClient
import com.meuapp.createapp.GeneratedProject
import com.meuapp.createapp.ProjectGenerator
import com.meuapp.data.ChatMessage
import com.meuapp.data.MemoryStore
import com.meuapp.data.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Tab { CHAT, APPS, CREATE, SETTINGS }

data class SynapseUiState(
    val messages: List<ChatMessage> = emptyList(),
    val facts: List<String> = emptyList(),
    val isSending: Boolean = false,
    val tab: Tab = Tab.CHAT,
    val hasGeminiKey: Boolean = false,
    val neonUrl: String = "",
    val installedApps: List<com.meuapp.actions.InstalledApp> = emptyList(),
    val pendingCallConfirm: String? = null,
    val pendingCallPermission: String? = null,
    val generatedProject: GeneratedProject? = null,
    val isGenerating: Boolean = false
)

class SynapseViewModel(application: Application) : AndroidViewModel(application) {

    private val memory = MemoryStore(application)
    private val settings = SettingsStore(application)
    private val gemini = GeminiClient()
    private val appLauncher = AppLauncher(application)
    private val phoneActions = PhoneActions(application)
    private val projectGenerator = ProjectGenerator(application)

    private val _state = MutableStateFlow(SynapseUiState())
    val state: StateFlow<SynapseUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            memory.load()
            val welcome = if (memory.messages.isEmpty()) {
                listOf(
                    ChatMessage(
                        "synapse",
                        "Olá! Eu sou o Synapse. Minha prioridade é abrir apps e executar ações para você — é só me pedir, por exemplo: \"abre o WhatsApp\".\n\n" +
                            "Também faço alarme, lembrete e ligação (a ligação eu sempre confirmo com você antes). " +
                            "Para conversar com a IA, configure sua chave do Gemini em Ajustes. Sem a chave, eu continuo funcionando para comandos e ações no celular."
                    )
                )
            } else {
                memory.messages
            }
            _state.update {
                it.copy(
                    messages = welcome,
                    facts = memory.facts,
                    hasGeminiKey = settings.hasGeminiKey,
                    neonUrl = settings.neonDatabaseUrl
                )
            }
            refreshApps()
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

    fun sendMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _state.value.isSending) return
        viewModelScope.launch {
            addMessage(ChatMessage("user", text))
            _state.update { it.copy(isSending = true) }

            // Local commands run first — they work with or without an AI key.
            val parts = CommandParser.splitChained(text)
            val replies = mutableListOf<String>()
            var needsAi = true
            for (part in parts) {
                val action = CommandParser.parse(part)
                if (action is ParsedAction.Unknown) continue
                needsAi = false
                when (action) {
                    is ParsedAction.OpenApp -> replies.add(appLauncher.openByName(action.appName))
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
                _state.update { it.copy(isSending = false) }
                return@launch
            }

            if (!needsAi) {
                _state.update { it.copy(isSending = false) }
                return@launch
            }

            if (!settings.hasGeminiKey) {
                addSynapseMessage(
                    "Ainda não configurei uma chave da IA, então não consigo responder como assistente de conversa. " +
                        "Você pode colocar sua chave do Gemini em Ajustes — ela fica só no seu celular. " +
                        "Enquanto isso, posso abrir apps e executar ações: tente \"abre o WhatsApp\" ou veja a aba Apps."
                )
                _state.update { it.copy(isSending = false) }
                return@launch
            }

            val result = gemini.generate(settings.geminiApiKey, memory.messages, text, memory.facts)
            result.onSuccess { addSynapseMessage(it) }
                .onFailure { addSynapseMessage(it.message ?: "Não consegui responder agora.") }
            _state.update { it.copy(isSending = false) }
        }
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

    fun saveSettings(geminiKey: String, neonUrl: String, clearKey: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            when {
                clearKey -> settings.clearKey()
                geminiKey.isNotBlank() -> settings.geminiApiKey = geminiKey
                // Blank key field with no "clear" tick keeps the saved key.
            }
            settings.neonDatabaseUrl = neonUrl
            _state.update { it.copy(hasGeminiKey = settings.hasGeminiKey, neonUrl = settings.neonDatabaseUrl) }
            addSynapseMessage(
                if (settings.hasGeminiKey) "Ajustes salvos. Chave guardada só neste celular."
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
            val project = projectGenerator.generate(appName.trim(), packageName.trim().lowercase(), description.trim())
            _state.update { it.copy(generatedProject = project, isGenerating = false) }
            addSynapseMessage(
                "Projeto \"${project.appName}\" gerado no celular, com ${project.files.size} arquivos. " +
                    "Veja os passos na aba Criar app para enviar ao GitHub e compilar na nuvem."
            )
        }
    }

    private suspend fun addMessage(message: ChatMessage) {
        withContext(Dispatchers.IO) { memory.addMessage(message) }
        _state.update { it.copy(messages = memory.messages.toList()) }
    }

    private suspend fun addSynapseMessage(text: String) {
        addMessage(ChatMessage("synapse", text))
    }
}
