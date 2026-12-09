package com.meuapp.createapp

import java.io.File

/**
 * Self-check on a generated app draft (the "verify what you built"
 * step every coding agent runs before handing code back).
 *
 * Checks, for every file the generator planned:
 * - the file was actually created and is not empty;
 * - Kotlin files have balanced braces, parentheses and brackets
 *   (strings, raw strings, chars and comments are skipped);
 * - XML files have balanced tags (prolog, comments and CDATA ignored).
 *
 * Pure Kotlin + java.io, so it runs in local JVM unit tests.
 * [extractFencedCode] pulls the corrected file back out of a model
 * reply when the ViewModel asks the model to fix a failing file.
 */
data class CheckIssue(val file: String, val message: String)

data class SelfCheckResult(val passed: Boolean, val issues: List<CheckIssue>)

object SelfCheck {

    fun check(project: GeneratedProject): SelfCheckResult {
        val issues = mutableListOf<CheckIssue>()
        for (relativePath in project.files) {
            val file = File(project.directory, relativePath)
            if (!file.exists()) {
                issues.add(CheckIssue(relativePath, "Arquivo planejado não foi criado."))
                continue
            }
            val content = runCatching { file.readText() }.getOrNull()
            if (content == null) {
                issues.add(CheckIssue(relativePath, "Não consegui ler o arquivo."))
                continue
            }
            if (content.isBlank()) {
                issues.add(CheckIssue(relativePath, "Arquivo vazio."))
                continue
            }
            when {
                relativePath.endsWith(".kt") -> checkBraces(content, relativePath, issues)
                relativePath.endsWith(".xml") -> checkXmlTags(content, relativePath, issues)
            }
        }
        return SelfCheckResult(issues.isEmpty(), issues)
    }

    /** First fenced code block (```kotlin, ```xml, ``` or plain ```) or null. */
    fun extractFencedCode(text: String): String? {
        val regex = Regex("```(?:kotlin|xml|java|gradle)?\\s*\\n?(.*?)```", RegexOption.DOT_MATCHES_ALL)
        return regex.find(text)?.groupValues?.get(1)?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun checkBraces(content: String, file: String, issues: MutableList<CheckIssue>) {
        val stack = ArrayDeque<Pair<Char, Int>>()
        val openers = mapOf('{' to '}', '(' to ')', '[' to ']')
        val closers = mapOf('}' to '{', ')' to '(', ']' to '[')
        var line = 1
        var i = 0
        var inLineComment = false
        var inBlockComment = false
        var inString = false
        var inRawString = false
        var inChar = false
        var escaped = false
        while (i < content.length) {
            val c = content[i]
            val next = if (i + 1 < content.length) content[i + 1] else '\u0000'
            val next2 = if (i + 2 < content.length) content[i + 2] else '\u0000'
            if (c == '\n') line++
            when {
                inLineComment -> if (c == '\n') inLineComment = false
                inBlockComment -> if (c == '*' && next == '/') {
                    inBlockComment = false
                    i++
                }
                inRawString -> if (c == '"' && next == '"' && next2 == '"') {
                    inRawString = false
                    i += 2
                }
                inString -> when {
                    escaped -> escaped = false
                    c == '\\' -> escaped = true
                    c == '"' -> inString = false
                }
                inChar -> when {
                    escaped -> escaped = false
                    c == '\\' -> escaped = true
                    c == '\'' -> inChar = false
                }
                c == '/' && next == '/' -> inLineComment = true
                c == '/' && next == '*' -> {
                    inBlockComment = true
                    i++
                }
                c == '"' && next == '"' && next2 == '"' -> {
                    inRawString = true
                    i += 2
                }
                c == '"' -> inString = true
                c == '\'' -> inChar = true
                c in openers -> stack.addLast(c to line)
                c in closers -> {
                    val expected = closers[c]!!
                    if (stack.isEmpty() || stack.last().first != expected) {
                        issues.add(CheckIssue(file, "Fechamento '$c' sem abertura na linha $line."))
                    } else {
                        stack.removeLast()
                    }
                }
            }
            i++
        }
        for ((open, openLine) in stack) {
            issues.add(CheckIssue(file, "Abertura '$open' sem fechamento (linha $openLine)."))
        }
    }

    private fun checkXmlTags(content: String, file: String, issues: MutableList<CheckIssue>) {
        var text = content.replace(Regex("<\\?.*?\\?>", RegexOption.DOT_MATCHES_ALL), "")
        text = text.replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
        text = text.replace(Regex("<!\\[CDATA\\[.*?]]>", RegexOption.DOT_MATCHES_ALL), "")
        val tagRegex = Regex("<(/?)([A-Za-z][\\w:.-]*)[^>]*?(/?)>")
        val stack = ArrayDeque<String>()
        var line = 1
        var lastIndex = 0
        for (match in tagRegex.findAll(text)) {
            line += text.substring(lastIndex, match.range.first).count { it == '\n' }
            lastIndex = match.range.first
            val closing = match.groupValues[1] == "/"
            val name = match.groupValues[2]
            // Grupo 3 é a barra de tag auto-fechada (ex.: <activity />).
            val selfClosing = match.groupValues[3] == "/"
            when {
                closing -> {
                    if (stack.isEmpty() || stack.last() != name) {
                        issues.add(
                            CheckIssue(file, "Tag de fechamento </$name> sem abertura (linha $line).")
                        )
                    } else {
                        stack.removeLast()
                    }
                }
                !selfClosing -> stack.addLast(name)
            }
        }
        for (name in stack) {
            issues.add(CheckIssue(file, "Tag <$name> sem fechamento."))
        }
    }
}
