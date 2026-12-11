package com.meuapp.ui

/**
 * Parser Markdown leve e próprio (v1.7.0), sem dependência nova.
 *
 * Só o que a resposta de IA usa no celular: títulos, parágrafos,
 * listas ordenadas/não ordenadas, citação, linha divisória e bloco
 * de código cercado por ```. Formatação inline (negrito, itálico,
 * código inline e link) é resolvida na renderização.
 *
 * Streaming: uma cerca ``` ainda aberta (resposta crescendo) vira
 * bloco de código com [MarkdownBlock.Code.closed] = false — a tela
 * mostra o código sem exibir a cerca crua.
 */
sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class BulletItem(val text: String, val indent: Int = 0) : MarkdownBlock
    data class OrderedItem(val number: Int, val text: String, val indent: Int = 0) : MarkdownBlock
    data class Quote(val text: String) : MarkdownBlock
    data class Code(val language: String, val code: String, val closed: Boolean = true) : MarkdownBlock
    data object Rule : MarkdownBlock
}

object MarkdownParser {

    private val headingRegex = Regex("""^(#{1,6})\s+(.+)$""")
    private val bulletRegex = Regex("""^(\s*)[-*+]\s+(.+)$""")
    private val orderedRegex = Regex("""^(\s*)(\d{1,3})[.)]\s+(.+)$""")
    private val quoteRegex = Regex("""^>\s?(.*)$""")
    private val fenceRegex = Regex("""^```([A-Za-z0-9_+-]*)\s*$""")

    fun parse(markdown: String): List<MarkdownBlock> {
        if (markdown.isBlank()) return emptyList()
        val blocks = mutableListOf<MarkdownBlock>()
        val paragraph = StringBuilder()

        fun flushParagraph() {
            val text = paragraph.toString().trim()
            if (text.isNotEmpty()) blocks.add(MarkdownBlock.Paragraph(text))
            paragraph.clear()
        }

        val lines = markdown.replace("\r\n", "\n").split("\n")
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            val trimmed = line.trim()

            val fence = fenceRegex.matchEntire(trimmed)
            if (fence != null) {
                flushParagraph()
                val language = fence.groupValues[1]
                val code = StringBuilder()
                var closed = false
                i++
                while (i < lines.size) {
                    if (lines[i].trim() == "```") {
                        closed = true
                        i++
                        break
                    }
                    if (code.isNotEmpty()) code.append("\n")
                    code.append(lines[i])
                    i++
                }
                blocks.add(MarkdownBlock.Code(language, code.toString(), closed))
                continue
            }

            if (trimmed.isEmpty()) {
                flushParagraph()
                i++
                continue
            }

            if (trimmed == "---" || trimmed == "***" || trimmed == "___") {
                flushParagraph()
                blocks.add(MarkdownBlock.Rule)
                i++
                continue
            }

            val heading = headingRegex.matchEntire(trimmed)
            if (heading != null) {
                flushParagraph()
                blocks.add(
                    MarkdownBlock.Heading(
                        level = heading.groupValues[1].length,
                        text = heading.groupValues[2].trim().trimEnd('#').trim()
                    )
                )
                i++
                continue
            }

            val quote = quoteRegex.matchEntire(trimmed)
            if (quote != null) {
                flushParagraph()
                val parts = mutableListOf(quote.groupValues[1])
                i++
                while (i < lines.size) {
                    val next = quoteRegex.matchEntire(lines[i].trim()) ?: break
                    parts.add(next.groupValues[1])
                    i++
                }
                blocks.add(MarkdownBlock.Quote(parts.joinToString(" ").trim()))
                continue
            }

            val bullet = bulletRegex.matchEntire(line)
            if (bullet != null && !trimmed.startsWith("**")) {
                flushParagraph()
                blocks.add(
                    MarkdownBlock.BulletItem(
                        text = bullet.groupValues[2].trim(),
                        indent = bullet.groupValues[1].length / 2
                    )
                )
                i++
                continue
            }

            val ordered = orderedRegex.matchEntire(line)
            if (ordered != null) {
                flushParagraph()
                blocks.add(
                    MarkdownBlock.OrderedItem(
                        number = ordered.groupValues[2].toIntOrNull() ?: 1,
                        text = ordered.groupValues[3].trim(),
                        indent = ordered.groupValues[1].length / 2
                    )
                )
                i++
                continue
            }

            if (paragraph.isNotEmpty()) paragraph.append("\n")
            paragraph.append(trimmed)
            i++
        }
        flushParagraph()
        return blocks
    }

    /** Texto puro aproximado, para compartilhar/copiar sem marcação pesada. */
    fun plainText(markdown: String): String = markdown
        .replace(Regex("""```[A-Za-z0-9_+-]*\n?"""), "")
        .replace("```", "")
        .trim()
}
