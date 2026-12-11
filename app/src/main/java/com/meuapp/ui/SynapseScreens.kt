package com.meuapp.ui

import android.Manifest
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import com.meuapp.data.ConversationSummary
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.DrawerValue
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.foundation.layout.widthIn
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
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
 * Estrutura v1.7.1: header de uma linha com hamburger, drawer com histórico e atalhos, sem barra inferior duplicada.
 *
 * - O app abre no Chat. O drawer concentra histórico, busca e atalhos
 *   para Início, Projetos, Apps, Navegador, Skills, Memória e Ajustes.
 * - Sem barra inferior duplicando o drawer. Ajustes também abre pela
 *   engrenagem no topo.
 * - Visual sóbrio: sem gradiente, sem brilho, sem emoji decorativo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SynapseApp(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var drawerQuery by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<ConversationSummary?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<ConversationSummary?>(null) }
    var modelMenuOpen by remember { mutableStateOf(false) }
    val selectedModelLabel = ModelCatalog.pickerChips
        .firstOrNull { it.first == state.selectedModelId }?.second
        ?: ModelCatalog.byId(state.selectedModelId)?.displayName
        ?: "Automático"

    fun closeDrawer() {
        scope.launch { drawerState.close() }
    }
    fun goTo(tab: Tab) {
        viewModel.setTab(tab)
        closeDrawer()
    }

    BackHandler(enabled = drawerState.isOpen) { closeDrawer() }

    val tabTitle = when (state.tab) {
        Tab.HOME -> "Início"
        Tab.CHAT -> "Synapse"
        Tab.APPS -> "Apps"
        Tab.CREATE -> "Projetos"
        Tab.BROWSER -> "Navegador"
        Tab.SKILLS -> "Skills"
        Tab.MEMORY -> "Memória"
        Tab.SETTINGS -> "Ajustes"
    }
    val history = if (drawerQuery.isBlank()) {
        state.conversations
    } else {
        viewModel.searchConversations(drawerQuery)
    }
    val keysConfigured = listOf(
        state.hasGeminiKey, state.hasOpenRouterKey, state.hasNvidiaKey
    ).count { it }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.fillMaxWidth(0.88f).widthIn(max = 340.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Synapse",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    if (keysConfigured == 0) "Sem chave de IA configurada"
                                    else "$keysConfigured chave(s) de IA neste celular",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                viewModel.newConversation()
                                drawerQuery = ""
                                closeDrawer()
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Nova conversa", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = drawerQuery,
                            onValueChange = { drawerQuery = it },
                            placeholder = { Text("Buscar conversa") },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null)
                            },
                            trailingIcon = if (drawerQuery.isNotBlank()) {
                                {
                                    IconButton(
                                        onClick = { drawerQuery = "" },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Limpar busca")
                                    }
                                }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "HISTÓRICO",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (history.isEmpty()) {
                        item {
                            Text(
                                if (drawerQuery.isBlank()) {
                                    "Nenhuma conversa ainda. Comece uma nova conversa."
                                } else {
                                    "Nada encontrado para \"${drawerQuery.trim()}\"."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                            )
                        }
                    }
                    items(history, key = { it.id }) { summary ->
                        ConversationHistoryItem(
                            summary = summary,
                            selected = summary.id == state.activeConversationId && state.tab == Tab.CHAT,
                            enabled = !state.isSending,
                            onOpen = {
                                viewModel.openConversation(summary.id)
                                closeDrawer()
                            },
                            onRename = {
                                renameTarget = summary
                                renameText = summary.title
                            },
                            onShare = { viewModel.shareConversation(summary.id) },
                            onDelete = { deleteTarget = summary }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "ATALHOS",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    item {
                        DrawerShortcut(Icons.Filled.ChatBubble, "Chat", state.tab == Tab.CHAT) { goTo(Tab.CHAT) }
                        DrawerShortcut(Icons.Filled.Home, "Início", state.tab == Tab.HOME) { goTo(Tab.HOME) }
                        DrawerShortcut(Icons.Filled.Folder, "Projetos e criar app", state.tab == Tab.CREATE) { goTo(Tab.CREATE) }
                        DrawerShortcut(Icons.Filled.Apps, "Apps", state.tab == Tab.APPS) { goTo(Tab.APPS) }
                        DrawerShortcut(Icons.Filled.Public, "Navegador", state.tab == Tab.BROWSER) { goTo(Tab.BROWSER) }
                        DrawerShortcut(Icons.Filled.Psychology, "Skills", state.tab == Tab.SKILLS) { goTo(Tab.SKILLS) }
                        DrawerShortcut(Icons.Filled.Bookmark, "Memória", state.tab == Tab.MEMORY) { goTo(Tab.MEMORY) }
                        DrawerShortcut(Icons.Filled.Settings, "Ajustes", state.tab == Tab.SETTINGS) { goTo(Tab.SETTINGS) }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "PROJETOS",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        DrawerShortcut(
                            Icons.Filled.Code,
                            "Synapse · meu-app-android",
                            state.tab == Tab.CREATE
                        ) { goTo(Tab.CREATE) }
                        state.generatedProject?.let { project ->
                            DrawerShortcut(
                                Icons.Filled.Folder,
                                project.appName,
                                state.tab == Tab.CREATE
                            ) { goTo(Tab.CREATE) }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Synapse v1.7.3 · ${if (state.darkTheme) "Tema escuro" else "Tema claro"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Filled.Menu,
                                contentDescription = "Abrir menu e histórico",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    title = {
                        if (state.tab == Tab.CHAT) {
                            Box {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { modelMenuOpen = true }
                                        .heightIn(min = 48.dp)
                                        .padding(horizontal = 8.dp)
                                ) {
                                    Column {
                                        Text(
                                            "Synapse",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            selectedModelLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        Icons.Filled.KeyboardArrowDown,
                                        contentDescription = "Escolher modelo",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = modelMenuOpen,
                                    onDismissRequest = { modelMenuOpen = false }
                                ) {
                                    for ((modelId, label) in ModelCatalog.pickerChips) {
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                viewModel.selectModel(modelId)
                                                modelMenuOpen = false
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                tabTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    actions = {
                        IconButton(
                            onClick = { viewModel.newConversation() },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = "Nova conversa",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (state.tab != Tab.SETTINGS) {
                            IconButton(
                                onClick = { viewModel.setTab(Tab.SETTINGS) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Settings,
                                    contentDescription = "Ajustes",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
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
                        Tab.SKILLS -> SkillsScreen(viewModel)
                        Tab.MEMORY -> MemoryScreen(viewModel)
                        Tab.SETTINGS -> SettingsScreen(viewModel)
                    }
                }
            }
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

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Renomear conversa") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.renameConversation(target.id, renameText)
                        renameTarget = null
                    },
                    enabled = renameText.isNotBlank()
                ) { Text("Salvar") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancelar") }
            }
        )
    }
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Apagar conversa?") },
            text = { Text("\"${target.title}\" será apagada do histórico deste celular.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteConversation(target.id)
                        deleteTarget = null
                    }
                ) { Text("Apagar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun DrawerShortcut(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp)) },
        label = {
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
            unselectedContainerColor = Color.Transparent,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
private fun ConversationHistoryItem(
    summary: ConversationSummary,
    selected: Boolean,
    enabled: Boolean,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember(summary.id) { mutableStateOf(false) }
    val dateLabel = remember(summary.updatedAt) {
        SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR")).format(Date(summary.updatedAt))
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
                .clickable(enabled = enabled) { onOpen() }
                .heightIn(min = 60.dp)
                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    summary.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "$dateLabel · ${summary.preview}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "Ações da conversa ${summary.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Renomear") },
                        onClick = { menuOpen = false; onRename() }
                    )
                    DropdownMenuItem(
                        text = { Text("Compartilhar") },
                        onClick = { menuOpen = false; onShare() }
                    )
                    DropdownMenuItem(
                        text = { Text("Apagar", color = MaterialTheme.colorScheme.error) },
                        onClick = { menuOpen = false; onDelete() }
                    )
                }
            }
        }
    }
}

@Composable
private fun SkillsScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Skills profissionais",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "O Synapse escolhe sozinho as skills certas para cada pedido. " +
                    "Ativação automática ${if (state.autoSkills) "ligada" else "desligada"} em Ajustes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(state.skills, key = { it.slug }) { skill ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        skill.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        skill.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        skill.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MemoryScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var confirmClear by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Memória",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Fatos guardados só neste celular. Diga \"lembre-se que...\" no chat para guardar um fato novo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (state.facts.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Nenhum fato guardado ainda.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
        items(state.facts, key = { it }) { fact ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                ) {
                    Text(
                        fact,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { viewModel.removeFact(fact) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Excluir fato",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        if (state.facts.isNotEmpty()) {
            item {
                OutlinedButton(
                    onClick = { confirmClear = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Apagar toda a memória", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Apagar toda a memória?") },
            text = { Text("Conversas e fatos guardados neste celular serão apagados. Chaves e ajustes ficam.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                        viewModel.clearMemory()
                    }
                ) { Text("Apagar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancelar") }
            }
        )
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
    val listState = rememberLazyListState()

    val callPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.onCallPermissionResult(granted) }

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
    // Streaming: acompanha o fim só se o usuário já estava perto do fim.
    val lastTextLength = state.messages.lastOrNull()?.text?.length ?: 0
    LaunchedEffect(lastTextLength) {
        if (state.isSending && state.messages.isNotEmpty()) {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            if (lastVisible >= state.messages.size - 2) {
                listState.scrollToItem(state.messages.size - 1)
            }
        }
    }

    // Regenerar fica na última resposta gerada pela IA no turno atual
    // (modelo preenchido, ou cartão de erro da IA). Linha de status ou
    // resposta local depois dela não rouba o botão, e resposta local
    // ("qual site?", confirmação de ligação) não ganha Regenerar,
    // porque não foi gerada por modelo nenhum.
    val lastUserIndex = state.messages.indexOfLast { it.role == "user" }
    val lastAiIndex = state.messages.indexOfLast {
        it.role == "synapse" && it.text.isNotBlank() &&
            (it.model.isNotBlank() || it.isError)
    }.takeIf { it > lastUserIndex } ?: -1

    Column(modifier = Modifier.fillMaxSize()) {
        if (!state.hasGeminiKey && !state.hasOpenRouterKey && !state.hasNvidiaKey && !state.keyBannerDismissed) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Sem chave de IA: configure uma chave em Ajustes para conversar com a IA.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { viewModel.dismissKeyBanner() }, modifier = Modifier.heightIn(min = 48.dp)) { Text("OK") }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        val lastMessage = state.messages.lastOrNull()
        val showTyping = state.isSending &&
            !(lastMessage != null && lastMessage.role == "synapse" && lastMessage.text.isNotBlank())
        if (state.messages.isEmpty() && !state.isSending) {
            EmptyChatState(
                modifier = Modifier.weight(1f),
                onSuggestion = { prompt -> viewModel.sendMessage(prompt) }
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
            ) {
                itemsIndexed(
                    state.messages,
                    key = { index, message -> "${message.time}-$index" }
                ) { index, message ->
                    MessageBubble(
                        message = message,
                        isStreaming = state.isSending && index == state.messages.lastIndex &&
                            message.role == "synapse",
                        canRegenerate = !state.isSending && index == lastAiIndex,
                        onShareText = { viewModel.shareText(message.text) },
                        onShareTxt = { viewModel.shareAsTxt(message.text) },
                        onRegenerate = { viewModel.regenerateLast() }
                    )
                }
                if (showTyping) {
                    item { TypingBubble() }
                }
            }
        }

        val attachedName = state.attachedFileName
        if (attachedName != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "$attachedName • ${formatFileSize(state.attachedFileSizeBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { viewModel.removeAttachment() }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Remover") }
            }
        }
        val attachNotice = state.attachmentNotice
        if (attachNotice != null) {
            Text(
                attachNotice,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
        if (state.toolLog.isNotEmpty()) {
            ToolConsole(log = state.toolLog)
        }
        if (state.isSending && state.generationStatus.isNotBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    state.generationStatus,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Input limpo (v1.7.0): +, campo expansível, Enviar ou Parar.
        Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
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
                    placeholder = { Text("Mensagem para o Synapse…") },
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
                    maxLines = 6,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (input.isNotBlank() && !state.isSending) {
                                viewModel.sendMessage(input)
                                input = ""
                            }
                        }
                    ),
                    modifier = Modifier.weight(1f)
                )
                if (state.isSending) {
                    FilledIconButton(
                        onClick = { viewModel.stopGeneration() },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Parar geração")
                    }
                } else {
                    FilledIconButton(
                        onClick = {
                            viewModel.sendMessage(input)
                            input = ""
                            focusManager.clearFocus()
                        },
                        enabled = input.isNotBlank(),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = "Enviar")
                    }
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
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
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
private fun EmptyChatState(
    modifier: Modifier = Modifier,
    onSuggestion: (String) -> Unit = {}
) {
    val suggestions = listOf(
        "Me explica um assunto de forma simples",
        "Cria um plano para o meu projeto",
        "Revisa este código e aponta os problemas",
        "Pesquise e compare duas opções para mim"
    )
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(80.dp).clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(42.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Como posso ajudar hoje?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        for (suggestion in suggestions) {
            OutlinedButton(
                onClick = { onSuggestion(suggestion) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(suggestion, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
            }
        }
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubble(
    message: ChatMessage,
    isStreaming: Boolean = false,
    canRegenerate: Boolean = false,
    onShareText: () -> Unit = {},
    onShareTxt: () -> Unit = {},
    onRegenerate: () -> Unit = {}
) {
    val isUser = message.role == "user"
    val copyWholeMessage = rememberCopyAction(message.text)
    var menuOpen by remember { mutableStateOf(false) }

    if (isUser) {
        var expanded by remember(message.time, message.text.length) { mutableStateOf(false) }
        val isLong = message.text.length > 1200
        val visibleText = if (isLong && !expanded) {
            message.text.take(900).trimEnd() + "…"
        } else {
            message.text
        }
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
            Box {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(0.80f).combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                        onLongClick = { menuOpen = true }
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        SelectionContainer {
                            Text(
                                visibleText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (isLong) {
                            TextButton(
                                onClick = { expanded = !expanded },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(if (expanded) "Mostrar menos" else "Mostrar tudo")
                            }
                        }
                    }
                }
                MessageMenu(
                    expanded = menuOpen,
                    message = message,
                    onDismiss = { menuOpen = false },
                    onCopy = copyWholeMessage,
                    onShareText = onShareText,
                    onShareTxt = null
                )
            }
        }
        return
    }

    // IA (v1.7.0): sem bolha, largura total, avatar/nome discretos.
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Synapse",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier.fillMaxWidth().combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = { if (!isStreaming) menuOpen = true }
            )
        ) {
            when {
                message.isError -> Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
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
                message.text.isBlank() -> Text(
                    "Pensando…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> MarkdownText(markdown = message.text, modifier = Modifier.fillMaxWidth())
            }
        }

        if (!isStreaming && message.text.isNotBlank()) {
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MessageActionButton(
                    icon = Icons.Filled.ContentCopy,
                    label = "Copiar",
                    onClick = copyWholeMessage
                )
                MessageActionButton(
                    icon = Icons.Filled.Share,
                    label = "Compartilhar",
                    onClick = onShareText
                )
                if (canRegenerate) {
                    MessageActionButton(
                        icon = Icons.Filled.Refresh,
                        label = "Regenerar",
                        onClick = onRegenerate
                    )
                }
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = "Mais ações da mensagem",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    MessageMenu(
                        expanded = menuOpen,
                        message = message,
                        onDismiss = { menuOpen = false },
                        onCopy = copyWholeMessage,
                        onShareText = onShareText,
                        onShareTxt = onShareTxt
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    TextButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Menu da mensagem (v1.7.0): detalhes técnicos só aqui, não na tela. */
@Composable
private fun MessageMenu(
    expanded: Boolean,
    message: ChatMessage,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onShareText: () -> Unit,
    onShareTxt: (() -> Unit)?
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        DropdownMenuItem(
            text = { Text("Copiar") },
            onClick = { onCopy(); onDismiss() }
        )
        DropdownMenuItem(
            text = { Text("Compartilhar texto") },
            onClick = { onShareText(); onDismiss() }
        )
        if (onShareTxt != null) {
            DropdownMenuItem(
                text = { Text("Salvar como TXT") },
                onClick = { onShareTxt(); onDismiss() }
            )
        }
        if (message.model.isNotBlank() || message.skills.isNotBlank()) {
            HorizontalDivider()
            if (message.model.isNotBlank()) {
                DropdownMenuItem(
                    text = {
                        Text(
                            "Modelo: ${message.model}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    onClick = onDismiss
                )
            }
            DropdownMenuItem(
                text = {
                    Text(
                        if (message.skills.isNotBlank()) "Skills: ${message.skills}"
                        else "Skills: nenhuma específica",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                onClick = onDismiss
            )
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
    var backupPassword by remember { mutableStateOf("") }
    var backupPasswordConfirm by remember { mutableStateOf("") }
    var restorePassword by remember { mutableStateOf("") }
    var backupLocalError by remember { mutableStateOf<String?>(null) }
    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri, backupPassword)
        backupPassword = ""
        backupPasswordConfirm = ""
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.openBackup(uri, restorePassword)
        restorePassword = ""
    }

    // O salvamento das chaves é explícito (saveSettings só roda aqui),
    // por isso o botão fica fixo no rodapé. Os Switches de Preferências
    // salvam na hora, como antes.
    // Sem TopAppBar própria: o SynapseApp já tem a sua com hamburger e drawer.

    state.backupPreview?.let { preview ->
        val exportedText = if (preview.exportedAt > 0) {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(Date(preview.exportedAt))
        } else {
            "data desconhecida"
        }
        AlertDialog(
            onDismissRequest = { viewModel.cancelRestoreBackup() },
            title = { Text("Restaurar este backup?") },
            text = {
                Text(
                    "Backup de $exportedText (Synapse ${preview.appVersion}): " +
                        "${preview.conversationCount} conversa(s), ${preview.messageCount} mensagem(ns), " +
                        "${preview.factCount} fato(s), ${preview.keyCount} chave(s) e " +
                        "${preview.scheduledCount} lembrete(s).\n\n" +
                        "Isso sobrescreve as chaves, ajustes, memória e histórico atuais deste celular."
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.confirmRestoreBackup() }) { Text("Sobrescrever e restaurar") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelRestoreBackup() }) { Text("Cancelar") }
            }
        )
    }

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


            // ---- Backup criptografado ----
            SettingsSection(title = "Backup e conta") {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Atualizar o Synapse assinado não apaga nada. O backup é para trocar de celular " +
                            "ou se algo der errado: um arquivo criptografado com as chaves, ajustes, " +
                            "memória, histórico e lembretes. A senha é sua e não fica guardada no app. " +
                            "Perdeu a senha, perdeu o backup.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = backupPassword,
                        onValueChange = { backupPassword = it },
                        label = { Text("Senha do backup (mínimo 8 caracteres)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = backupPasswordConfirm,
                        onValueChange = { backupPasswordConfirm = it },
                        label = { Text("Repita a senha do backup") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            backupLocalError = when {
                                backupPassword.length < 8 ->
                                    "A senha do backup precisa de pelo menos 8 caracteres. Use uma frase que você lembra."
                                backupPassword != backupPasswordConfirm ->
                                    "As senhas não conferem. Digite a mesma senha nos dois campos."
                                else -> null
                            }
                            if (backupLocalError == null) {
                                val stamp = SimpleDateFormat("yyyyMMdd", Locale("pt", "BR")).format(Date())
                                exportBackupLauncher.launch("synapse-backup-$stamp.synapsebackup")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(28.dp)
                    ) { Text("Exportar backup criptografado") }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    OutlinedTextField(
                        value = restorePassword,
                        onValueChange = { restorePassword = it },
                        label = { Text("Senha do backup para restaurar") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedButton(
                        onClick = {
                            if (restorePassword.isEmpty()) {
                                backupLocalError = "Digite a senha do backup antes de escolher o arquivo."
                            } else {
                                backupLocalError = null
                                importBackupLauncher.launch(arrayOf("*/*"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(28.dp)
                    ) { Text("Restaurar de um backup") }
                    val notice = backupLocalError ?: state.backupNotice
                    if (notice != null) {
                        Text(
                            notice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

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
