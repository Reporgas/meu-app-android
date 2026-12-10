package com.meuapp.ui

import android.view.ViewGroup
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.meuapp.SynapseViewModel

/**
 * Tela do navegador vivo (protótipo).
 *
 * Um WebView dentro do app. A IA dirige a página pelo chat (ferramentas
 * browse_open, browse_read, browse_tap, browse_type, browse_navigate) e
 * o usuário pode assumir o controle a qualquer momento.
 *
 * Ordem da tela: barra de endereço no topo, atalhos logo abaixo, depois
 * os controles (voltar, ler, assumir controle) e só então a página.
 * Enquanto nenhuma página foi aberta, aparece um estado vazio de verdade
 * — não um WebView branco. Os limites estão escritos na tela, em
 * português, sem prometer o que o protótipo não faz: login, CAPTCHA e
 * sites com proteção anti-robô travam a IA.
 */
@Composable
fun LiveBrowserScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var urlInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Barra de endereço em pílula, sem borda.
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                placeholder = {
                    Text("Digite um site, ex: tenisbard.com.br", color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                leadingIcon = {
                    Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                shape = RoundedCornerShape(28.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = {
                    if (urlInput.isNotBlank()) viewModel.navigateBrowser(urlInput.trim())
                }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.weight(1f)
            )
            FilledIconButton(
                onClick = { if (urlInput.isNotBlank()) viewModel.navigateBrowser(urlInput.trim()) },
                enabled = urlInput.isNotBlank(),
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Filled.ArrowForward, contentDescription = "Ir")
            }
        }
        // Atalhos para os sites que o usuário mais usa.
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
        ) {
            items(quickSites) { (label, url) ->
                AssistChip(
                    onClick = { viewModel.navigateBrowser(url) },
                    label = {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    shape = RoundedCornerShape(28.dp),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = null
                )
            }
        }
        // Controles do navegador vivo (mesma lógica de antes).
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(onClick = { viewModel.browserGoBack() }) { Text("Voltar") }
            OutlinedButton(onClick = { viewModel.readBrowserPage() }) { Text("Ler página") }
            Spacer(modifier = Modifier.weight(1f))
            if (state.browserUserControl) {
                OutlinedButton(onClick = { viewModel.setBrowserUserControl(false) }) {
                    Text("Devolver à IA")
                }
            } else {
                OutlinedButton(onClick = { viewModel.setBrowserUserControl(true) }) {
                    Text("Assumir controle")
                }
            }
        }
        if (state.browserUrl.isNotBlank()) {
            Text(
                "Aberto agora: ${state.browserUrl}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        if (state.browserLoading) {
            Text(
                "Carregando…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        if (state.browserUserControl) {
            Text(
                "Você está no controle — toque na página normalmente. A IA não vai mexer nela.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Text(
            "Login e CAPTCHA travam a IA — nesses casos, assuma o controle e faça você mesmo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        if (state.browserUrl.isBlank()) {
            // Estado vazio de verdade: sem página aberta, mostra texto e
            // atalhos — nunca um WebView branco.
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(96.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Nenhuma página aberta",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Digite um endereço acima ou toque num atalho para começar. " +
                        "A IA pode ler a página e tocar em botões por você, pelo chat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        } else {
            // O mesmo WebView do ViewModel: a IA e a tela compartilham a página.
            AndroidView(
                factory = {
                    val webView = viewModel.liveBrowser.webView
                    (webView.parent as? ViewGroup)?.removeView(webView)
                    webView
                },
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }
}

private val quickSites = listOf(
    "Google" to "https://www.google.com",
    "Bard" to "https://tenisbard.com.br",
    "YouTube" to "https://www.youtube.com",
    "OLX" to "https://www.olx.com.br",
    "Mercado Livre" to "https://www.mercadolivre.com.br"
)
