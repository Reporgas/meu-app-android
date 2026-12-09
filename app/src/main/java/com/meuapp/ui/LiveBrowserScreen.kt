package com.meuapp.ui

import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.meuapp.SynapseViewModel

/**
 * Tela do navegador vivo (protótipo, v2.3).
 *
 * Um WebView dentro do app. A IA dirige a página pelo chat (ferramentas
 * browse_open, browse_read, browse_tap, browse_type, browse_navigate) e
 * o usuário pode assumir o controle a qualquer momento.
 *
 * Os limites estão escritos na tela, em português, sem prometer o que o
 * protótipo não faz: login, CAPTCHA e sites com proteção anti-robô travam
 * a IA — nesses casos o usuário toca em "Assumir controle" e faz ele mesmo.
 */
@Composable
fun LiveBrowserScreen(viewModel: SynapseViewModel) {
    val state by viewModel.state.collectAsState()
    var urlInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text("Navegador vivo — protótipo")
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "A IA lê a página e toca em botões por você, pelo chat. " +
                "Mas seja direto: login, CAPTCHA e sites que bloqueiam robôs travam a IA — " +
                "ela não consegue passar por eles. Nesses casos, toque em \"Assumir controle\" e faça você mesmo na página."
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            placeholder = { Text("Digite um site, ex.: tenisbard.com.br") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = { viewModel.navigateBrowser(urlInput) },
                enabled = urlInput.isNotBlank()
            ) { Text("Ir") }
            OutlinedButton(onClick = { viewModel.browserGoBack() }) { Text("Voltar") }
            OutlinedButton(onClick = { viewModel.readBrowserPage() }) { Text("Ler página") }
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (state.browserUrl.isNotBlank()) {
            Text("Aberto agora: ${state.browserUrl}")
        }
        if (state.browserLoading) {
            Text("Carregando…")
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (state.browserUserControl) {
            Text("Você está no controle — toque na página normalmente. A IA não vai mexer nela enquanto você estiver no controle.")
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = { viewModel.setBrowserUserControl(false) }) {
                Text("Devolver o controle à IA")
            }
        } else {
            OutlinedButton(onClick = { viewModel.setBrowserUserControl(true) }) {
                Text("Assumir controle")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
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
