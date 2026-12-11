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
                rejected.add("Não consegui ler uma ação pedida.")
                continue
            }
            val name = obj["name"] as? String
            if (name.isNullOrBlank()) {
                rejected.add("Uma ação pedida veio sem identificação.")
                continue
            }
            val def = ToolCatalog.byName(name)
            if (def == null) {
                rejected.add("Uma ação pedida não existe no Synapse.")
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
                    rejected.add("Não entendi os dados de uma ação pedida.")
                    continue
                }
            }
            val missing = def.requiredArgs.filter { key ->
                val value = args[key]
                value == null || (value is String && value.isBlank())
            }
            if (missing.isNotEmpty()) {
                rejected.add("Faltaram dados para executar uma ação.")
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
                    hour == null -> "A hora do alarme precisa ser um número."
                    hour !in 0..23 -> "A hora do alarme vai de 0 a 23."
                    minute == null -> "Os minutos do alarme precisam ser um número."
                    minute !in 0..59 -> "Os minutos do alarme vão de 0 a 59."
                    else -> null
                }
            }
            "set_reminder" -> {
                val minutes = intOf("minutesFromNow")
                when {
                    minutes == null -> "O prazo do lembrete precisa ser um número."
                    minutes <= 0 -> "O prazo do lembrete precisa ser maior que zero."
                    else -> null
                }
            }
            "browse_tap" -> {
                val index = intOf("index")
                when {
                    index == null -> "Não sei em qual elemento da página tocar."
                    index < 0 -> "Não sei em qual elemento da página tocar."
                    else -> null
                }
            }
            "browse_type" -> {
                val index = intOf("index")
                when {
                    index != null && index < 0 -> "Não sei em qual campo da página digitar."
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
