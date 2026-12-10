package com.meuapp.ui

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.meuapp.SynapseViewModel
import com.meuapp.ToolLogEntry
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
                title = {
                    Column {
                        Text(
                            "Synapse",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "v1.6.0",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                actions = {
                    if (state.tab != Tab.SETTINGS) {
                        IconButton(onClick = { viewModel.setTab(Tab.SETTINGS) }) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = "Ajustes",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            // Cores da referência, mas no NavigationBarItem do M3 — a
            // estrutura da referência (NavItem sem .clickable) não navega.
            val navItemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            )
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                NavigationBarItem(
                    selected = state.tab == Tab.HOME,
                    onClick = { viewModel.setTab(Tab.HOME) },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Início", fontWeight = if (state.tab == Tab.HOME) FontWeight.Bold else FontWeight.Normal) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = state.tab == Tab.CHAT,
                    onClick = { viewModel.setTab(Tab.CHAT) },
                    icon = { Icon(Icons.Filled.ChatBubble, contentDescription = null) },
                    label = { Text("Chat", fontWeight = if (state.tab == Tab.CHAT) FontWeight.Bold else FontWeight.Normal) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = state.tab == Tab.APPS,
                    onClick = { viewModel.setTab(Tab.APPS) },
                    icon = { Icon(Icons.Filled.Apps, contentDescription = null) },
                    label = { Text("Apps", fontWeight = if (state.tab == Tab.APPS) FontWeight.Bold else FontWeight.Normal) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = state.tab == Tab.CREATE,
                    onClick = { viewModel.setTab(Tab.CREATE) },
                    icon = { Icon(Icons.Filled.Build, contentDescription = null) },
                    label = { Text("Criar", fontWeight = if (state.tab == Tab.CREATE) FontWeight.Bold else FontWeight.Normal) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = state.tab == Tab.BROWSER,
                    onClick = { viewModel.setTab(Tab.BROWSER) },
                    icon = { Icon(Icons.Filled.Public, contentDescription = null) },
                    label = { Text("Web", fontWeight = if (state.tab == Tab.BROWSER) FontWeight.Bold else FontWeight.Normal) },
                    colors = navItemColors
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var showAlarmDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    val keysConfigured = listOf(state.hasGeminiKey, state.hasOpenRouterKey, state.hasNvidiaKey).count { it }
    val activeSkills = if (state.autoSkills) state.skills.size else 0

    Column(
        modifier = Modifier.fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        Column {
            Text(
                "Bem-vindo de volta",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Synapse",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Cartão de Status
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Status do Sistema",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                StatusRow(
                    label = "Chaves de IA",
                    value = "$keysConfigured de 3 configuradas",
                    ok = keysConfigured > 0
                )
                Spacer(modifier = Modifier.height(12.dp))
                StatusRow(
                    label = "Modo Real",
                    value = if (state.realMode) "Ligado" else "Desligado",
                    ok = state.realMode
                )
                Spacer(modifier = Modifier.height(12.dp))
                StatusRow(
                    label = "Skills ativas",
                    value = "$activeSkills disponíveis",
                    ok = activeSkills > 0
                )
            }
        }

        if (!state.hasGeminiKey && !state.hasOpenRouterKey && !state.hasNvidiaKey) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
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

        // Ações rápidas
        Text(
            text = "Ações rápidas",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Filled.Chat,
                label = "Chat",
                onClick = { viewModel.setTab(Tab.CHAT) },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Filled.OpenInNew,
                label = "Abrir app",
                onClick = { viewModel.setTab(Tab.APPS) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Filled.Alarm,
                label = "Alarme",
                onClick = { showAlarmDialog = true },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Filled.Notifications,
                label = "Lembrete",
                onClick = { showReminderDialog = true },
                modifier = Modifier.weight(1f)
            )
        }

        // Atividade recente
        Text(
            text = "Atividade recente",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val recent = state.messages.takeLast(3).reversed()
            if (recent.isEmpty()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Nenhuma atividade recente",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (message in recent) {
                        // Prévia selecionável e copiável por toque longo
                        // (mensagem inteira), como na bolha do chat (v1.6.1).
                        val copyPreview = rememberCopyAction(message.text)
                        Column(
                            modifier = Modifier.combinedClickable(
                                onClick = {},
                                onLongClick = copyPreview
                            ),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                if (message.role == "user") "Você" else "Synapse",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            SelectionContainer {
                                Text(
                                    message.text.take(160),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
        TextButton(onClick = { viewModel.setTab(Tab.CHAT) }) { Text("Abrir conversa") }
        Spacer(modifier = Modifier.height(16.dp))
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
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(8.dp).clip(CircleShape)
                    .background(
                        if (ok) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.height(100.dp).clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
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
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    var input by remember { mutableStateOf("") }
    // Micro-feedback do botão Enviar: scale ao pressionar e alpha
    // quando desabilitado (v1.5.8, adaptado para o FilledIconButton).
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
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
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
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
        // Estado vazio (v1.6.0): sem mensagens e sem resposta em curso,
        // mostra o convite centralizado. A lista começa vazia de verdade —
        // o ViewModel não injeta mais a mensagem de boas-vindas.
        if (state.messages.isEmpty() && !state.isSending) {
            EmptyChatState(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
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
                // O indicador só aparece enquanto a IA responde E a última
                // mensagem ainda não é uma resposta com texto crescendo
                // (streaming): com `isSending` puro, a bolha de "digitando"
                // ficaria sobreposta ao placeholder que já está crescendo.
                if (showTyping) {
                    item {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut()
                        ) {
                            TypingBubble()
                        }
                    }
                }
            }
        }
        // 4. Ações rápidas logo acima do campo de texto.
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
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
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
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
        // Console de Execução (v1.6.0): log real das ferramentas da
        // última mensagem, colapsável, logo acima do input.
        if (state.toolLog.isNotEmpty()) {
            ToolConsole(log = state.toolLog)
        }
        // 6. Campo de texto em pílula embaixo, com o botão de anexo (+)
        // dentro do campo e o Enviar circular à direita.
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
                    .animateContentSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Anexo real (v1.5.4, GetContent): o botão é o "+" da
                // referência, mas abre o seletor de arquivos de verdade.
                IconButton(
                    onClick = { attachLauncher.launch("*/*") },
                    enabled = !state.isSending,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Anexar arquivo")
                }
                TextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Digite aqui...") },
                    shape = RoundedCornerShape(28.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        disabledContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (input.isNotBlank() && !state.isSending) {
                                viewModel.sendMessage(input)
                                input = ""
                            }
                            focusManager.clearFocus()
                        }
                    ),
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
                FilledIconButton(
                    onClick = {
                        viewModel.sendMessage(input)
                        input = ""
                        focusManager.clearFocus()
                    },
                    enabled = sendEnabled,
                    interactionSource = sendInteractionSource,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.size(48.dp).scale(sendScale).alpha(sendAlpha)
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "Enviar")
                }
            }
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
    // 3 pontos pulsando como círculos (referência v1.6.0): atraso
    // escalonado de 200 ms por ponto, na bolha da IA.
    val transition = rememberInfiniteTransition(label = "typing")
    val dotAlphas = List(3) { index ->
        transition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, delayMillis = index * 200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "typingDot$index"
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(0.85f)
            .clip(RoundedCornerShape(topStart = 0.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        dotAlphas.forEach { alphaState ->
            Box(
                modifier = Modifier.size(8.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alphaState.value)
                    )
            )
        }
    }
}

/**
 * Estado vazio do Chat (v1.6.0): aparece quando não há mensagens —
 * ícone grande em surfaceVariant + "Como posso ajudar hoje?".
 * (Na prática, o init injeta a mensagem de boas-vindas, então este
 * estado só aparece com o histórico vazio.)
 */
@Composable
private fun EmptyChatState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Como posso ajudar hoje?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Peça para abrir apps, criar códigos ou pesquisar na web.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
/**
 * Console de Execução (v1.6.0): log real das ferramentas executadas
 * na última mensagem, colapsável. Linhas: "[12:05] → Abrindo..." (em
 * andamento), "[12:05] ✓ ..." (ok) e "[12:05] ✗ ..." (falhou).
 */
@Composable
private fun ToolConsole(log: List<ToolLogEntry>) {
    // Começa recolhido (referência v1.6.0); o usuário abre para ver o log.
    var expanded by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            ) {
                Icon(
                    Icons.Filled.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Console de Execução (${log.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expanded) "Recolher console" else "Expandir console"
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (entry in log) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "[${entry.time}]",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            // Em andamento (ok == null): seta "→" em texto;
                            // concluído: ícone de check/cancel — o verde é
                            // o primary do tema, nunca hex inline.
                            if (entry.ok == null) {
                                Text(
                                    "→",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Icon(
                                    if (entry.ok) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                    contentDescription = null,
                                    tint = if (entry.ok) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                entry.text,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Copiar mensagem / código (v1.6.1)
// ---------------------------------------------------------------------------

/**
 * Ação de copiar para a área de transferência (v1.6.1): usada pelo
 * toque longo na bolha (mensagem inteira) e pelo botão "Copiar" do
 * bloco de código (só aquele código). Mostra o Toast confirmando.
 */
@Composable
private fun rememberCopyAction(text: String, toastMessage: String = "Mensagem copiada"): () -> Unit {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    return {
        clipboardManager.setText(AnnotatedString(text))
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
    }
}

/** Um trecho da mensagem: texto normal ou bloco de código cercado por ```. */
private sealed interface MessageSegment {
    data class Text(val text: String) : MessageSegment
    data class Code(val language: String, val code: String) : MessageSegment
}

private val CODE_FENCE_REGEX = Regex("```(\\w*)\\n(.*?)```", RegexOption.DOT_MATCHES_ALL)

/**
 * Divide a mensagem em texto normal e blocos de código (v1.6.1).
 * Só vale cerca COMPLETA (``` abre e fecha): cerca sem fechar ou
 * bloco vazio continua como texto normal — mensagem sem código não muda.
 */
private fun splitMessageSegments(text: String): List<MessageSegment> {
    val segments = mutableListOf<MessageSegment>()
    var lastEnd = 0
    for (match in CODE_FENCE_REGEX.findAll(text)) {
        if (match.range.first > lastEnd) {
            segments.add(MessageSegment.Text(text.substring(lastEnd, match.range.first)))
        }
        val code = match.groupValues[2].trim('\n')
        if (code.isBlank()) {
            segments.add(MessageSegment.Text(match.value))
        } else {
            segments.add(MessageSegment.Code(match.groupValues[1], code))
        }
        lastEnd = match.range.last + 1
    }
    if (lastEnd < text.length) {
        segments.add(MessageSegment.Text(text.substring(lastEnd)))
    }
    if (segments.isEmpty()) segments.add(MessageSegment.Text(text))
    return segments
}

/**
 * Bloco de código de uma resposta da IA (v1.6.1): fundo próprio,
 * fonte monospace, botão "Copiar" no topo que copia SÓ esse código
 * (Toast "Código copiado"). O código também é selecionável.
 */
@Composable
private fun CodeBlock(code: String, language: String) {
    val copyCode = rememberCopyAction(code, "Código copiado")
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (language.isNotBlank()) language else "código",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = copyCode) {
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copiar")
                }
            }
            SelectionContainer {
                Text(
                    code,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubble(message: ChatMessage, onShareTxt: () -> Unit = {}) {
    val isUser = message.role == "user"
    // Toque longo copia a mensagem inteira (v1.6.1). indication = null
    // para o toque não mudar o visual da bolha (sem ripple).
    val copyWholeMessage = rememberCopyAction(message.text)
    val bubbleInteractionSource = remember { MutableInteractionSource() }
    val bubbleLongPress = Modifier.combinedClickable(
        interactionSource = bubbleInteractionSource,
        indication = null,
        onClick = {},
        onLongClick = copyWholeMessage
    )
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
            // Texto selecionável e copiável por toque longo, como a bolha normal (v1.6.1).
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(0.85f).then(bubbleLongPress)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(end = 8.dp).size(20.dp)
                    )
                    SelectionContainer {
                        Text(
                            message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            return@Column
        }
        // Bolha da IA: surfaceVariant com o canto superior-esquerdo reto;
        // bolha do usuário: primary com o canto superior-direito reto.
        // Texto do usuário em onPrimary (o primary âmbar é claro no tema
        // escuro e escuro no claro — o texto padrão não teria contraste).
        val bubbleShape = if (isUser) {
            RoundedCornerShape(topStart = 16.dp, topEnd = 0.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
        } else {
            RoundedCornerShape(topStart = 0.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
        }
        Surface(
            shape = bubbleShape,
            color = if (isUser) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(0.85f).then(bubbleLongPress)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Texto normal selecionável; blocos ``` viram CodeBlock
                // com botão "Copiar" próprio (v1.6.1). Sem cerca, é um
                // único trecho de texto — igual a antes.
                val segments = remember(message.text) { splitMessageSegments(message.text) }
                for (segment in segments) {
                    when (segment) {
                        is MessageSegment.Text -> SelectionContainer {
                            Text(
                                segment.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isUser) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        is MessageSegment.Code -> CodeBlock(code = segment.code, language = segment.language)
                    }
                }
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
        Text(
            text = "Apps instalados",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Toque em Abrir para executar. O Synapse só abre o app, como se você tivesse tocado no ícone dele.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        // Abrir app por nome (funcionalidade mantida, só reestilizada).
        TextField(
            value = openName,
            onValueChange = { openName = it },
            placeholder = { Text("Nome do app para abrir") },
            shape = RoundedCornerShape(28.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { viewModel.openAppByName(openName) },
            enabled = openName.isNotBlank()
        ) { Text("Abrir app por nome") }
        Spacer(modifier = Modifier.height(16.dp))
        // Busca
        TextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Buscar app...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            shape = RoundedCornerShape(28.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Nenhum app encontrado",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                gridItems(filtered, key = { it.packageName }) { app ->
                    AppIconItem(app = app, onClick = { viewModel.openAppPackage(app.packageName, app.label) })
                }
            }
        }
    }
}

@Composable
private fun AppIconItem(app: InstalledApp, onClick: () -> Unit) {
    val context = LocalContext.current
    // O InstalledApp real (actions/AppLauncher) NÃO tem campo de ícone —
    // a referência assumia app.icon, que não existe. O Drawable vem do
    // PackageManager e é renderizado com o código corrigido pelo usuário:
    // Drawable → Bitmap → ImageBitmap.
    val iconBitmap = remember(app.packageName) {
        runCatching { context.packageManager.getApplicationIcon(app.packageName) }
            .getOrNull()?.toBitmap(48, 48)?.asImageBitmap()
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Apps,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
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
    val canGenerate = description.isNotBlank() && appName.isNotBlank() &&
        packageName.isNotBlank() && !state.isGenerating

    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column {
            Text(
                text = "Criar app",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Descreva o app e o Synapse gera um projeto Android inicial no celular. " +
                    "O celular não compila sozinho: depois você envia os arquivos ao GitHub e o APK é gerado na nuvem.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Campo: Descrição
        Column {
            Text(
                text = "Descrição do app",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                placeholder = {
                    Text("Descreva o app que você quer…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                shape = RoundedCornerShape(16.dp),
                minLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

        // Campo: Nome
        Column {
            Text(
                text = "Nome do app",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = appName,
                onValueChange = { appName = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("ex: Minha Lista", color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                leadingIcon = {
                    Icon(Icons.Filled.Build, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

        // Campo: Pacote
        Column {
            Text(
                text = "Pacote do app",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = packageName,
                onValueChange = { packageName = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("com.meuapp.novo", color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                leadingIcon = {
                    Icon(Icons.Filled.Code, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Botão Gerar
        Button(
            onClick = { viewModel.generateApp(appName, packageName, description) },
            enabled = canGenerate,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            if (state.isGenerating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text("Gerando…", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            } else {
                Text("Gerar projeto", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
        if (state.isGenerating) {
            Text(
                "Gerando o projeto no celular… não feche o app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        state.generatedProject?.let { project ->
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
        Spacer(modifier = Modifier.height(32.dp))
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

    // O salvamento das chaves é explícito (saveSettings só roda aqui),
    // por isso o botão fica fixo no rodapé. Os Switches de Preferências
    // salvam na hora, como antes.
    // Sem TopAppBar própria: o SynapseApp já tem a sua ("Synapse v1.6.0").
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        viewModel.saveSettings(keyText, neonText, clearKey, openRouterText, clearOpenRouterKey, nvidiaText, clearNvidiaKey)
                        keyText = ""
                        clearKey = false
                        openRouterText = ""
                        clearOpenRouterKey = false
                        nvidiaText = ""
                        clearNvidiaKey = false
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        "Salvar ajustes",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---- Preferências ----
            SettingsSection(title = "Preferências") {
                SettingsSwitchRow(
                    title = "Tema Escuro",
                    subtitle = "Fundo escuro confortável para os olhos",
                    icon = Icons.Filled.DarkMode,
                    checked = state.darkTheme,
                    onCheckedChange = { viewModel.setDarkTheme(it) }
                )
                SettingsSwitchRow(
                    title = "Modo Real",
                    subtitle = "Respostas diretas, sem bajulação",
                    icon = Icons.Filled.Psychology,
                    checked = state.realMode,
                    onCheckedChange = { viewModel.setRealMode(it) }
                )
                SettingsSwitchRow(
                    title = "Skills Automáticas",
                    subtitle = "Ativa habilidades conforme o contexto",
                    icon = Icons.Filled.AutoAwesome,
                    checked = state.autoSkills,
                    onCheckedChange = { viewModel.setAutoSkills(it) }
                )
            }

            // ---- Chaves de IA ----
            SettingsSection(title = "Chaves de IA") {
                ApiKeyCard(
                    providerName = "Gemini",
                    description = "Grátis no Google AI Studio (aistudio.google.com). Libera o Gemini 3.8 Flash.",
                    helpText = "Neon e Hydrogen são pagos e não funcionam com a chave grátis.",
                    apiKey = keyText,
                    onKeyChange = { keyText = it },
                    keyPrefix = "AIza...",
                    hasKey = state.hasGeminiKey,
                    clearKey = clearKey,
                    onClearKeyChange = { clearKey = it }
                )
                Spacer(modifier = Modifier.height(8.dp))
                ApiKeyCard(
                    providerName = "OpenRouter",
                    description = "Uma só chave libera Claude, GPT, Nemotron, Muse Ember, Kimi, GLM e Grok. Modelos marcados como \"Grátis\" funcionam numa conta grátis, sem cartão; os pagos usam créditos da conta. Crie a conta em openrouter.ai.",
                    helpText = "Os modelos grátis funcionam sem cartão. Os pagos precisam de créditos.",
                    apiKey = openRouterText,
                    onKeyChange = { openRouterText = it },
                    keyPrefix = "sk-or-...",
                    hasKey = state.hasOpenRouterKey,
                    clearKey = clearOpenRouterKey,
                    onClearKeyChange = { clearOpenRouterKey = it }
                )
                Spacer(modifier = Modifier.height(8.dp))
                ApiKeyCard(
                    providerName = "NVIDIA",
                    description = "Grátis, sem cartão: crie uma conta em build.nvidia.com e gere a chave (começa com 'nvapi-'). " +
                        "Libera o Nemotron 3 Ultra e o Nemotron 3.5 Super VL direto na NVIDIA, com limite bem maior que o do OpenRouter (~10.000 requisições/dia). " +
                        "Sem a chave, o mesmo Nemotron funciona via OpenRouter, com limite de 50 requisições/dia.",
                    helpText = "Limite de ~10.000 requisições/dia, sem cartão de crédito.",
                    apiKey = nvidiaText,
                    onKeyChange = { nvidiaText = it },
                    keyPrefix = "nvapi-...",
                    hasKey = state.hasNvidiaKey,
                    clearKey = clearNvidiaKey,
                    onClearKeyChange = { clearNvidiaKey = it }
                )
            }
            Text(
                "As chaves ficam guardadas só neste celular, em armazenamento criptografado, e só são enviadas do celular para a API de cada provedor. Elas nunca vão para o código nem para nenhum repositório.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // ---- Neon (opcional) ----
            SettingsSection(title = "Neon (opcional)") {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "URL do Neon (opcional, para memória na nuvem no futuro — pode deixar vazio):",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = neonText,
                        onValueChange = { neonText = it },
                        placeholder = { Text("URL do banco Neon (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }

            // ---- Skills ----
            SettingsSection(title = "Skills (${state.skills.size}) — ativação automática") {
                Column(modifier = Modifier.padding(12.dp)) {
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
                }
            }

            // ---- Memória ----
            SettingsSection(title = "Memória (fatos guardados no celular)") {
                Column(modifier = Modifier.padding(12.dp)) {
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
                }
            }
            Text(
                "O Synapse executa ações com as permissões que você conceder, sem root. Algumas ações abrem a tela do sistema para você confirmar. Ele não controla o celular inteiro.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ==========================================
// Componentes de Ajustes (Caminho A)
// ==========================================

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
        )
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(4.dp), content = content)
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
private fun ApiKeyCard(
    providerName: String,
    description: String,
    helpText: String,
    apiKey: String,
    onKeyChange: (String) -> Unit,
    keyPrefix: String,
    hasKey: Boolean,
    clearKey: Boolean,
    onClearKeyChange: (Boolean) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var isKeyVisible by remember { mutableStateOf(false) }
    // O campo fica vazio quando já há chave salva (a chave nunca volta
    // para a tela), então o status usa hasKey — não o texto digitado.
    val configured = hasKey || apiKey.isNotBlank()

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (configured) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(10.dp)
                        .background(
                            color = if (configured) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = providerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (hasKey) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "configurada",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.HelpOutline,
                        contentDescription = "Ajuda",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = isExpanded) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text(
                        text = helpText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = apiKey,
                onValueChange = onKeyChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(keyPrefix, color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                visualTransformation = if (isKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                trailingIcon = {
                    IconButton(onClick = { isKeyVisible = !isKeyVisible }) {
                        Icon(
                            imageVector = if (isKeyVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (isKeyVisible) "Ocultar" else "Mostrar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            )

            // Apagar a chave salva: marca para apagar e só apaga quando
            // tocar em "Salvar ajustes" (mesmo fluxo de antes, sem checkbox).
            if (hasKey) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { onClearKeyChange(!clearKey) }) {
                        Text(
                            text = if (clearKey) "Desfazer apagar" else "Apagar chave salva",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (clearKey) {
                        Text(
                            text = "Será apagada ao salvar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
