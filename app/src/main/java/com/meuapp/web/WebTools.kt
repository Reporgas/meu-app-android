package com.meuapp.web

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Ferramentas web do Synapse v2.3 — parte 1.
 *
 * Tudo aqui é Kotlin puro (sem classes do Android), para poder ser testado
 * em JVM local. A rede usa HttpURLConnection, igual aos provedores de IA.
 *
 * Regras: nenhuma chave, nenhum serviço pago. A busca usa o endpoint HTML
 * do DuckDuckGo, que não exige chave nem cadastro. Se o DuckDuckGo bloquear
 * ou a rede falhar, o erro vem em português e o app avisa — nunca inventa
 * resultado.
 */

/** Uma URL normalizada e validada, ou null quando não dá para usar. */
object WebUrl {

    /** Aceita "site.com", "www.site.com" e "https://site.com"; só http/https. */
    fun normalize(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        // Outro esquema (ftp://, file://...) não vira https — rejeita.
        if (trimmed.contains("://") &&
            !trimmed.startsWith("http://") && !trimmed.startsWith("https://")
        ) {
            return null
        }
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else if (trimmed.startsWith("www.")) {
            "https://$trimmed"
        } else if (trimmed.contains(".") && !trimmed.contains(" ")) {
            "https://$trimmed"
        } else {
            return null
        }
        return try {
            val url = URL(withScheme)
            if (url.protocol != "http" && url.protocol != "https") null else withScheme
        } catch (_: Exception) {
            null
        }
    }

    /** True quando o texto contém um link http(s) ou www. — usado pelo roteador. */
    private val urlRegex = Regex("""https?://\S+|www\.\S+""")

    fun containsUrl(text: String): Boolean = urlRegex.containsMatchIn(text)

    fun extractUrl(text: String): String? =
        urlRegex.find(text)?.value?.trimEnd('.', ',', ')', ']', '"', '\'')
}

/** Extração de texto legível a partir de HTML. */
object HtmlText {

    private val scriptStyleRegex =
        Regex("(?is)<(script|style|noscript|template)[^>]*>.*?</\\1>")
    private val commentRegex = Regex("(?s)<!--.*?-->")
    private val tagRegex = Regex("<[^>]+>")
    private val numericEntityRegex = Regex("&#(\\d+);|&#x([0-9a-fA-F]+);")
    private val whitespaceRegex = Regex("\\s+")

    /** Título da página (<title>), ou "" quando não há. */
    fun extractTitle(html: String): String {
        val match = Regex("(?is)<title[^>]*>(.*?)</title>").find(html) ?: return ""
        return decodeEntities(match.groupValues[1]).replace(whitespaceRegex, " ").trim()
    }

    /**
     * Texto visível da página: remove script/style, comentários e tags,
     * decodifica entidades e colapsa espaços. O resultado é cortado em
     * [maxChars] caracteres.
     */
    fun toText(html: String, maxChars: Int = 8000): String {
        var text = scriptStyleRegex.replace(html, " ")
        text = commentRegex.replace(text, " ")
        text = tagRegex.replace(text, " ")
        text = decodeEntities(text)
        text = whitespaceRegex.replace(text, " ").trim()
        return if (text.length > maxChars) text.take(maxChars) else text
    }

    /** Decodifica as entidades HTML mais comuns e as numéricas. */
    fun decodeEntities(text: String): String {
        var out = text
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
        out = numericEntityRegex.replace(out) { match ->
            val code = match.groupValues[1].toIntOrNull()
                ?: match.groupValues[2].toIntOrNull(16)
            if (code != null && code in 1..0x10FFFF) code.toChar().toString() else match.value
        }
        return out
    }
}

data class WebSearchResult(val title: String, val url: String, val snippet: String)

/**
 * Lê os resultados da página HTML do DuckDuckGo.
 *
 * A página de resultados usa âncoras com classe "result__a" para o título
 * e o link, e "result__snippet" para o resumo. Os links vêm embrulhados
 * como /l/?uddg=<url codificada> — o parser desembrulha.
 */
object DuckDuckGoParser {

    private val linkRegex =
        Regex("""(?is)<a[^>]*class="result__a"[^>]*href="([^"]+)"[^>]*>(.*?)</a>""")
    private val snippetRegex =
        Regex("""(?is)<a[^>]*class="result__snippet"[^>]*>(.*?)</a>""")

    fun parse(html: String, maxResults: Int = 8): List<WebSearchResult> {
        val links = linkRegex.findAll(html).toList()
        val snippets = snippetRegex.findAll(html).map {
            HtmlText.toText(it.groupValues[1], 300)
        }.toList()
        return links.take(maxResults).mapIndexed { index, match ->
            val rawHref = HtmlText.decodeEntities(match.groupValues[1])
            val url = unwrap(rawHref)
            val title = HtmlText.toText(match.groupValues[1], 200).ifBlank { url }
            val snippet = snippets.getOrNull(index).orEmpty()
            WebSearchResult(title, url, snippet)
        }.filter { it.url.isNotBlank() }
    }

    /** Desembrulha o redirecionador do DuckDuckGo (/l/?uddg=...). */
    fun unwrap(href: String): String {
        if (!href.contains("uddg=")) return href
        return try {
            val encoded = href.substringAfter("uddg=").substringBefore("&")
            URLDecoder.decode(encoded, "UTF-8")
        } catch (_: Exception) {
            href
        }
    }
}

/**
 * Busca na web sem chave: consulta o endpoint HTML do DuckDuckGo
 * (https://html.duckduckgo.com/html/?q=...) com um User-Agent de navegador.
 * Bloqueante — chamar sempre fora da thread principal.
 */
object WebSearch {

    const val MAX_RESULTS = 8
    private const val SEARCH_URL = "https://html.duckduckgo.com/html/?q="
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36"

    fun search(query: String): Result<List<WebSearchResult>> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Digite o que você quer pesquisar."))
        }
        return try {
            val url = URL(SEARCH_URL + URLEncoder.encode(trimmed, "UTF-8"))
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept-Language", "pt-BR,pt;q=0.9")
                connectTimeout = 10_000
                readTimeout = 15_000
            }
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                return Result.failure(
                    Exception("A busca na web respondeu com erro HTTP $code. Tente de novo em instantes.")
                )
            }
            // Leitura limitada (a página de resultados pode ser grande).
            val bytes = ByteArray(200_000)
            var readTotal = 0
            val stream = connection.inputStream
            while (readTotal < bytes.size) {
                val read = stream.read(bytes, readTotal, bytes.size - readTotal)
                if (read == -1) break
                readTotal += read
            }
            stream.close()
            val html = String(bytes, 0, readTotal, Charsets.UTF_8)
            val results = DuckDuckGoParser.parse(html, MAX_RESULTS)
            if (results.isEmpty()) {
                Result.failure(Exception("A busca não retornou resultados para \"$trimmed\"."))
            } else {
                Result.success(results)
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Não consegui buscar na web agora (${e.message ?: "sem conexão"}). " +
                    "Confira a internet e tente de novo.")
            )
        }
    }
}

data class PageContent(val title: String, val url: String, val text: String)

/**
 * Baixa uma página e devolve título + texto legível.
 * Bloqueante — chamar sempre fora da thread principal. O corpo lido é
 * limitado para não estourar a memória do celular; o texto devolvido é
 * cortado em [maxChars].
 */
object PageFetcher {

    const val DEFAULT_MAX_CHARS = 8000
    private const val MAX_BYTES = 300_000
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36"

    fun fetch(rawUrl: String, maxChars: Int = DEFAULT_MAX_CHARS): Result<PageContent> {
        val urlText = WebUrl.normalize(rawUrl)
            ?: return Result.failure(IllegalArgumentException("Essa URL não parece válida: \"$rawUrl\"."))
        return try {
            val url = URL(urlText)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept-Language", "pt-BR,pt;q=0.9")
                connectTimeout = 10_000
                readTimeout = 15_000
                instanceFollowRedirects = true
            }
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                return Result.failure(
                    Exception("A página respondeu com erro HTTP $code e não consegui ler o conteúdo.")
                )
            }
            val contentType = connection.contentType.orEmpty()
            if (!contentType.contains("text", ignoreCase = true) &&
                !contentType.contains("html", ignoreCase = true) &&
                contentType.isNotBlank()
            ) {
                return Result.failure(
                    Exception("Essa URL não é uma página de texto (tipo: $contentType).")
                )
            }
            // Leitura limitada em bytes (readNBytes só existe no Android 13+;
            // minSdk é 24, então o limite é feito na mão).
            val bytes = ByteArray(MAX_BYTES)
            var readTotal = 0
            val stream = connection.inputStream
            while (readTotal < MAX_BYTES) {
                val read = stream.read(bytes, readTotal, MAX_BYTES - readTotal)
                if (read == -1) break
                readTotal += read
            }
            stream.close()
            val html = String(bytes, 0, readTotal, Charsets.UTF_8)
            val title = HtmlText.extractTitle(html)
            val text = HtmlText.toText(html, maxChars)
            if (text.isBlank()) {
                Result.failure(Exception("A página abriu, mas não encontrei texto legível nela."))
            } else {
                Result.success(PageContent(title, urlText, text))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Não consegui abrir \"$urlText\" (${e.message ?: "sem conexão"}). " +
                    "Confira a URL e a internet e tente de novo.")
            )
        }
    }
}

/**
 * Comandos JavaScript do navegador vivo (parte 2).
 *
 * São strings puras — o LiveBrowserController só as executa no WebView com
 * evaluateJavascript. Todos devolvem JSON.stringify(...) para o resultado
 * chegar ao Kotlin como uma string JSON que o MiniJson consegue ler.
 *
 * O seletor de elementos clicáveis é o mesmo em listar/clicar/digitar,
 * para o índice ser estável entre as chamadas.
 */
object BrowserJs {

    /**
     * Elementos que o usuário tocaria: links, botões e campos de envio.
     * O índice é a posição na lista devolvida por [listClickables].
     */
    const val CLICKABLE_SELECTOR = "a, button, input[type=submit], input[type=button], [role=button]"

    /** Elementos em que dá para digitar: campos de texto, busca, e-mail, senha e áreas de texto. */
    const val FIELD_SELECTOR = "input[type=text], input[type=search], input[type=email], " +
        "input[type=password], input[type=url], input[type=tel], input:not([type]), textarea"

    /** Escapa um texto para dentro de uma string JSON/JS (aspas, barras, quebras). */
    fun jsString(value: String): String {
        val out = StringBuilder("\"")
        for (c in value) {
            when (c) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                else -> out.append(c)
            }
        }
        out.append("\"")
        return out.toString()
    }

    /** Título, URL, texto visível (cortado) e quantidade de links da página atual. */
    fun readPage(maxChars: Int = 8000): String =
        "(function(){return JSON.stringify({title: document.title || '', url: location.href, " +
            "text: (document.body ? document.body.innerText : '').slice(0, $maxChars), " +
            "links: document.links ? document.links.length : 0});})()"

    /** Lista os elementos clicáveis visíveis: [{index, tag, text}]. No máximo 40. */
    fun listClickables(): String =
        "(function(){var els = Array.prototype.slice.call(document.querySelectorAll(" +
            jsString(CLICKABLE_SELECTOR) + ")); var out = []; var n = 0; " +
            "for (var i = 0; i < els.length && n < 40; i++) { var el = els[i]; " +
            "var r = el.getBoundingClientRect(); if (r.width === 0 || r.height === 0) continue; " +
            "var t = (el.innerText || el.value || el.getAttribute('aria-label') || '').trim().replace(/\\s+/g, ' '); " +
            "if (!t) continue; out.push({index: n, tag: el.tagName.toLowerCase(), text: t.slice(0, 60)}); n++; } " +
            "return JSON.stringify({items: out});})()"

    /** Toca no elemento clicável de índice [index] (mesma ordem de listClickables). */
    fun clickByIndex(index: Int): String =
        "(function(){var els = Array.prototype.slice.call(document.querySelectorAll(" +
            jsString(CLICKABLE_SELECTOR) + ")); var vis = []; " +
            "for (var i = 0; i < els.length; i++) { var r = els[i].getBoundingClientRect(); " +
            "if (r.width === 0 || r.height === 0) continue; " +
            "var t = (els[i].innerText || els[i].value || els[i].getAttribute('aria-label') || '').trim(); " +
            "if (!t) continue; vis.push(els[i]); } " +
            "if ($index < 0 || $index >= vis.length) return JSON.stringify({ok: false, error: 'índice fora da lista'}); " +
            "vis[$index].click(); return JSON.stringify({ok: true, clicked: (vis[$index].innerText || '').trim().slice(0, 60)});})()"

    /**
     * Digita [value] num campo de texto. Sem [index], usa o primeiro campo
     * visível; com [index], usa o campo de índice [index] na ordem dos campos.
     * Dispara os eventos input/change para o site reagir como se você tivesse digitado.
     */
    fun typeInto(value: String, index: Int? = null): String {
        val pick = if (index == null) {
            "fields[0]"
        } else {
            "fields[$index]"
        }
        return "(function(){var fields = Array.prototype.slice.call(document.querySelectorAll(" +
            jsString(FIELD_SELECTOR) + ")).filter(function(f){ var r = f.getBoundingClientRect(); " +
            "return r.width > 0 && r.height > 0 && !f.disabled && !f.readOnly; }); " +
            "if (fields.length === 0) return JSON.stringify({ok: false, error: 'nenhum campo para digitar nesta página'}); " +
            "var field = $pick; " +
            "if (!field) return JSON.stringify({ok: false, error: 'índice de campo fora da lista'}); " +
            "field.focus(); " +
            "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value') || " +
            "Object.getOwnPropertyDescriptor(window.HTMLTextAreaElement.prototype, 'value'); " +
            "if (setter && setter.set) { setter.set.call(field, ${jsString(value)}); } " +
            "else { field.value = ${jsString(value)}; } " +
            "field.dispatchEvent(new Event('input', {bubbles: true})); " +
            "field.dispatchEvent(new Event('change', {bubbles: true})); " +
            "return JSON.stringify({ok: true, field: field.name || field.placeholder || field.type || 'campo'});})()"
    }

    /** Rola a página [dy] pixels para baixo (negativo = para cima). */
    fun scrollBy(dy: Int): String =
        "(function(){window.scrollBy(0, $dy); return JSON.stringify({ok: true, y: window.scrollY});})()"

    /**
     * Desembrulha uma string JSON ("...") devolvida pelo evaluateJavascript.
     * Retorna null quando o valor é "null" ou não é uma string.
     * (Kotlin puro, para poder ser testado em JVM local.)
     */
    fun unquoteJsonString(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed == "null" || trimmed.length < 2 || !trimmed.startsWith("\"")) return null
        val out = StringBuilder()
        var i = 1
        while (i < trimmed.length) {
            val c = trimmed[i]
            if (c == '"' && i == trimmed.length - 1) break
            if (c == '\\' && i + 1 < trimmed.length) {
                when (val e = trimmed[i + 1]) {
                    '"' -> out.append('"')
                    '\\' -> out.append('\\')
                    '/' -> out.append('/')
                    'n' -> out.append('\n')
                    'r' -> out.append('\r')
                    't' -> out.append('\t')
                    'b' -> out.append('\b')
                    'f' -> out.append('\u000C')
                    'u' -> {
                        if (i + 5 < trimmed.length) {
                            val code = trimmed.substring(i + 2, i + 6).toIntOrNull(16)
                            if (code != null) out.append(code.toChar())
                            i += 4
                        }
                    }
                    else -> out.append(e)
                }
                i += 2
            } else {
                out.append(c)
                i++
            }
        }
        return out.toString()
    }
}
