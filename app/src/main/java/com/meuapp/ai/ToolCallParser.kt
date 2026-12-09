package com.meuapp.ai

/**
 * Parses the model's ```tool blocks into validated [ToolCall]s.
 *
 * Pure Kotlin (uses [MiniJson], not org.json) so it runs in local JVM
 * unit tests. Unknown tools, missing arguments, out-of-range values and
 * malformed JSON are rejected with a plain-Portuguese reason instead of
 * crashing — the caller shows the reason and the model can try again.
 */
data class ToolCall(val name: String, val args: Map<String, Any?>) {
    fun stringArg(key: String): String? = (args[key] as? String)?.takeIf { it.isNotBlank() }

    fun intArg(key: String): Int? = when (val value = args[key]) {
        is Int -> value
        is Long -> value.toInt()
        is Double -> value.toInt()
        is String -> value.toIntOrNull()
        else -> null
    }
}

data class ParsedToolCalls(val calls: List<ToolCall>, val rejected: List<String>)

object ToolCallParser {

    private val toolBlockRegex = Regex("```tool\\s*\\n?(.*?)```", RegexOption.DOT_MATCHES_ALL)

    fun parse(reply: String): ParsedToolCalls {
        val calls = mutableListOf<ToolCall>()
        val rejected = mutableListOf<String>()
        for (match in toolBlockRegex.findAll(reply)) {
            val jsonText = match.groupValues[1].trim()
            val obj = MiniJson.parseObject(jsonText)
            if (obj == null) {
                rejected.add("Bloco tool com JSON inválido: não consegui ler.")
                continue
            }
            val name = obj["name"] as? String
            if (name.isNullOrBlank()) {
                rejected.add("Bloco tool sem o campo \"name\".")
                continue
            }
            val def = ToolCatalog.byName(name)
            if (def == null) {
                rejected.add("Ferramenta desconhecida: \"$name\".")
                continue
            }
            val argsRaw = obj["args"]
            val args: Map<String, Any?> = when (argsRaw) {
                null -> emptyMap()
                is Map<*, *> -> {
                    @Suppress("UNCHECKED_CAST")
                    argsRaw as Map<String, Any?>
                }
                else -> {
                    rejected.add("Ferramenta \"$name\": o campo \"args\" precisa ser um objeto.")
                    continue
                }
            }
            val missing = def.requiredArgs.filter { key ->
                val value = args[key]
                value == null || (value is String && value.isBlank())
            }
            if (missing.isNotEmpty()) {
                rejected.add("Ferramenta \"$name\": faltam argumentos: ${missing.joinToString(", ")}.")
                continue
            }
            val rangeError = checkRanges(name, args)
            if (rangeError != null) {
                rejected.add(rangeError)
                continue
            }
            calls.add(ToolCall(name, args))
        }
        return ParsedToolCalls(calls, rejected)
    }

    private fun checkRanges(name: String, args: Map<String, Any?>): String? {
        fun intOf(key: String): Int? = ToolCall(name, args).intArg(key)
        return when (name) {
            "set_alarm" -> {
                val hour = intOf("hour")
                val minute = intOf("minute")
                when {
                    hour == null -> "Ferramenta \"set_alarm\": \"hour\" precisa ser um número."
                    hour !in 0..23 -> "Ferramenta \"set_alarm\": \"hour\" vai de 0 a 23."
                    minute == null -> "Ferramenta \"set_alarm\": \"minute\" precisa ser um número."
                    minute !in 0..59 -> "Ferramenta \"set_alarm\": \"minute\" vai de 0 a 59."
                    else -> null
                }
            }
            "set_reminder" -> {
                val minutes = intOf("minutesFromNow")
                when {
                    minutes == null -> "Ferramenta \"set_reminder\": \"minutesFromNow\" precisa ser um número."
                    minutes <= 0 -> "Ferramenta \"set_reminder\": \"minutesFromNow\" precisa ser maior que 0."
                    else -> null
                }
            }
            "browse_tap" -> {
                val index = intOf("index")
                when {
                    index == null -> "Ferramenta \"browse_tap\": \"index\" precisa ser um número."
                    index < 0 -> "Ferramenta \"browse_tap\": \"index\" não pode ser negativo."
                    else -> null
                }
            }
            "browse_type" -> {
                val index = intOf("index")
                when {
                    index != null && index < 0 -> "Ferramenta \"browse_type\": \"index\" não pode ser negativo."
                    else -> null
                }
            }
            else -> null
        }
    }

    /** Removes ```tool blocks so only the model's prose is shown to the user. */
    fun stripToolBlocks(text: String): String =
        toolBlockRegex.replace(text, "").replace(Regex("\n{3,}"), "\n\n").trim()
}
