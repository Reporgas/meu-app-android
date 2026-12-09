package com.meuapp.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.meuapp.SynapseViewModel
import com.meuapp.Tab
import com.meuapp.actions.AppLauncher
import com.meuapp.actions.InstalledApp
import com.meuapp.ai.ModelCatalog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SynapseApp(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Synapse  •  v1.4") })
        },
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TabButton("Conversa", state.tab == Tab.CHAT, Modifier.weight(1f)) { viewModel.setTab(Tab.CHAT) }
                TabButton("Apps", state.tab == Tab.APPS, Modifier.weight(1f)) { viewModel.setTab(Tab.APPS) }
                TabButton("Criar", state.tab == Tab.CREATE, Modifier.weight(1f)) { viewModel.setTab(Tab.CREATE) }
                TabButton("Skills", state.tab == Tab.SKILLS, Modifier.weight(1f)) { viewModel.setTab(Tab.SKILLS) }
                TabButton("Navegador", state.tab == Tab.BROWSER, Modifier.weight(1f)) { viewModel.setTab(Tab.BROWSER) }
                TabButton("Ajustes", state.tab == Tab.SETTINGS, Modifier.weight(1f)) { viewModel.setTab(Tab.SETTINGS) }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (state.tab) {
                Tab.CHAT -> ChatScreen(viewModel)
                Tab.APPS -> AppsScreen(viewModel)
                Tab.CREATE -> CreateScreen(viewModel)
                Tab.SKILLS -> SkillsScreen(viewModel)
                Tab.BROWSER -> LiveBrowserScreen(viewModel)
                Tab.SETTINGS -> SettingsScreen(viewModel)
            }
        }
        // Sensitive action: the call is only placed after the user confirms here.
        state.pendingCallConfirm?.let { number ->
            AlertDialog(
                onDismissRequest = { viewModel.cancelCall() },
                title = { Text("Confirmar ligação") },
                text = { Text("Ligar para $number?") },
                confirmButton = {
                    TextButton(onClick = { viewModel.confirmCall() }) { Text("Ligar") }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.cancelCall() }) { Text("Cancelar") }
                }
            )
        }
    }
}

@Composable
private fun TabButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = modifier) { Text(label) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) { Text(label) }
    }
}

@Composable
private fun ChatScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val callPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.onCallPermissionResult(granted) }

    LaunchedEffect(state.pendingCallPermission) {
        val number = state.pendingCallPermission
        if (number != null) {
            callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
        }
    }
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(
            "Prioridade: abrir apps e executar ações. Toque em \"Abrir app\" para escolher um app instalado, " +
                "ou me peça no chat, por exemplo: \"abre o WhatsApp e depois liga para a Maria\"."
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { viewModel.setTab(Tab.APPS) }) { Text("Abrir app") }
            OutlinedButton(onClick = { input = "alarme às " }) { Text("Alarme") }
            OutlinedButton(onClick = { input = "lembre-me de  em 10 minutos" }) { Text("Lembrete") }
            OutlinedButton(onClick = { input = "ligar para " }) { Text("Ligar") }
            OutlinedButton(onClick = { viewModel.setTab(Tab.BROWSER) }) { Text("Navegador") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Model picker: Automático (router) or one specific model.
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for ((modelId, label) in ModelCatalog.pickerChips) {
                val selected = state.selectedModelId == modelId
                if (selected) {
                    Button(onClick = { viewModel.selectModel(modelId) }) { Text(label) }
                } else {
                    OutlinedButton(onClick = { viewModel.selectModel(modelId) }) { Text(label) }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.messages) { message ->
                val prefix = if (message.role == "user") "Você: " else "Synapse: "
                Column {
                    Text(prefix + message.text)
                    if (message.role == "synapse" && message.model.isNotBlank()) {
                        Text("— via ${message.model}")
                        Text(
                            if (message.skills.isNotBlank()) "Skills: ${message.skills}"
                            else "Skills: nenhuma específica"
                        )
                    }
                }
            }
            if (state.isSending) {
                item { Text("Synapse: pensando…") }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Digite aqui…") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    viewModel.sendMessage(input)
                    input = ""
                },
                enabled = !state.isSending
            ) { Text("Enviar") }
        }
        if (!state.hasGeminiKey && !state.hasOpenRouterKey) {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Sem chave da IA: o chat responde comandos e ações no celular. Coloque uma chave em Ajustes para conversar com a IA.")
        }
    }
}

@Composable
private fun AppsScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var query by remember { mutableStateOf("") }
    var openName by remember { mutableStateOf("") }
    val filtered = state.installedApps.filter { app ->
        query.isEmpty() || AppLauncher.normalize(app.label).contains(AppLauncher.normalize(query)) ||
            AppLauncher.normalize(app.packageName).contains(AppLauncher.normalize(query))
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text("Apps instalados — toque em Abrir para executar. O Synapse só abre o app, como se você tivesse tocado no ícone dele.")
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = openName,
            onValueChange = { openName = it },
            placeholder = { Text("Nome do app para abrir") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Button(onClick = { viewModel.openAppByName(openName) }, enabled = openName.isNotBlank()) {
            Text("Abrir app por nome")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Buscar na lista…") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(filtered) { app: InstalledApp ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(app.label, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { viewModel.openAppPackage(app.packageName, app.label) }) {
                        Text("Abrir")
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var appName by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("com.meuapp.novo") }
    var description by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text("Criar app: descreva o app e o Synapse gera um projeto Android inicial no celular.")
        Spacer(modifier = Modifier.height(8.dp))
        TextField(value = appName, onValueChange = { appName = it }, placeholder = { Text("Nome do app") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(6.dp))
        TextField(value = packageName, onValueChange = { packageName = it }, placeholder = { Text("Pacote (ex.: com.meuapp.novo)") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(6.dp))
        TextField(
            value = description,
            onValueChange = { description = it },
            placeholder = { Text("Descrição do app") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { viewModel.generateApp(appName, packageName, description) },
            enabled = appName.isNotBlank() && packageName.isNotBlank() && !state.isGenerating
        ) { Text(if (state.isGenerating) "Gerando…" else "Gerar projeto") }
        state.generatedProject?.let { project ->
            Spacer(modifier = Modifier.height(12.dp))
            Text("Projeto gerado em: ${project.directory.absolutePath}")
            Text("Arquivos: ${project.files.size}")
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(project.files) { file -> Text("• $file") }
            }
            Text(
                "Para compilar e instalar:\n" +
                    "1. Crie um repositório no GitHub.\n" +
                    "2. Envie todos os arquivos gerados para a branch main.\n" +
                    "3. O GitHub Actions compila o APK na nuvem (o celular não compila sozinho).\n" +
                    "4. Baixe o APK em Actions → Artifacts e instale no celular."
            )
        }
    }
}

@Composable
private fun SkillsScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text("Skills (${state.skills.size}) — ativação automática")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "O Synapse escolhe sozinho as skills certas para cada pedido, pelo que você escreveu — " +
                "no máximo 2 por resposta. Não há nada para ligar ou desligar por skill: " +
                "quando o assunto é bug, entra a depuração; quando é revisar código, entra a revisão; " +
                "quando é uma ideia, entra a validação. O Modo Real (falar direto, sem bajulação) " +
                "fica sempre ligado por padrão e se controla em Ajustes."
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.skills) { skill ->
                Column {
                    Text("${skill.name} — ${skill.category}")
                    Text(skill.description)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Licenças: as skills são adaptações de projetos abertos no GitHub (MIT e Apache 2.0), " +
                "com a fonte anotada em cada arquivo. As skills Market Research e Product Analytics " +
                "(borghei/Claude-Skills, MIT + Commons Clause) podem ser usadas dentro do Synapse, " +
                "mas não podem ser vendidas nem oferecidas como serviço pago."
        )
    }
}

@Composable
private fun SettingsScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var keyText by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var clearKey by remember { mutableStateOf(false) }
    var openRouterText by remember { mutableStateOf("") }
    var showOpenRouterKey by remember { mutableStateOf(false) }
    var clearOpenRouterKey by remember { mutableStateOf(false) }
    var neonText by remember(state.neonUrl) { mutableStateOf(state.neonUrl) }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text("Ajustes")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Chave do Gemini: " + if (state.hasGeminiKey) "configurada" else "não configurada")
        Text("Libera o Gemini 4 Neon (melhor para código) e o Hydrogen (rápido). Pegue uma grátis em Google AI Studio (aistudio.google.com).")
        TextField(
            value = keyText,
            onValueChange = { keyText = it },
            placeholder = { Text("Cole a chave do Gemini aqui") },
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Row {
            Checkbox(checked = showKey, onCheckedChange = { showKey = it })
            Text("Mostrar chave")
        }
        Row {
            Checkbox(checked = clearKey, onCheckedChange = { clearKey = it })
            Text("Apagar a chave salva")
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Chave do OpenRouter: " + if (state.hasOpenRouterKey) "configurada" else "não configurada")
        Text("Uma só chave libera Claude, GPT, DeepSeek, Kimi, GLM e Grok. Modelos marcados como \"Grátis\" funcionam numa conta grátis, sem cartão; os pagos usam créditos da conta. Crie a conta em openrouter.ai.")
        TextField(
            value = openRouterText,
            onValueChange = { openRouterText = it },
            placeholder = { Text("Cole a chave do OpenRouter aqui (sk-or-…)") },
            visualTransformation = if (showOpenRouterKey) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Row {
            Checkbox(checked = showOpenRouterKey, onCheckedChange = { showOpenRouterKey = it })
            Text("Mostrar chave")
        }
        Row {
            Checkbox(checked = clearOpenRouterKey, onCheckedChange = { clearOpenRouterKey = it })
            Text("Apagar a chave salva")
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("URL do Neon (opcional, para memória na nuvem no futuro — pode deixar vazio):")
        TextField(
            value = neonText,
            onValueChange = { neonText = it },
            placeholder = { Text("URL do banco Neon (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            viewModel.saveSettings(keyText, neonText, clearKey, openRouterText, clearOpenRouterKey)
            keyText = ""
            clearKey = false
            openRouterText = ""
            clearOpenRouterKey = false
        }) { Text("Salvar ajustes") }
        Spacer(modifier = Modifier.height(8.dp))
        Text("As chaves ficam guardadas só neste celular, em armazenamento criptografado, e só são enviadas do celular para a API de cada provedor. Elas nunca vão para o código nem para nenhum repositório.")
        Spacer(modifier = Modifier.height(12.dp))
        Text("Modo Real e Skills automáticas")
        Row {
            Checkbox(checked = state.realMode, onCheckedChange = { viewModel.setRealMode(it) })
            Text("Modo Real: respondo direto, sem bajulação, e digo quando uma ideia está errada. Ligado por padrão.")
        }
        Row {
            Checkbox(checked = state.autoSkills, onCheckedChange = { viewModel.setAutoSkills(it) })
            Text("Skills automáticas: o Synapse escolhe sozinho as skills certas para cada pedido (no máximo 2 por resposta). Ligado por padrão.")
        }
        Text("Não há botão para ligar ou desligar cada skill: a ativação é automática. A lista completa está na aba Skills.")
        Spacer(modifier = Modifier.height(12.dp))
        Text("Memória (fatos guardados no celular):")
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(state.facts) { fact ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(fact, modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.removeFact(fact) }) { Text("Excluir") }
                }
            }
        }
        OutlinedButton(onClick = { viewModel.clearMemory() }) { Text("Apagar toda a memória") }
        Spacer(modifier = Modifier.height(8.dp))
        Text("O Synapse executa ações com as permissões que você conceder, sem root. Algumas ações abrem a tela do sistema para você confirmar. Ele não controla o celular inteiro.")
    }
}
