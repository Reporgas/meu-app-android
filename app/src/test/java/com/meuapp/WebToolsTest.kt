package com.meuapp

import com.meuapp.ai.AiRouter
import com.meuapp.ai.ToolCallParser
import com.meuapp.web.BrowserJs
import com.meuapp.web.DuckDuckGoParser
import com.meuapp.web.HtmlText
import com.meuapp.web.WebUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WebToolsTest {

    // --- HtmlText ---

    @Test
    fun toTextStripsTagsScriptsAndCollapsesWhitespace() {
        val html = "<html><head><title>T</title><style>.a{color:red}</style>" +
            "<script>var x = 1;</script></head><body><h1>Olá   mundo</h1>" +
            "<p>Texto &amp; mais <b>negrito</b></p><!-- comentário --></body></html>"
        val text = HtmlText.toText(html)
        assertFalse(text.contains("<h1>"))
        assertFalse(text.contains("color:red"))
        assertFalse(text.contains("var x"))
        assertFalse(text.contains("comentário"))
        assertTrue(text.contains("Olá mundo"))
        assertTrue(text.contains("Texto & mais negrito"))
    }

    @Test
    fun toTextDecodesNumericEntities() {
        assertEquals("AéB", HtmlText.toText("A&#233;B"))
        assertEquals("AéB", HtmlText.toText("A&#xe9;B"))
    }

    @Test
    fun toTextRespectsMaxChars() {
        val text = HtmlText.toText("<p>" + "x".repeat(100) + "</p>", maxChars = 10)
        assertEquals(10, text.length)
    }

    @Test
    fun extractTitleFindsTitle() {
        assertEquals("Tênis Bard", HtmlText.extractTitle("<html><head><title>Tênis Bard</title></head></html>"))
        assertEquals("", HtmlText.extractTitle("<html><body>sem título</body></html>"))
    }

    // --- DuckDuckGoParser ---

    private val sampleResultsHtml = """
        <div class="result">
          <a class="result__a" href="/l/?uddg=https%3A%2F%2Fwww.tenisbard.com.br%2F&amp;rut=x">Tênis Bard</a>
          <a class="result__snippet" href="#">Loja de tênis em Curitiba</a>
        </div>
        <div class="result">
          <a class="result__a" href="https://example.com/pagina">Exemplo Direto</a>
          <a class="result__snippet" href="#">Resumo do exemplo</a>
        </div>
    """.trimIndent()

    @Test
    fun parseFindsTitleUrlAndSnippet() {
        val results = DuckDuckGoParser.parse(sampleResultsHtml)
        assertEquals(2, results.size)
        assertEquals("Tênis Bard", results[0].title)
        assertEquals("https://www.tenisbard.com.br/", results[0].url)
        assertEquals("Loja de tênis em Curitiba", results[0].snippet)
        assertEquals("Exemplo Direto", results[1].title)
        assertEquals("https://example.com/pagina", results[1].url)
        assertEquals("Resumo do exemplo", results[1].snippet)
    }

    @Test
    fun parseRespectsMaxResults() {
        assertEquals(1, DuckDuckGoParser.parse(sampleResultsHtml, maxResults = 1).size)
    }

    @Test
    fun parseEmptyHtmlReturnsEmpty() {
        assertTrue(DuckDuckGoParser.parse("<html><body>nada aqui</body></html>").isEmpty())
    }

    @Test
    fun unwrapKeepsDirectLinks() {
        assertEquals(
            "https://example.com/x",
            DuckDuckGoParser.unwrap("https://example.com/x")
        )
    }

    // --- WebUrl ---

    @Test
    fun normalizeAddsHttps() {
        assertEquals("https://tenisbard.com.br", WebUrl.normalize("tenisbard.com.br"))
        assertEquals("https://www.tenisbard.com.br", WebUrl.normalize("www.tenisbard.com.br"))
        assertEquals("https://tenisbard.com.br", WebUrl.normalize("https://tenisbard.com.br"))
        assertEquals("http://exemplo.com", WebUrl.normalize("http://exemplo.com"))
    }

    @Test
    fun normalizeRejectsInvalid() {
        assertNull(WebUrl.normalize(null))
        assertNull(WebUrl.normalize(""))
        assertNull(WebUrl.normalize("   "))
        assertNull(WebUrl.normalize("ftp://exemplo.com"))
        assertNull(WebUrl.normalize("só palavras sem ponto"))
        assertNull(WebUrl.normalize("tem espaço.com"))
    }

    @Test
    fun containsUrlAndExtractUrl() {
        assertTrue(WebUrl.containsUrl("olha esse link https://tenisbard.com.br/corda"))
        assertTrue(WebUrl.containsUrl("abre o www.exemplo.com pra mim"))
        assertFalse(WebUrl.containsUrl("só uma pergunta sem link"))
        assertEquals(
            "https://tenisbard.com.br/corda",
            WebUrl.extractUrl("resuma https://tenisbard.com.br/corda, por favor.")
        )
        assertNull(WebUrl.extractUrl("sem link aqui"))
    }

    // --- BrowserJs ---

    @Test
    fun jsStringEscapesQuotesAndNewlines() {
        assertEquals("\"a\\\"b\\\\c\\nd\"", BrowserJs.jsString("a\"b\\c\nd"))
        assertEquals("\"simples\"", BrowserJs.jsString("simples"))
    }

    @Test
    fun readPageJsReturnsJsonWithTitleAndText() {
        val js = BrowserJs.readPage()
        assertTrue(js.contains("JSON.stringify"))
        assertTrue(js.contains("document.title"))
        assertTrue(js.contains("innerText"))
        assertTrue(js.contains("location.href"))
    }

    @Test
    fun listClickablesJsUsesSameSelectorAsClick() {
        val list = BrowserJs.listClickables()
        val click = BrowserJs.clickByIndex(2)
        assertTrue(list.contains(BrowserJs.CLICKABLE_SELECTOR))
        assertTrue(click.contains(BrowserJs.CLICKABLE_SELECTOR))
        assertTrue(list.contains("JSON.stringify({items:"))
        assertTrue(click.contains("vis[2].click()"))
    }

    @Test
    fun typeIntoJsEscapesValueAndDispatchesEvents() {
        val js = BrowserJs.typeInto("busca \"com aspas\"", index = 1)
        assertTrue(js.contains("fields[1]"))
        assertTrue(js.contains("busca \\\"com aspas\\\""))
        assertTrue(js.contains("dispatchEvent(new Event('input'"))
        assertTrue(js.contains("dispatchEvent(new Event('change'"))
    }

    @Test
    fun typeIntoWithoutIndexUsesFirstField() {
        assertTrue(BrowserJs.typeInto("x").contains("fields[0]"))
    }

    @Test
    fun scrollByJsMovesWindow() {
        val js = BrowserJs.scrollBy(-300)
        assertTrue(js.contains("window.scrollBy(0, -300)"))
    }

    @Test
    fun unquoteJsonStringDecodesEvaluateJavascriptResult() {
        assertEquals("olá", BrowserJs.unquoteJsonString("\"olá\""))
        assertEquals("a\"b\nc", BrowserJs.unquoteJsonString("\"a\\\"b\\nc\""))
        assertEquals("{\"ok\":true}", BrowserJs.unquoteJsonString("\"{\\\"ok\\\":true}\""))
        assertNull(BrowserJs.unquoteJsonString("null"))
        assertNull(BrowserJs.unquoteJsonString("123"))
        assertNull(BrowserJs.unquoteJsonString(""))
    }

    // --- AiRouter: detecção de tarefa web ---

    @Test
    fun isWebTaskDetectsSearchLinksAndBrowse() {
        assertTrue(AiRouter.isWebTask("pesquise na web o preço da Hyper-G"))
        assertTrue(AiRouter.isWebTask("busque notícias sobre tênis"))
        assertTrue(AiRouter.isWebTask("resuma https://tenisbard.com.br/corda"))
        assertTrue(AiRouter.isWebTask("abre o site da Bard pra mim"))
        assertTrue(AiRouter.isWebTask("quanto custa a Hyper-G?"))
        assertTrue(AiRouter.isWebTask("clica no botão de comprar"))
        assertFalse(AiRouter.isWebTask("abre o WhatsApp"))
        assertFalse(AiRouter.isWebTask("que horas são?"))
    }

    // --- ToolCallParser: novas ferramentas ---

    @Test
    fun webSearchToolParses() {
        val reply = "```tool\n{\"name\": \"web_search\", \"args\": {\"query\": \"preço Hyper-G\"}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertEquals(1, parsed.calls.size)
        assertEquals("web_search", parsed.calls[0].name)
        assertTrue(parsed.rejected.isEmpty())
    }

    @Test
    fun webSearchWithoutQueryIsRejected() {
        val reply = "```tool\n{\"name\": \"web_search\", \"args\": {}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertTrue(parsed.calls.isEmpty())
        assertEquals(1, parsed.rejected.size)
    }

    @Test
    fun browseToolsParse() {
        val reply = "```tool\n{\"name\": \"browse_open\", \"args\": {\"url\": \"https://exemplo.com\"}}\n```\n" +
            "```tool\n{\"name\": \"browse_tap\", \"args\": {\"index\": 2}}\n```\n" +
            "```tool\n{\"name\": \"browse_type\", \"args\": {\"text\": \"tênis\"}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertEquals(listOf("browse_open", "browse_tap", "browse_type"), parsed.calls.map { it.name })
        assertTrue(parsed.rejected.isEmpty())
    }

    @Test
    fun browseTapNegativeIndexIsRejected() {
        val reply = "```tool\n{\"name\": \"browse_tap\", \"args\": {\"index\": -1}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertTrue(parsed.calls.isEmpty())
        assertEquals(1, parsed.rejected.size)
    }
}
