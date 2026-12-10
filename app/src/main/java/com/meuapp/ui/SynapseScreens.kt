package com.meuapp.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.meuapp.SynapseViewModel
import com.meuapp.Tab
import com.meuapp.actions.AppLauncher
import com.meuapp.actions.InstalledApp
import com.meuapp.ai.ModelCatalog
import com.meuapp.data.ChatMessage

/**
 * Estrutura v1.5.5 ("Central de Comando" + Nemotron Ultra + Agir por Gustavo + anexo de arquivo no chat + tema claro/escuro).
 *
 * - Primeira tela é o Início: status (chaves, Modo Real, skills) e ações
 *   rápidas. Depois, 5 destinos na barra inferior, sempre com ícone e
 *   nome curto: Início, Chat, Apps, Criar, Web.
 * - Ajustes saíram da barra inferior: abre pela engrenagem no topo.
 * - Skills não é mais uma aba: a lista completa fica dentro de Ajustes.
 * - Visual sóbrio: sem gradiente, sem brilho, sem emoji decorativo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SynapseApp(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Synapse • v1.5.8") },
                actions = {
                    if (state.tab != Tab.SETTINGS) {
                        IconButton(onClick = { viewModel.setTab(Tab.SETTINGS) }) {
                            Icon(Icons.Filled.Settings, contentDescription = "Ajustes")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = state.tab == Tab.HOME,
                    onClick = { viewModel.setTab(Tab.HOME) },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Início") }
                )
                NavigationBarItem(
                    selected = state.tab == Tab.CHAT,
                    onClick = { viewModel.setTab(Tab.CHAT) },
                    icon = { Icon(Icons.Filled.ChatBubble, contentDescription = null) },
                    label = { Text("Chat") }
                )
                NavigationBarItem(
                    selected = state.tab == Tab.APPS,
                    onClick = { viewModel.setTab(Tab.APPS) },
                    icon = { Icon(Icons.Filled.Apps, contentDescription = null) },
                    label = { Text("Apps") }
                )
                NavigationBarItem(
                    selected = state.tab == Tab.CREATE,
                    onClick = { viewModel.setTab(Tab.CREATE) },
                    icon = { Icon(Icons.Filled.Build, contentDescription = null) },
                    label = { Text("Criar") }
                )
                NavigationBarItem(
                    selected = state.tab == Tab.BROWSER,
                    onClick = { viewModel.setTab(Tab.BROWSER) },
                    icon = { Icon(Icons.Filled.Public, contentDescription = null) },
                    label = { Text("Web") }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Transição entre abas: fade + slide curto conforme a direção
            // (origem < destino entra pela direita; contrário, pela esquerda).
            AnimatedContent(
                targetState = state.tab,
                transitionSpec = {
                    val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                    (fadeIn(animationSpec = tween(220)) +
                        slideInHorizontally(animationSpec = tween(220)) { it / 12 * direction }) togetherWith
                        fadeOut(animationSpec = tween(150))
                },
                label = "tab",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
                when (tab) {
                    Tab.HOME -> HomeScreen(viewModel)
                    Tab.CHAT -> ChatScreen(viewModel)
                    Tab.APPS -> AppsScreen(viewModel)
                    Tab.CREATE -> CreateScreen(viewModel)
                    Tab.BROWSER -> LiveBrowserScreen(viewModel)
                    Tab.SETTINGS -> SettingsScreen(viewModel)
                }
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

// ---------------------------------------------------------------------------
// Início
// ---------------------------------------------------------------------------

@Composable
private fun HomeScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var showAlarmDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Status", style = MaterialTheme.typography.titleMedium)
                StatusRow("IA NVIDIA (Nemotron)", if (state.hasNvidiaKey) "chave configurada" else "sem chave", state.hasNvidiaKey)
                StatusRow("IA Gemini", if (state.hasGeminiKey) "chave configurada" else "sem chave", state.hasGeminiKey)
                StatusRow("IA OpenRouter", if (state.hasOpenRouterKey) "chave configurada" else "sem chave", state.hasOpenRouterKey)
                StatusRow("Modo Real", if (state.realMode) "ligado" else "desligado", state.realMode)
                StatusRow(
                    "Skills automáticas",
                    if (state.autoSkills) "${state.skills.size} skills ativas" else "desligadas",
                    state.autoSkills
                )
            }
        }

        if (!state.hasGeminiKey && !state.hasOpenRouterKey && !state.hasNvidiaKey) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Sem chave de IA", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Sem chave, o chat responde comandos e ações no celular. " +
                            "Com uma chave, você conversa com a IA: NVIDIA (grátis, em build.nvidia.com, libera o Nemotron, melhor gratuito para código), " +
                            "Gemini (grátis, no Google AI Studio) ou OpenRouter (uma só chave libera Claude, GPT, Nemotron, Muse Ember e mais).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = { viewModel.setTab(Tab.SETTINGS) }) {
                        Text("Configurar em Ajustes")
                    }
                }
            }
        }

        Text("Ações rápidas", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionCard(
                "Abrir app", Icons.Filled.Apps, Modifier.weight(1f)
            ) { viewModel.setTab(Tab.APPS) }
            QuickActionCard(
                "Alarme", Icons.Filled.Alarm, Modifier.weight(1f)
            ) { showAlarmDialog = true }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionCard(
                "Lembrete", Icons.Filled.Notifications, Modifier.weight(1f)
            ) { showReminderDialog = true }
            QuickActionCard(
                "Web", Icons.Filled.Public, Modifier.weight(1f)
            ) { viewModel.setTab(Tab.BROWSER) }
        }

        Text("Atividade recente", style = MaterialTheme.typography.titleMedium)
        val recent = state.messages.takeLast(3).reversed()
        if (recent.isEmpty()) {
            Text(
                "Nada ainda — peça algo no Chat.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            for (message in recent) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        if (message.role == "user") "Você" else "Synapse",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        message.text.take(160),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        TextButton(onClick = { viewModel.setTab(Tab.CHAT) }) { Text("Abrir conversa") }
    }

    if (showAlarmDialog) {
        AlarmDialog(
            onDismiss = { showAlarmDialog = false },
            onConfirm = { hour, minute, label ->
                viewModel.createAlarm(hour, minute, label)
                showAlarmDialog = false
            }
        )
    }
    if (showReminderDialog) {
        ReminderDialog(
            onDismiss = { showReminderDialog = false },
            onConfirm = { text, minutes ->
                viewModel.createReminder(text, minutes)
                showReminderDialog = false
            }
        )
    }
}

@Composable
private fun StatusRow(label: String, value: String, ok: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(8.dp).clip(CircleShape)
                    .background(
                        if (ok) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionCard(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(88.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun AlarmDialog(onDismiss: () -> Unit, onConfirm: (Int, Int, String) -> Unit) {
    var hour by remember { mutableStateOf("7") }
    var minute by remember { mutableStateOf("30") }
    var label by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novo alarme") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextField(
                        value = hour,
                        onValueChange = { hour = it.filter(Char::isDigit).take(2) },
                        label = { Text("Hora") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextField(
                        value = minute,
                        onValueChange = { minute = it.filter(Char::isDigit).take(2) },
                        label = { Text("Minuto") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                TextField(
                    value = label,
                    onValueChange = { label = it },
                    placeholder = { Text("Nome do alarme (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error.isNotBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val h = hour.toIntOrNull()
                val m = minute.toIntOrNull()
                if (h == null || h !in 0..23 || m == null || m !in 0..59) {
                    error = "Hora inválida. Use hora de 0 a 23 e minuto de 0 a 59."
                    return@TextButton
                }
                onConfirm(h, m, label.trim())
            }) { Text("Criar alarme") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun ReminderDialog(onDismiss: () -> Unit, onConfirm: (String, Int) -> Unit) {
    var text by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("10") }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novo lembrete") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Do que você quer lembrar?") },
                    modifier = Modifier.fillMaxWidth()
                )
                TextField(
                    value = minutes,
                    onValueChange = { minutes = it.filter(Char::isDigit).take(4) },
                    label = { Text("Daqui a quantos minutos") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error.isNotBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val delay = minutes.toIntOrNull()
                if (text.isBlank()) {
                    error = "Escreva do que você quer lembrar."
                    return@TextButton
                }
                if (delay == null || delay <= 0) {
                    error = "Informe os minutos (maior que zero)."
                    return@TextButton
                }
                onConfirm(text.trim(), delay)
            }) { Text("Criar lembrete") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

// ---------------------------------------------------------------------------
// Chat
// ---------------------------------------------------------------------------

/** Tamanho de arquivo em português, para o chip do anexo (v1.5.4). */
private fun formatFileSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    if (bytes < 1024 * 1024) return "${bytes / 1024} KB"
    return "%.1f MB".format(bytes.toDouble() / (1024 * 1024))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var input by remember { mutableStateOf("") }
    // Micro-feedback da barra de input: borda animada no foco, botão
    // Enviar com scale ao pressionar e alpha quando desabilitado.
    var inputFocused by remember { mutableStateOf(false) }
    val sendInteractionSource = remember { MutableInteractionSource() }
    val sendPressed by sendInteractionSource.collectIsPressedAsState()
    val sendScale by animateFloatAsState(
        targetValue = if (sendPressed) 0.92f else 1f,
        animationSpec = spring(),
        label = "sendScale"
    )
    val sendEnabled = !state.isSending && input.isNotBlank()
    val sendAlpha by animateFloatAsState(
        targetValue = if (sendEnabled) 1f else 0.5f,
        label = "sendAlpha"
    )
    val inputBorderColor by animateColorAsState(
        targetValue = if (inputFocused) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outline,
        label = "inputBorder"
    )
    val listState = rememberLazyListState()

    val callPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.onCallPermissionResult(granted) }

    // Anexo de arquivo (v1.5.4): o seletor do Android (GetContent) não
    // precisa de permissão nova — ele libera a leitura só do arquivo
    // escolhido. O tipo e o tamanho são validados no ViewModel.
    val attachLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) viewModel.attachFile(uri)
    }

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

    Column(modifier = Modifier.fillMaxSize()) {
        // 1. Seletor de modelo, compacto, logo abaixo do topo.
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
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
            // Espaço no fim da rolagem para o último chip nunca ficar cortado na borda.
            Spacer(modifier = Modifier.width(12.dp))
        }
        // 2. Aviso de "sem chave" — pode ser dispensado, não é rodapé fixo.
        if (!state.hasGeminiKey && !state.hasOpenRouterKey && !state.hasNvidiaKey && !state.keyBannerDismissed) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Sem chave de IA: o chat responde comandos e ações no celular. " +
                        "Configure uma chave em Ajustes para conversar com a IA.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { viewModel.dismissKeyBanner() }) { Text("OK") }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        // 3. Mensagens no meio.
        // O indicador de digitação só aparece enquanto a IA responde E
        // a última mensagem ainda não é uma resposta com texto crescendo.
        val lastMessage = state.messages.lastOrNull()
        val showTyping = state.isSending &&
            !(lastMessage != null && lastMessage.role == "synapse" && lastMessage.text.isNotBlank())
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            // Margem generosa no topo e embaixo: nenhum balão fica cortado na borda da tela.
            contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
        ) {
            itemsIndexed(state.messages, key = { index, _ -> index }) { _, message ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(250)) +
                        slideInVertically(
                            initialOffsetY = { it / 4 },
                            animationSpec = tween(250)
                        ),
                    modifier = Modifier.animateItem()
                ) {
                    MessageBubble(message) {
                        if (message.role != "user") viewModel.shareAsTxt(message.text)
                    }
                }
            }
            item {
                AnimatedVisibility(
                    visible = showTyping,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut()
                ) {
                    TypingBubble()
                }
            }
        }
        // 4. Ações rápidas logo acima do campo de texto.
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(onClick = { viewModel.setTab(Tab.APPS) }) { Text("Abrir app") }
            OutlinedButton(onClick = { input = "alarme às " }) { Text("Alarme") }
            OutlinedButton(onClick = { input = "lembre-me de  em 10 minutos" }) { Text("Lembrete") }
            OutlinedButton(onClick = { input = "ligar para " }) { Text("Ligar") }
            OutlinedButton(onClick = { viewModel.setTab(Tab.BROWSER) }) { Text("Web") }
            // Espaço no fim da rolagem para o último chip nunca ficar cortado na borda.
            Spacer(modifier = Modifier.width(12.dp))
        }
        // 5. Chip do arquivo anexado (nome + tamanho, com X para remover)
        // e aviso do anexo (tipo não aceito, arquivo grande, erro de leitura).
        val attachedName = state.attachedFileName
        if (attachedName != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "$attachedName • ${formatFileSize(state.attachedFileSizeBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { viewModel.removeAttachment() }) { Text("X") }
            }
        }
        val attachNotice = state.attachmentNotice
        if (attachNotice != null) {
            Text(
                attachNotice,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
        // 6. Campo de texto fixo embaixo, com o botão de anexo (+) ao lado.
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp).animateContentSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { attachLauncher.launch("*/*") },
                enabled = !state.isSending
            ) {
                Icon(Icons.Filled.AttachFile, contentDescription = "Anexar arquivo")
            }
            TextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Digite aqui…") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
                    .onFocusChanged { inputFocused = it.isFocused }
                    .border(1.dp, inputBorderColor, RoundedCornerShape(12.dp))
            )
            Button(
                onClick = {
                    viewModel.sendMessage(input)
                    input = ""
                },
                enabled = sendEnabled,
                interactionSource = sendInteractionSource,
                modifier = Modifier.scale(sendScale).alpha(sendAlpha)
            ) { Text("Enviar") }
        }
    }
}

/**
 * Indicador de digitação: três pontos pulsando com atraso escalonado,
 * na bolha da IA. Aparece enquanto a IA responde e some quando o texto
 * parcial começa a crescer.
 */
@Composable
private fun TypingBubble() {
    val transition = rememberInfiniteTransition(label = "typing")
    Row(
        modifier = Modifier.fillMaxWidth(0.8f)
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, delayMillis = index * 150),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "typingDot$index"
            )
            Text(
                "●",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)
            )
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage, onShareTxt: () -> Unit = {}) {
    val isUser = message.role == "user"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        if (!isUser) {
            Text(
                "Synapse",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (message.isError) {
            // Erro da IA: cartão próprio, com borda e ícone de aviso — nunca um balão cinza comum.
            Row(
                modifier = Modifier.fillMaxWidth(0.88f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f))
                    .padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(end = 8.dp).size(20.dp)
                )
                Text(message.text, style = MaterialTheme.typography.bodyMedium)
            }
            return@Column
        }
        // Bolha da IA: surfaceVariant com o canto superior-esquerdo reto;
        // bolha do usuário: primary com o canto superior-direito reto.
        // Texto do usuário em onPrimary (o primary âmbar é claro no tema
        // escuro e escuro no claro — o texto padrão não teria contraste).
        val bubbleShape = if (isUser) {
            RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
        } else {
            RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
        }
        Box(
            modifier = Modifier.fillMaxWidth(0.8f)
                .shadow(elevation = 2.dp, shape = bubbleShape)
                .clip(bubbleShape)
                .background(
                    if (isUser) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                )
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface
                )
                if (!isUser && message.model.isNotBlank()) {
                    Text(
                        "— via ${message.model}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        if (message.skills.isNotBlank()) "Skills: ${message.skills}"
                        else "Skills: nenhuma específica",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        // "Salvar como TXT" (v1.5.4): só nas respostas da IA — grava a
        // resposta num .txt e abre a tela de envio do Android.
        if (!isUser && !message.isError) {
            TextButton(onClick = onShareTxt) { Text("Salvar como TXT") }
        }
    }
}

// ---------------------------------------------------------------------------
// Apps
// ---------------------------------------------------------------------------

@Composable
private fun AppsScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var query by remember { mutableStateOf("") }
    var openName by remember { mutableStateOf("") }
    val filtered = state.installedApps.filter { app ->
        query.isEmpty() || AppLauncher.normalize(app.label).contains(AppLauncher.normalize(query)) ||
            AppLauncher.normalize(app.packageName).contains(AppLauncher.normalize(query))
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Apps instalados", style = MaterialTheme.typography.titleMedium)
        Text(
            "Toque em Abrir para executar. O Synapse só abre o app, como se você tivesse tocado no ícone dele.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        TextField(
            value = openName,
            onValueChange = { openName = it },
            placeholder = { Text("Nome do app para abrir") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { viewModel.openAppByName(openName) },
            enabled = openName.isNotBlank()
        ) { Text("Abrir app por nome") }
        Spacer(modifier = Modifier.height(12.dp))
        TextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Buscar na lista…") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(filtered) { app: InstalledApp ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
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

// ---------------------------------------------------------------------------
// Criar app
// ---------------------------------------------------------------------------

@Composable
private fun CreateScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var appName by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("com.meuapp.novo") }
    var description by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Criar app", style = MaterialTheme.typography.titleMedium)
        Text(
            "Descreva o app e o Synapse gera um projeto Android inicial no celular. " +
                "O celular não compila sozinho: depois você envia os arquivos ao GitHub e o APK é gerado na nuvem.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        TextField(
            value = description,
            onValueChange = { description = it },
            placeholder = { Text("Descreva o app que você quer…") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = appName,
            onValueChange = { appName = it },
            placeholder = { Text("Nome do app (ex.: Minha Lista)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = packageName,
            onValueChange = { packageName = it },
            placeholder = { Text("Pacote (ex.: com.meuapp.novo)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { viewModel.generateApp(appName, packageName, description) },
            enabled = appName.isNotBlank() && packageName.isNotBlank() && !state.isGenerating,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (state.isGenerating) "Gerando…" else "Gerar projeto") }
        if (state.isGenerating) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Gerando o projeto no celular… não feche o app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        state.generatedProject?.let { project ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Projeto gerado", style = MaterialTheme.typography.titleMedium)
                    Text("Pasta: ${project.directory.absolutePath}")
                    Text("Arquivos: ${project.files.size}")
                    for (file in project.files) {
                        Text("• $file", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = { viewModel.shareProjectAsTxt() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Criar TXT do projeto") }
                    Text(
                        "Para compilar e instalar:\n" +
                            "1. Crie um repositório no GitHub.\n" +
                            "2. Envie todos os arquivos gerados para a branch main.\n" +
                            "3. O GitHub Actions compila o APK na nuvem.\n" +
                            "4. Baixe o APK em Actions → Artifacts e instale no celular.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Ajustes (inclui a lista de Skills, que não é mais uma aba)
// ---------------------------------------------------------------------------

@Composable
private fun SettingsScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var keyText by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var clearKey by remember { mutableStateOf(false) }
    var openRouterText by remember { mutableStateOf("") }
    var showOpenRouterKey by remember { mutableStateOf(false) }
    var clearOpenRouterKey by remember { mutableStateOf(false) }
    var nvidiaText by remember { mutableStateOf("") }
    var showNvidiaKey by remember { mutableStateOf(false) }
    var clearNvidiaKey by remember { mutableStateOf(false) }
    var neonText by remember(state.neonUrl) { mutableStateOf(state.neonUrl) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Ajustes", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Chaves de IA", style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Chave do Gemini: " + if (state.hasGeminiKey) "configurada" else "não configurada")
        Text(
            "Libera o Gemini 3.8 Flash (grátis). Neon e Hydrogen são pagos e não funcionam com a chave grátis. Pegue uma grátis em Google AI Studio (aistudio.google.com).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        TextField(
            value = keyText,
            onValueChange = { keyText = it },
            placeholder = { Text("Cole a chave do Gemini aqui") },
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = showKey, onCheckedChange = { showKey = it })
            Text("Mostrar chave")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = clearKey, onCheckedChange = { clearKey = it })
            Text("Apagar a chave salva")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("Chave do OpenRouter: " + if (state.hasOpenRouterKey) "configurada" else "não configurada")
        Text(
            "Uma só chave libera Claude, GPT, Nemotron, Muse Ember, Kimi, GLM e Grok. Modelos marcados como \"Grátis\" funcionam numa conta grátis, sem cartão; os pagos usam créditos da conta. Crie a conta em openrouter.ai.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        TextField(
            value = openRouterText,
            onValueChange = { openRouterText = it },
            placeholder = { Text("Cole a chave do OpenRouter aqui (sk-or-…)") },
            visualTransformation = if (showOpenRouterKey) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = showOpenRouterKey, onCheckedChange = { showOpenRouterKey = it })
            Text("Mostrar chave")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = clearOpenRouterKey, onCheckedChange = { clearOpenRouterKey = it })
            Text("Apagar a chave salva")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("Chave da NVIDIA (Nemotron): " + if (state.hasNvidiaKey) "configurada" else "não configurada")
        Text(
            "Grátis, sem cartão: crie uma conta em build.nvidia.com e gere a chave (começa com 'nvapi-'). " +
                "Libera o Nemotron 3 Ultra e o Nemotron 3.5 Super VL direto na NVIDIA, com limite bem maior que o do OpenRouter (~10.000 requisições/dia). " +
                "Sem a chave, o mesmo Nemotron funciona via OpenRouter, com limite de 50 requisições/dia.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        TextField(
            value = nvidiaText,
            onValueChange = { nvidiaText = it },
            placeholder = { Text("Cole a chave da NVIDIA aqui (nvapi-…)") },
            visualTransformation = if (showNvidiaKey) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = showNvidiaKey, onCheckedChange = { showNvidiaKey = it })
            Text("Mostrar chave")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = clearNvidiaKey, onCheckedChange = { clearNvidiaKey = it })
            Text("Apagar a chave salva")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("URL do Neon (opcional, para memória na nuvem no futuro — pode deixar vazio):")
        TextField(
            value = neonText,
            onValueChange = { neonText = it },
            placeholder = { Text("URL do banco Neon (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            viewModel.saveSettings(keyText, neonText, clearKey, openRouterText, clearOpenRouterKey, nvidiaText, clearNvidiaKey)
            keyText = ""
            clearKey = false
            openRouterText = ""
            clearOpenRouterKey = false
            nvidiaText = ""
            clearNvidiaKey = false
        }) { Text("Salvar ajustes") }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "As chaves ficam guardadas só neste celular, em armazenamento criptografado, e só são enviadas do celular para a API de cada provedor. Elas nunca vão para o código nem para nenhum repositório.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Modo Real e Skills automáticas", style = MaterialTheme.typography.titleSmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = state.realMode, onCheckedChange = { viewModel.setRealMode(it) })
            Text("Modo Real: respondo direto, sem bajulação, e digo quando uma ideia está errada. Ligado por padrão.")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = state.autoSkills, onCheckedChange = { viewModel.setAutoSkills(it) })
            Text("Skills automáticas: o Synapse escolhe sozinho as skills certas para cada pedido (no máximo 2 por resposta). Ligado por padrão.")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Tema", style = MaterialTheme.typography.titleSmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = state.darkTheme, onCheckedChange = { viewModel.setDarkTheme(it) })
            Text("Tema escuro: ligado usa o tema escuro de sempre; desligado usa o tema claro.")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Skills (${state.skills.size}) — ativação automática", style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "O Synapse escolhe sozinho as skills certas para cada pedido, pelo que você escreveu — " +
                "no máximo 2 por resposta. Não há nada para ligar ou desligar por skill: " +
                "quando o assunto é bug, entra a depuração; quando é revisar código, entra a revisão; " +
                "quando é uma ideia, entra a validação. O Modo Real (falar direto, sem bajulação) " +
                "fica sempre ligado por padrão e se controla aqui em Ajustes.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        for (skill in state.skills) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text("${skill.name} — ${skill.category}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    skill.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Licenças: as skills são adaptações de projetos abertos no GitHub (MIT e Apache 2.0), " +
                "com a fonte anotada em cada arquivo. As skills Market Research e Product Analytics " +
                "(borghei/Claude-Skills, MIT + Commons Clause) podem ser usadas dentro do Synapse, " +
                "mas não podem ser vendidas nem oferecidas como serviço pago.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Memória (fatos guardados no celular)", style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(6.dp))
        if (state.facts.isEmpty()) {
            Text(
                "Nenhum fato guardado.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            for (fact in state.facts) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(fact, modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.removeFact(fact) }) { Text("Excluir") }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = { viewModel.clearMemory() }) { Text("Apagar toda a memória") }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "O Synapse executa ações com as permissões que você conceder, sem root. Algumas ações abrem a tela do sistema para você confirmar. Ele não controla o celular inteiro.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
