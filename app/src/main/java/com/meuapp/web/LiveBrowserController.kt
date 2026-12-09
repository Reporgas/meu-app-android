package com.meuapp.web

import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import com.meuapp.ai.MiniJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class BrowserPage(
    val title: String,
    val url: String,
    val text: String,
    val linkCount: Int
)

data class ClickableItem(val index: Int, val tag: String, val text: String)

/**
 * Navegador vivo do Synapse v2.3 (protótipo) — parte 2.
 *
 * Um WebView dentro do app, que a IA dirige por JavaScript (ler a página,
 * listar botões/links, tocar num deles, digitar num campo, rolar) e que o
 * usuário pode assumir a qualquer momento na aba Navegador.
 *
 * LIMITES HONESTOS (também escritos na tela, em português):
 * - A IA só enxerga o que o JavaScript devolve: título, texto visível e os
 *   elementos clicáveis da página. Ela não "vê" a página como uma pessoa.
 * - Login, CAPTCHA e sites com proteção anti-robô travam a IA: ela não
 *   consegue passar por eles. Nesses casos o usuário assume o controle e
 *   faz ele mesmo — o app nunca finge que conseguiu.
 * - Páginas pesadas ou com muito JavaScript podem demorar; cada comando
 *   tem um limite de 15 segundos e depois desiste com aviso.
 * - O WebView usa o contexto da aplicação e precisa de internet (a
 *   permissão INTERNET já existe desde a v1; nenhuma permissão nova).
 *
 * O WebView é criado no construtor (na thread principal, onde o ViewModel
 * nasce) e reutilizado pela tela de Compose — por isso ele vive aqui, no
 * ViewModel, e não dentro da tela.
 */
class LiveBrowserController(context: Context) {

    /** Chamado quando a página muda de URL ou termina de carregar. */
    var onUrlChanged: (String) -> Unit = {}

    /** Chamado quando o carregamento começa/termina (para o indicador da tela). */
    var onLoadingChanged: (Boolean) -> Unit = {}

    val webView: WebView = WebView(context.applicationContext).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.loadsImagesAutomatically = true
        webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                onLoadingChanged(true)
                if (url != null) onUrlChanged(url)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                onLoadingChanged(false)
                if (url != null) onUrlChanged(url)
            }

            // Deixa a navegação dentro do WebView (não abre o navegador externo).
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean = false
        }
    }

    /** URL atual do WebView, ou "" quando nenhuma página foi aberta ainda. */
    val currentUrl: String
        get() = webView.url.orEmpty()

    /** True quando alguma página já foi carregada pelo menos uma vez. */
    var hasPage: Boolean = false
        private set

    /**
     * Abre uma URL no WebView. A URL já vem normalizada (WebUrl.normalize);
     * sem esquema válido, nada acontece e o chamador avisa o usuário.
     */
    suspend fun load(rawUrl: String): Boolean {
        val url = WebUrl.normalize(rawUrl) ?: return false
        hasPage = true
        withContext(Dispatchers.Main) { webView.loadUrl(url) }
        return true
    }

    /** Volta uma página no histórico do WebView; false quando não há para onde voltar. */
    suspend fun goBack(): Boolean {
        if (!webView.canGoBack()) return false
        withContext(Dispatchers.Main) { webView.goBack() }
        return true
    }

    /** Lê a página atual: título, URL, texto visível e quantos links ela tem. */
    suspend fun readPage(): BrowserPage? {
        val json = eval(BrowserJs.readPage()) ?: return null
        val obj = MiniJson.parseObject(json) ?: return null
        return BrowserPage(
            title = obj["title"] as? String ?: "",
            url = obj["url"] as? String ?: currentUrl,
            text = obj["text"] as? String ?: "",
            linkCount = (obj["links"] as? Number)?.toInt() ?: 0
        )
    }

    /** Lista os elementos clicáveis visíveis da página, na ordem dos índices. */
    suspend fun listClickables(): List<ClickableItem> {
        val json = eval(BrowserJs.listClickables()) ?: return emptyList()
        val obj = MiniJson.parseObject(json) ?: return emptyList()
        val items = obj["items"] as? List<*> ?: return emptyList()
        return items.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            val index = (map["index"] as? Number)?.toInt() ?: return@mapNotNull null
            ClickableItem(
                index = index,
                tag = map["tag"] as? String ?: "",
                text = map["text"] as? String ?: ""
            )
        }
    }

    /** Toca no elemento clicável de índice [index]; false quando não existe ou falhou. */
    suspend fun click(index: Int): Result<String> {
        val json = eval(BrowserJs.clickByIndex(index)) ?: return Result.failure(
            Exception("O navegador não respondeu a tempo. Tente de novo ou assuma o controle.")
        )
        val obj = MiniJson.parseObject(json)
            ?: return Result.failure(Exception("Não entendi a resposta da página."))
        return if (obj["ok"] == true) {
            Result.success("Toquei em \"${obj["clicked"] as? String ?: "elemento"}\".")
        } else {
            Result.failure(Exception(obj["error"] as? String ?: "Não consegui tocar nesse elemento."))
        }
    }

    /**
     * Digita [value] num campo da página. Sem [index], usa o primeiro campo
     * visível; com [index], usa o campo de índice [index].
     */
    suspend fun type(value: String, index: Int? = null): Result<String> {
        val json = eval(BrowserJs.typeInto(value, index)) ?: return Result.failure(
            Exception("O navegador não respondeu a tempo. Tente de novo ou assuma o controle.")
        )
        val obj = MiniJson.parseObject(json)
            ?: return Result.failure(Exception("Não entendi a resposta da página."))
        return if (obj["ok"] == true) {
            Result.success("Digitei no campo \"${obj["field"] as? String ?: "campo"}\".")
        } else {
            Result.failure(Exception(obj["error"] as? String ?: "Não consegui digitar nessa página."))
        }
    }

    /** Rola a página [dy] pixels (negativo = para cima). */
    suspend fun scroll(dy: Int): Boolean {
        return eval(BrowserJs.scrollBy(dy)) != null
    }

    /**
     * Executa JavaScript no WebView e devolve o resultado como texto.
     * O evaluateJavascript devolve o valor serializado em JSON — quando o JS
     * retorna JSON.stringify(...), o resultado chega como uma string JSON
     * entre aspas, que aqui é desembrulhada. Tempo limite: 15 segundos.
     */
    private suspend fun eval(js: String): String? = withTimeoutOrNull(15_000) {
        val raw = withContext(Dispatchers.Main) {
            suspendCancellableCoroutine<String?> { cont ->
                try {
                    webView.evaluateJavascript(js) { result -> cont.resume(result) }
                } catch (_: Exception) {
                    cont.resume(null)
                }
            }
        } ?: return@withTimeoutOrNull null
        BrowserJs.unquoteJsonString(raw)
    }
}
