package com.meuapp.ai

import com.meuapp.actions.AppLauncher
import com.meuapp.actions.PhoneActions
import com.meuapp.createapp.CheckIssue
import com.meuapp.createapp.GeneratedProject
import com.meuapp.createapp.ProjectGenerator
import com.meuapp.createapp.SelfCheck
import com.meuapp.data.MemoryStore
import com.meuapp.web.LiveBrowserController
import com.meuapp.web.PageFetcher
import com.meuapp.web.WebSearch
import com.meuapp.web.WebUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Result of running one tool call. `statusLine` is the short line shown
 * in the chat ("✓ Abriu o WhatsApp." / "✗ Não encontrei...").
 * `failedDraft` is set only when create_app_draft ran and its self-check
 * failed, so the caller can ask the model for a fix.
 */
data class ToolResult(
    val ok: Boolean,
    val text: String,
    val statusLine: String,
    val failedDraft: GeneratedProject? = null,
    val draftIssues: List<CheckIssue> = emptyList()
)

/**
 * Executes validated [ToolCall]s with the phone's own actions.
 *
 * Safety: only the tools in [ToolCatalog] can reach here (the parser
 * rejects anything else), and every tool maps to an action Synapse already
 * offered in v1/v2 — opening apps, alarm (the system screen still asks
 * the user to confirm), reminders, saving/recalling facts, generating an
 * app draft — plus, desde a v2.3, buscar e ler páginas na web (sem chave,
 * sem cadastro) e dirigir o navegador vivo dentro do app. A navegação
 * viva nunca inventa URL: só abre o que o usuário pediu ou o que a busca
 * devolveu. Não há ferramenta de ligação: uma ligação ainda precisa da
 * confirmação dentro do app, como na v1.
 *
 * [execute] é suspend porque as ferramentas web fazem rede e o navegador
 * vivo responde de forma assíncrona (evaluateJavascript). Todos os
 * chamadores já rodam em corrotinas.
 */
class ToolExecutor(
    private val appLauncher: AppLauncher,
    private val phoneActions: PhoneActions,
    private val memory: MemoryStore,
    private val projectGenerator: ProjectGenerator,
    private val onFactsChanged: () -> Unit = {},
    private val onProjectGenerated: (GeneratedProject) -> Unit = {},
    /** Navegador vivo (Navegador). Null = ferramentas browse_* avisam que não há navegador. */
    private val liveBrowser: LiveBrowserController? = null,
    /** Chamado quando uma ferramenta abre o navegador vivo, para a tela trocar para o Navegador. */
    private val onBrowserOpened: () -> Unit = {},
    /** True enquanto o usuário assumiu o controle do WebView — a IA não dirige a página nesse caso. */
    private val isBrowserUserControlled: () -> Boolean = { false },
    /** Abre uma URL no navegador externo do celular (intent ACTION_VIEW). */
    private val openExternalUrl: (String) -> String = { url -> "Não consegui abrir $url no navegador." }
) {

    suspend fun execute(call: ToolCall): ToolResult {
        return when (call.name) {
        "open_app" -> {
            val name = call.stringArg("appName")
                ?: return fail("Faltou o nome do app para abrir.")
            val result = appLauncher.openByName(name)
            val ok = result.startsWith("Abrindo")
            ToolResult(ok, result, mark(ok, result))
        }
        "list_apps" -> {
            val query = call.stringArg("query")
            val apps = appLauncher.installedApps()
            val filtered = if (query.isNullOrBlank()) apps else {
                val target = AppLauncher.normalize(query)
                apps.filter { AppLauncher.normalize(it.label).contains(target) }
            }.take(20)
            val text = if (filtered.isEmpty()) {
                if (query.isNullOrBlank()) "Nenhum app instalado encontrado."
                else "Nenhum app instalado com \"$query\" no nome."
            } else {
                "Apps encontrados:\n" + filtered.joinToString("\n") { "- ${it.label}" }
            }
            ToolResult(true, text, "✓ Listei ${filtered.size} app(s).")
        }
        "set_alarm" -> {
            val hour = call.intArg("hour") ?: return fail("Faltou a hora do alarme.")
            val minute = call.intArg("minute") ?: return fail("Faltaram os minutos do alarme.")
            val label = call.stringArg("label").orEmpty()
            val result = phoneActions.setAlarm(hour, minute, label)
            val ok = !result.startsWith("Não consegui")
            ToolResult(ok, result, mark(ok, result))
        }
        "set_reminder" -> {
            val text = call.stringArg("text")
                ?: return fail("Faltou o texto do lembrete.")
            val minutes = call.intArg("minutesFromNow")
                ?: return fail("Faltou o prazo do lembrete.")
            val result = phoneActions.scheduleReminder(text, minutes)
            val ok = !result.startsWith("Não consegui")
            ToolResult(ok, result, mark(ok, result))
        }
        "save_fact" -> {
            val fact = call.stringArg("fact")
                ?: return fail("Faltou o fato para guardar.")
            memory.addFact(fact)
            onFactsChanged()
            ToolResult(true, "Anotei: \"$fact\".", "✓ Anotei o fato.")
        }
        "recall_facts" -> {
            val query = call.stringArg("query")
            val facts = if (query.isNullOrBlank()) {
                memory.facts
            } else {
                memory.facts.filter { it.contains(query, ignoreCase = true) }
            }
            val text = if (facts.isEmpty()) {
                "Ainda não guardei nenhum fato" + if (query.isNullOrBlank()) "." else " sobre \"$query\"."
            } else {
                "O que eu guardei:\n" + facts.joinToString("\n") { "- $it" }
            }
            ToolResult(true, text, "✓ Li ${facts.size} fato(s) guardado(s).")
        }
        "create_app_draft" -> {
            // Padrões sensatos, sem interrogatório: nome e descrição
            // vêm do pedido; o pacote o Synapse gera sozinho a partir
            // do nome quando o modelo não mandar um válido.
            val name = call.stringArg("name")?.takeIf { it.isNotBlank() } ?: "Meu App"
            val description = call.stringArg("description").orEmpty()
                .ifBlank { "App $name criado pelo Synapse." }
            val requestedPackage = call.stringArg("packageName")?.lowercase().orEmpty()
            val packageName = if (
                requestedPackage.matches(Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$"))
            ) {
                requestedPackage
            } else {
                val slug = java.text.Normalizer.normalize(name.lowercase(), java.text.Normalizer.Form.NFD)
                    .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
                    .replace(Regex("[^a-z0-9]+"), "")
                    .ifBlank { "meuapp" }
                "com.gustavo.$slug"
            }
            val project = projectGenerator.generate(name, packageName, description)
            onProjectGenerated(project)
            val check = SelfCheck.check(project)
            val text = if (check.passed) {
                "Projeto \"$name\" gerado com ${project.files.size} arquivos. Verificação automática: passou."
            } else {
                val issues = check.issues.joinToString("; ") { "${it.file}: ${it.message}" }
                "Projeto \"$name\" gerado com ${project.files.size} arquivos, mas a verificação encontrou problemas: $issues"
            }
            ToolResult(
                ok = check.passed,
                text = text,
                statusLine = mark(check.passed, text),
                failedDraft = if (check.passed) null else project,
                draftIssues = check.issues
            )
        }
        "web_search" -> {
            val query = call.stringArg("query")
                ?: return fail("Faltou o que buscar na web.")
            val result = withContext(Dispatchers.IO) { WebSearch.search(query) }
            val results = result.getOrNull()
            if (results == null) {
                ToolResult(false, result.exceptionOrNull()?.message ?: "Não consegui buscar na web.", "✗ Não consegui buscar na web.")
            } else {
                val text = buildString {
                    append("Resultados da busca por \"$query\":\n")
                    results.forEachIndexed { index, item ->
                        append("${index + 1}. ${item.title} — ${item.url}\n")
                        if (item.snippet.isNotBlank()) append("   ${item.snippet}\n")
                    }
                }
                ToolResult(true, text, "✓ Busquei na web: ${results.size} resultado(s).")
            }
        }
        "fetch_page" -> {
            val url = call.stringArg("url")
                ?: return fail("Faltou o endereço da página para ler.")
            val result = withContext(Dispatchers.IO) { PageFetcher.fetch(url) }
            val page = result.getOrNull()
            if (page == null) {
                ToolResult(false, result.exceptionOrNull()?.message ?: "Não consegui ler a página.", "✗ Não consegui ler a página.")
            } else {
                val text = buildString {
                    if (page.title.isNotBlank()) append("Título: ${page.title}\n")
                    append("URL: ${page.url}\n\n")
                    append(page.text)
                }
                ToolResult(true, text, "✓ Li a página \"${page.title.ifBlank { page.url }}\".")
            }
        }
        "open_in_browser" -> {
            val url = call.stringArg("url")
                ?: return fail("Faltou o endereço para abrir no navegador.")
            val normalized = WebUrl.normalize(url)
                ?: return fail("Essa URL não parece válida: \"$url\".")
            val result = openExternalUrl(normalized)
            val ok = result.startsWith("Abrindo")
            ToolResult(ok, result, mark(ok, result))
        }
        "browse_open" -> {
            if (isBrowserUserControlled()) {
                return fail("O usuário assumiu o controle do navegador vivo. Avise o Gustavo e espere ele devolver o controle no Navegador, pelo menu de 3 riscos.")
            }

            val browser = liveBrowser
                ?: return fail("O navegador vivo ainda não está pronto. Abra o Navegador pelo menu de 3 riscos e tente de novo.")
            val url = call.stringArg("url")
                ?: return fail("Faltou o endereço para abrir no navegador do Synapse.")
            val normalized = WebUrl.normalize(url)
                ?: return fail("Essa URL não parece válida: \"$url\".")
            onBrowserOpened()
            val ok = browser.load(normalized)
            if (!ok) {
                ToolResult(false, "Não consegui abrir \"$url\" no navegador vivo.", "✗ Não consegui abrir a página.")
            } else {
                ToolResult(true, "Abrindo $normalized no navegador vivo do Synapse.", "✓ Abrindo a página no navegador vivo…")
            }
        }
        "browse_read" -> {

            val browser = liveBrowser
                ?: return fail("O navegador vivo ainda não está pronto. Abra o Navegador pelo menu de 3 riscos e tente de novo.")
            if (!browser.hasPage) {
                return fail("Nenhuma página aberta no navegador vivo ainda. Peça para abrir um site primeiro.")
            }
            val page = browser.readPage()
                ?: return fail("O navegador não respondeu à leitura. A página pode estar travada — tente de novo ou assuma o controle no Navegador, pelo menu de 3 riscos.")
            val clickables = browser.listClickables()
            val text = buildString {
                append("Página: ${page.title.ifBlank { page.url }}\n")
                append("URL: ${page.url}\n\n")
                append(page.text.take(2000))
                append("\n\nElementos clicáveis (${clickables.size}):\n")
                clickables.forEach { append("${it.index}. [${it.tag}] ${it.text}\n") }
            }
            ToolResult(true, text, "✓ Li a página \"${page.title.ifBlank { page.url }}\".")
        }
        "browse_tap" -> {
            if (isBrowserUserControlled()) {
                return fail("O usuário assumiu o controle do navegador vivo. Avise o Gustavo e espere ele devolver o controle no Navegador, pelo menu de 3 riscos.")
            }

            val browser = liveBrowser
                ?: return fail("O navegador vivo ainda não está pronto. Abra o Navegador pelo menu de 3 riscos e tente de novo.")
            if (!browser.hasPage) {
                return fail("Nenhuma página aberta no navegador vivo ainda. Peça para abrir um site primeiro.")
            }
            val index = call.intArg("index")
                ?: return fail("Não sei em qual elemento da página tocar.")
            onBrowserOpened()
            val result = browser.click(index)
            val clicked = result.getOrNull()
            if (clicked == null) {
                ToolResult(false, result.exceptionOrNull()?.message ?: "Não consegui tocar nesse elemento.", "✗ Não consegui tocar no elemento $index.")
            } else {
                ToolResult(true, "$clicked A página pode ter mudado — leia de novo com browse_read para ver o que apareceu.", "✓ $clicked")
            }
        }
        "browse_type" -> {
            if (isBrowserUserControlled()) {
                return fail("O usuário assumiu o controle do navegador vivo. Avise o Gustavo e espere ele devolver o controle no Navegador, pelo menu de 3 riscos.")
            }

            val browser = liveBrowser
                ?: return fail("O navegador vivo ainda não está pronto. Abra o Navegador pelo menu de 3 riscos e tente de novo.")
            if (!browser.hasPage) {
                return fail("Nenhuma página aberta no navegador vivo ainda. Peça para abrir um site primeiro.")
            }
            val text = call.stringArg("text")
                ?: return fail("Faltou o texto para digitar na página.")
            val index = call.intArg("index")
            onBrowserOpened()
            val result = browser.type(text, index)
            val typed = result.getOrNull()
            if (typed == null) {
                ToolResult(false, result.exceptionOrNull()?.message ?: "Não consegui digitar nessa página.", "✗ Não consegui digitar.")
            } else {
                ToolResult(true, typed, "✓ $typed")
            }
        }
        "browse_navigate" -> {
            if (isBrowserUserControlled()) {
                return fail("O usuário assumiu o controle do navegador vivo. Avise o Gustavo e espere ele devolver o controle no Navegador, pelo menu de 3 riscos.")
            }

            val browser = liveBrowser
                ?: return fail("O navegador vivo ainda não está pronto. Abra o Navegador pelo menu de 3 riscos e tente de novo.")
            val url = call.stringArg("url")
                ?: return fail("Faltou o endereço para navegar.")
            val normalized = WebUrl.normalize(url)
                ?: return fail("Essa URL não parece válida: \"$url\".")
            onBrowserOpened()
            browser.load(normalized)
            ToolResult(true, "Indo para $normalized no navegador vivo.", "✓ Indo para a nova página…")
        }
        else -> fail("Essa ação não existe no Synapse.")
    }
    }

    /**
     * Retry variant: for open_app it tries only the first word of the app
     * name ("Whats App" -> "Whats"); anything else is retried as-is.
     * Used by the plan executor's single retry.
     */
    suspend fun executeSimplified(call: ToolCall): ToolResult {
        if (call.name == "open_app") {
            val name = call.stringArg("appName").orEmpty()
            val first = name.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
            if (first.isNotBlank() && first != name) {
                return execute(ToolCall("open_app", mapOf("appName" to first)))
            }
        }
        return execute(call)
    }

    private fun fail(message: String) = ToolResult(false, message, "✗ $message")

    private fun mark(ok: Boolean, text: String) = (if (ok) "✓ " else "✗ ") + text
}
