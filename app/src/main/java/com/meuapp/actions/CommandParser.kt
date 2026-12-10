package com.meuapp.actions

/**
 * Parses simple Portuguese commands from the chat.
 *
 * Priority in v1 is opening apps and executing actions, so those patterns
 * are checked first. A message can chain actions with "e depois" or
 * "depois" (for example: "abre o WhatsApp e depois liga para a Maria").
 */
sealed class ParsedAction {
    data class OpenApp(val appName: String) : ParsedAction()
    data class SetAlarm(val hour: Int, val minute: Int, val label: String = "") : ParsedAction()
    data class Reminder(val text: String, val delayMinutes: Int) : ParsedAction()
    data class ReminderAt(val text: String, val hour: Int, val minute: Int) : ParsedAction()
    data class Call(val displayNumber: String, val digits: String) : ParsedAction()
    data class SaveFact(val fact: String) : ParsedAction()
    object ListFacts : ParsedAction()
    object Unknown : ParsedAction()
}

object CommandParser {

    private val timePattern = Regex("(\\d{1,2})[:h](\\d{2})")
    private val hourOnlyPattern = Regex("às\\s+(\\d{1,2})\\b")
    private val minutesPattern = Regex("(\\d+)\\s*min")
    private val hoursPattern = Regex("(\\d+)\\s*horas?")

    /** Splits chained commands ("... e depois ...") into individual parts. */
    fun splitChained(text: String): List<String> {
        val chained = text.split(Regex("(?i)\\s+e depois\\s+|\\s+depois\\s+"))
        if (chained.size > 1) return chained.map { it.trim() }.filter { it.isNotEmpty() }
        // "abre o WhatsApp e liga para..." — split on " e " only when both sides start with an action verb.
        val andParts = text.split(Regex("(?i)\\s+e\\s+"))
        if (andParts.size == 2 && startsWithActionVerb(andParts[1])) return andParts.map { it.trim() }
        return listOf(text)
    }

    private fun startsWithActionVerb(part: String): Boolean {
        val lower = part.trim().lowercase()
        return lower.startsWith("abr") || lower.startsWith("lig") || lower.startsWith("alarm") ||
            lower.startsWith("lembr") || lower.startsWith("cri") || lower.startsWith("cham")
    }

    fun parse(rawText: String): ParsedAction {
        val text = rawText.trim()
        val lower = text.lowercase()

        if (lower.startsWith("lembre-se") || lower.startsWith("guarde") || lower.startsWith("salve")) {
            val fact = text.replace(Regex("(?i)^(lembre-se|guarde|salve)\\s+(que\\s+)?"), "").trim()
            if (fact.isNotEmpty()) return ParsedAction.SaveFact(fact)
        }
        if (lower.contains("o que você lembra") || lower.contains("o que voce lembra") ||
            lower.contains("o que sabe sobre mim") || lower == "memória" || lower == "memoria"
        ) {
            return ParsedAction.ListFacts
        }

        if (lower.contains("alarme") || lower.contains("acordar") || lower.contains("despertador")) {
            val time = findTime(lower)
            if (time != null) {
                val label = text.replace(Regex("(?i)alarme|despertador|acordar|às|as"), "").trim()
                return ParsedAction.SetAlarm(time.first, time.second, label)
            }
        }

        if (lower.contains("lembre") || lower.contains("lembrar")) {
            val minutes = minutesPattern.find(lower)?.groupValues?.get(1)?.toIntOrNull()
            val hours = hoursPattern.find(lower)?.groupValues?.get(1)?.toIntOrNull()
            val time = findTime(lower)
            val reminderText = extractReminderText(text)
            if (minutes != null) return ParsedAction.Reminder(reminderText, minutes)
            if (hours != null) return ParsedAction.Reminder(reminderText, hours * 60)
            if (time != null) return ParsedAction.ReminderAt(reminderText, time.first, time.second)
            if (reminderText.isNotEmpty()) return ParsedAction.Reminder(reminderText, 30)
        }

        if (lower.contains("ligar") || lower.contains("ligue") || lower.contains("chamar") || lower.contains("chame") ||
            lower.startsWith("liga ") || lower.contains(" liga ")
        ) {
            val digits = extractDigits(text)
            if (digits.length >= 8) {
                return ParsedAction.Call(displayNumber = digits, digits = digits)
            }
        }

        if (lower.startsWith("abr") || lower.contains(" abrir ")) {
            val name = extractAppName(text)
            if (name.isNotEmpty()) return ParsedAction.OpenApp(name)
        }

        return ParsedAction.Unknown
    }

    fun findTime(lower: String): Pair<Int, Int>? {
        timePattern.find(lower)?.let {
            val h = it.groupValues[1].toIntOrNull() ?: return null
            val m = it.groupValues[2].toIntOrNull() ?: return null
            if (h in 0..23 && m in 0..59) return h to m
        }
        hourOnlyPattern.find(lower)?.let {
            val h = it.groupValues[1].toIntOrNull() ?: return null
            if (h in 0..23) return h to 0
        }
        return null
    }

    private fun extractReminderText(text: String): String {
        var cleaned = text.replace(Regex("(?i)(me\\s+)?lembre(-me)?(\\s+de)?|lembrar|lembrete"), "").trim()
        cleaned = cleaned.replace(Regex("(?i)\\s+em\\s+\\d+\\s*min.*$|\\s+daqui\\s+a\\s+\\d+.*$|\\s+às\\s+\\d+.*$"), "").trim()
        return cleaned
    }

    private fun extractAppName(text: String): String {
        var cleaned = text.replace(Regex("(?i)^(abrir|abra|abre|open)\\s+(o\\s+)?(aplicativo\\s+|app\\s+)?"), "").trim()
        cleaned = cleaned.replace(Regex("(?i)\\s+por favor\\.?$"), "").trim()
        return cleaned.trimEnd('.', '!')
    }

    private fun extractDigits(text: String): String {
        // Keep the longest digit run (with optional leading +).
        val candidates = Regex("\\+?\\d[\\d\\s().-]{6,}\\d").findAll(text).map { it.value }.toList()
        val best = candidates.maxByOrNull { it.filter(Char::isDigit).length } ?: return ""
        return best.filter { it.isDigit() || it == '+' }
    }
}
