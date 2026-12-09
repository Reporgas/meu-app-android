package com.meuapp.ai

/**
 * Minimal JSON reader for the small objects the model returns inside
 * ```tool blocks. Hand-rolled on purpose: org.json is an Android-framework
 * class and its methods are stubs in local JVM unit tests, so the tool
 * parser must not depend on it. Supports objects, arrays, strings
 * (with escapes), numbers, booleans and null — nothing else.
 */
object MiniJson {

    /** Parses a JSON object; returns null when the text is not a valid object. */
    fun parseObject(text: String): Map<String, Any?>? {
        val parser = Parser(text.trim())
        val value = parser.parseValue()
        if (value === FAILED || value !is Map<*, *>) return null
        @Suppress("UNCHECKED_CAST")
        return value as Map<String, Any?>
    }

    private object FAILED

    private class Parser(private val text: String) {
        private var pos = 0

        fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= text.length) return FAILED
            return when (val c = text[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> if (consume("true")) true else FAILED
                'f' -> if (consume("false")) false else FAILED
                'n' -> if (consume("null")) null else FAILED
                '-', in '0'..'9' -> parseNumber()
                else -> FAILED
            }
        }

        private fun parseObject(): Any? {
            pos++ // consume '{'
            val map = linkedMapOf<String, Any?>()
            skipWhitespace()
            if (peek() == '}') {
                pos++
                return map
            }
            while (true) {
                skipWhitespace()
                val key = parseString()
                if (key === FAILED) return FAILED
                skipWhitespace()
                if (peek() != ':') return FAILED
                pos++
                val value = parseValue()
                if (value === FAILED) return FAILED
                map[key as String] = value
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return map
                    }
                    else -> return FAILED
                }
            }
        }

        private fun parseArray(): Any? {
            pos++ // consume '['
            val list = mutableListOf<Any?>()
            skipWhitespace()
            if (peek() == ']') {
                pos++
                return list
            }
            while (true) {
                val value = parseValue()
                if (value === FAILED) return FAILED
                list.add(value)
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> return FAILED
                }
            }
        }

        private fun parseString(): Any? {
            if (peek() != '"') return FAILED
            pos++
            val out = StringBuilder()
            while (pos < text.length) {
                val c = text[pos++]
                when {
                    c == '"' -> return out.toString()
                    c == '\\' -> {
                        if (pos >= text.length) return FAILED
                        when (val e = text[pos++]) {
                            '"' -> out.append('"')
                            '\\' -> out.append('\\')
                            '/' -> out.append('/')
                            'b' -> out.append('\b')
                            'f' -> out.append('\u000C')
                            'n' -> out.append('\n')
                            'r' -> out.append('\r')
                            't' -> out.append('\t')
                            'u' -> {
                                if (pos + 4 > text.length) return FAILED
                                val code = text.substring(pos, pos + 4).toIntOrNull(16) ?: return FAILED
                                pos += 4
                                out.append(code.toChar())
                            }
                            else -> return FAILED
                        }
                    }
                    c == '\n' || c == '\r' -> return FAILED
                    else -> out.append(c)
                }
            }
            return FAILED
        }

        private fun parseNumber(): Any? {
            val start = pos
            if (peek() == '-') pos++
            while (pos < text.length &&
                (text[pos].isDigit() || text[pos] == '.' || text[pos] == 'e' ||
                    text[pos] == 'E' || text[pos] == '+' || text[pos] == '-')
            ) {
                pos++
            }
            val raw = text.substring(start, pos)
            if (raw.isEmpty() || raw == "-") return FAILED
            return raw.toLongOrNull() ?: raw.toDoubleOrNull() ?: FAILED
        }

        private fun consume(word: String): Boolean {
            if (text.regionMatches(pos, word, 0, word.length)) {
                pos += word.length
                return true
            }
            return false
        }

        private fun peek(): Char = if (pos < text.length) text[pos] else '\u0000'

        private fun skipWhitespace() {
            while (pos < text.length && text[pos].isWhitespace()) pos++
        }
    }
}
