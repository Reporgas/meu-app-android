package com.meuapp.ui

import android.view.ViewGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    Column(modifier = Modifier.fillMaxSize()) {
        // Barra de endereço fixa no topo.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                placeholder = { Text("Digite um site, ex.: tenisbard.com.br") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { viewModel.navigateBrowser(urlInput) },
                enabled = urlInput.isNotBlank()
            ) { Text("Ir") }
        }
        // Atalhos para os sites que o usuário mais usa.
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for ((label, url) in quickSites) {
                OutlinedButton(onClick = { viewModel.navigateBrowser(url) }) { Text(label) }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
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
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
        if (state.browserLoading) {
            Text(
                "Carregando…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
        if (state.browserUserControl) {
            Text(
                "Você está no controle — toque na página normalmente. A IA não vai mexer nela.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
        Text(
            "Login e CAPTCHA travam a IA — nesses casos, assuma o controle e faça você mesmo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        if (state.browserUrl.isBlank()) {
            // Estado vazio de verdade: sem página aberta, mostra texto e
            // atalhos — nunca um WebView branco.
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.Public,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Nenhuma página aberta", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Digite um endereço acima ou toque num atalho para começar. " +
                        "A IA pode ler a página e tocar em botões por você, pelo chat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
