package com.meuapp.actions

/**
 * Parses simple Portuguese commands from the chat.
 *
 * Local actions are intentionally conservative: they only fire for a short,
 * clear imperative command anchored at the start of the message (an initial
 * "por favor" is allowed). Anything else returns [ParsedAction.Unknown] so
 * the AI handles it. In particular, a long pasted prompt, markdown/code,
 * a question, or several sentences must never be hijacked just because it
 * contains words such as "ligar", "abrir", "alarme" or "lembrete", or a
 * date/number somewhere in the middle. Attachments are handled by the
 * ViewModel, not here.
 *
 * Chosen limits (characters / words, single line, single sentence):
 * - general local command: 180 / 30
 * - call: 64 / 8, open app: 64 / 9, alarm: 80 / 14
 * - reminder: 140 / 24, save fact: 180 / 30
 * - chained commands ("... e depois ..."): 220 / 36 in total, and every
 *   part must itself parse as a valid local command
 * - list facts: only the exact short phrases in [listFactsPhrases] (this is
 *   the one intentional exception to "questions go to the AI")
 */
sealed class ParsedAction {
    data class OpenApp(val appName: String) : ParsedAction()

    /** "abra tenisbard.com.br" — an explicit URL/domain the user typed. */
    data class OpenSite(val url: String, val host: String) : ParsedAction()

    /**
     * "abra o site" / "abre esse": open the site cited in the recent
     * conversation. [explicitWeb] is true when the user said site/link/
     * página (no site in context means ask for the link); false for a
     * bare pronoun ("abra ele"), where no site in context means the
     * reference may be to something else, so it goes to the AI.
     */
    data class OpenRecentSite(val explicitWeb: Boolean) : ParsedAction()

    /** "abra o navegador" — show the live browser screen. */
    object OpenBrowser : ParsedAction()
    data class SetAlarm(val hour: Int, val minute: Int, val label: String = "") : ParsedAction()
    data class Reminder(val text: String, val delayMinutes: Int) : ParsedAction()
    data class ReminderAt(val text: String, val hour: Int, val minute: Int) : ParsedAction()
    data class Call(val displayNumber: String, val digits: String) : ParsedAction()
    data class SaveFact(val fact: String) : ParsedAction()
    object ListFacts : ParsedAction()
    object Unknown : ParsedAction()
}

object CommandParser {

    private const val MAX_LOCAL_CHARS = 180
    private const val MAX_LOCAL_WORDS = 30
    private const val MAX_CHAINED_CHARS = 220
    private const val MAX_CHAINED_WORDS = 36

    private val timePattern = Regex("""(?<!\d)(\d{1,2})[:h](\d{2})(?!\d)""")
    private val hourHPattern = Regex("""(?<!\d)(\d{1,2})h(?!\d)""")
    private val hourOnlyPattern = Regex("""\bàs\s+(\d{1,2})\b""")

    private val leadingPorFavor = Regex("""(?i)^por favor[,!]?\s+""")
    private val trailingPorFavor = Regex("""(?i)[,\s]+por favor$""")

    private val listFactsPhrases = setOf(
        "o que você lembra",
        "o que voce lembra",
        "o que você lembra sobre mim",
        "o que voce lembra sobre mim",
        "o que você guardou",
        "o que voce guardou",
        "o que sabe sobre mim",
        "memória",
        "memoria"
    )
    private val listFactsPattern = Regex(
        """(?i)^(liste|listar|mostre|mostra|exiba)\s+(os\s+|as\s+)?(fatos|memórias|memorias)(\s+salvos?)?$"""
    )

    // Valid Brazilian area codes (DDDs).
    private val validDdds = setOf(
        11, 12, 13, 14, 15, 16, 17, 18, 19,
        21, 22, 24, 27, 28,
        31, 32, 33, 34, 35, 37, 38,
        41, 42, 43, 44, 45, 46, 47, 48, 49,
        51, 53, 54, 55,
        61, 62, 63, 64, 65, 66, 67, 68, 69,
        71, 73, 74, 75, 77, 79,
        81, 82, 83, 84, 85, 86, 87, 88, 89,
        91, 92, 93, 94, 95, 96, 97, 98, 99
    )

    /**
     * Splits chained commands ("... e depois ...") into individual parts.
     *
     * A long text, prompt, markdown/code, question or multi-sentence text is
     * never sliced: the original text is returned as a single part, which
     * [parse] then returns as [ParsedAction.Unknown] for the AI. A split is
     * only accepted when every part is itself a valid local command.
     */
    fun splitChained(text: String): List<String> {
        if (!isShortLocalCandidate(text, MAX_CHAINED_CHARS, MAX_CHAINED_WORDS)) {
            return listOf(text)
        }

        val depoisParts = text.split(Regex("""(?i)\s+(?:e\s+)?depois\s+"""))
            .map { it.trim() }.filter { it.isNotEmpty() }
        if (depoisParts.size > 1) {
            return if (depoisParts.all { startsWithActionVerb(it) } &&
                depoisParts.all { parse(it) !is ParsedAction.Unknown }
            ) {
                depoisParts
            } else {
                listOf(text)
            }
        }

        // "abre o WhatsApp e liga para..." — split on " e " only when every
        // side starts with an action verb and parses as a local command.
        val andParts = text.split(Regex("""(?i)\s+e\s+"""))
            .map { it.trim() }.filter { it.isNotEmpty() }
        if (andParts.size > 1 && andParts.all { startsWithActionVerb(it) } &&
            andParts.all { parse(it) !is ParsedAction.Unknown }
        ) {
            return andParts
        }
        return listOf(text)
    }

    private fun startsWithActionVerb(part: String): Boolean {
        val lower = stripLeadingPorFavor(part.trim()).lowercase()
        return Regex(
            """^(abre|abra|abrir|liga|ligue|ligar|chama|chame|chamar|alarme|despertador|""" +
                """lembre|lembrete|cria|crie|criar|coloca|coloque|colocar|guarde|salve|""" +
                """acorda|acordar|me\s+acorda|me\s+lembre|liste|listar|mostre|mostra)\b"""
        ).containsMatchIn(lower)
    }

    fun parse(rawText: String): ParsedAction {
        val text = rawText.trim()
        if (text.isEmpty()) return ParsedAction.Unknown

        // Exact short phrases only; a longer question mentioning memory
        // falls through to the general gate and goes to the AI.
        if (isListFactsCommand(text)) return ParsedAction.ListFacts

        if (!isShortLocalCandidate(text, MAX_LOCAL_CHARS, MAX_LOCAL_WORDS)) {
            return ParsedAction.Unknown
        }

        val core = stripLeadingPorFavor(text).trim().trimEnd('.', '!', ' ')
        // Save-fact content may legitimately end in "por favor"; the other
        // commands treat it as politeness, not as part of the argument.
        val politeCore = trailingPorFavor.replace(core, "").trim()

        parseSaveFact(core)?.let { return it }
        parseCall(politeCore)?.let { return it }
        parseAlarm(politeCore)?.let { return it }
        parseReminder(politeCore)?.let { return it }
        // Site/link/página and bare pronouns are never an app name:
        // "abra o site" resolves against the conversation (or asks),
        // it must not become "app chamado site não encontrado".
        parseOpenSite(politeCore)?.let { return it }
        parseOpenApp(politeCore)?.let { return it }

        return ParsedAction.Unknown
    }

    // ------------------------------------------------------------------
    // General gate
    // ------------------------------------------------------------------

    /**
     * True only for a short, single-line, single-sentence, non-question
     * text without markdown/code markers. This is what keeps a pasted
     * master prompt (which mentions "ligar", dates, apps, alarms and
     * reminders) away from the local actions.
     */
    private fun isShortLocalCandidate(text: String, maxChars: Int, maxWords: Int): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || trimmed.length > maxChars) return false
        if (wordCount(trimmed) > maxWords) return false
        if (trimmed.contains('\n') || trimmed.contains('\r')) return false
        if (trimmed.contains('?')) return false

        // Markdown / code / markup markers never appear in a short command.
        // "://" is allowed so a short "abra https://site.com" can parse;
        // length, line and sentence limits still keep prompts out.
        val markers = listOf("`", "**", "__", "##", "](", "<", ">", "{", "}", ";", "=>", "|")
        if (markers.any { trimmed.contains(it) }) return false
        if (trimmed.startsWith("#") || trimmed.startsWith(">") ||
            trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("+ ")
        ) {
            return false
        }

        // More than one sentence (a terminator that is not at the very end)
        // means prose/prompt, not a command. Dots inside a version such as
        // "1.7.1" are not followed by a space, so they do not count.
        val withoutFinalTerminator = trimmed.trimEnd('.', '!', ' ')
        if (Regex("""[.!](\s|$)""").containsMatchIn(withoutFinalTerminator)) return false

        return true
    }

    private fun withinLimit(text: String, maxChars: Int, maxWords: Int): Boolean =
        text.length <= maxChars && wordCount(text) <= maxWords

    private fun wordCount(text: String): Int =
        text.trim().split(Regex("""\s+""")).count { it.isNotEmpty() }

    private fun stripLeadingPorFavor(text: String): String =
        leadingPorFavor.replace(text, "")

    /**
     * True when the argument is only a reference to the conversation
     * ("isso", "disso", "ele", "esse código" without the code). A local
     * action cannot know what it points at, so the AI gets it with the
     * recent history instead of a dumb local error. A clear command
     * that merely mentions a pronoun ("lembre-me de ligar pra ele em
     * 10 minutos") is not deictic-only and keeps working.
     */
    private fun isDeicticOnly(raw: String): Boolean {
        val normalized = raw.lowercase().trim().trimEnd('.', '!', ' ', ',')
            .replace(Regex("""^(o|a|os|as|um|uma)\s+"""), "")
        return normalized in setOf(
            "isso", "disso", "nisso", "isto", "ele", "ela", "eles", "elas",
            "esse", "essa", "este", "esta", "desse", "dessa", "dele", "dela",
            "aí", "ai", "lá", "la", "aquele", "aquela", "aquilo"
        )
    }

    private fun isListFactsCommand(text: String): Boolean {
        if (text.length > 48 || text.contains('\n')) return false
        var normalized = stripLeadingPorFavor(text.trim()).lowercase().trim()
        normalized = normalized.trimEnd('?', '.', '!', ' ')
        normalized = trailingPorFavor.replace(normalized, "").trim()
        return normalized in listFactsPhrases || listFactsPattern.matches(normalized)
    }

    // ------------------------------------------------------------------
    // Save fact: "lembre-se que ..." (short, single sentence)
    // ------------------------------------------------------------------

    private fun parseSaveFact(core: String): ParsedAction? {
        // General gate already applied the 180 chars / 30 words limit, so a
        // long multi-sentence text starting with "lembre-se que" never
        // reaches here.
        val lembreSe = Regex("""(?i)^lembre-se(?:\s+(?:de\s+)?que|\s+de)?\s+(.+)$""")
        val guardeSalve = Regex("""(?i)^(?:guarde|salve)(?:\s+que\s+|:\s*)(.+)$""")
        val fact = (lembreSe.find(core) ?: guardeSalve.find(core))
            ?.groupValues?.get(1)?.trim()?.trimEnd('.', '!', ' ')
            ?: return null
        if (fact.length < 2 || wordCount(fact) > 28) return null
        // "salva isso" / "guarde disso": only the AI, with history,
        // knows what "isso" is. Never save the pronoun as a fact.
        if (isDeicticOnly(fact)) return null
        return ParsedAction.SaveFact(fact)
    }

    // ------------------------------------------------------------------
    // Call: anchored verb + plausible Brazilian number
    // ------------------------------------------------------------------

    private fun parseCall(core: String): ParsedAction? {
        if (!withinLimit(core, 64, 8)) return null
        val match = Regex(
            """(?i)^(ligar|ligue|liga|chamar|chame|chama)(?:\s+(para|pra|pro))?\s+(.+)$"""
        ).find(core) ?: return null

        var target = match.groupValues[3].trim().trimEnd('.', '!', ' ')
        // "liga para o número (11) 99999-8888"
        target = Regex("""(?i)^(?:o\s+)?(?:número|numero|telefone)\s+""").replace(target, "").trim()

        parseBrazilianPhone(target)?.let { digits ->
            return ParsedAction.Call(displayNumber = target, digits = digits)
        }

        // Short contact name plus a number: "liga para Maria 11999998888".
        // A contact name alone is not a Call: there is no number to dial
        // and no contact resolver here, so it goes to the AI instead.
        val contactMatch = Regex(
            """^([\p{L}][\p{L}'-]*(?:\s+[\p{L}][\p{L}'-]*){0,2})\s+""" +
                """(?:(?:no|na|em|pelo|pela)\s+)?(\+?\d[\d\s().-]*\d)$"""
        ).find(target) ?: return null
        val contact = contactMatch.groupValues[1].lowercase()
        if (contact in setOf("o", "a", "um", "uma", "para", "pra", "pro", "agora", "hoje")) {
            return null
        }
        val digits = parseBrazilianPhone(contactMatch.groupValues[2].trim()) ?: return null
        return ParsedAction.Call(displayNumber = target, digits = digits)
    }

    /**
     * Returns the dialable digits for a plausible Brazilian number, or null.
     *
     * Accepted: optional +55 (or plain 55) country code, a valid DDD with
     * optional parentheses, spaces/hyphens/dots as separators, a 9-digit
     * mobile starting with 9 or an 8-digit landline starting with 2-5, a
     * local number without DDD in those same shapes, and 0800 numbers.
     * Dates ("2026-12-11", "20261211"), years, versions and any other digit
     * sequence are rejected.
     */
    private fun parseBrazilianPhone(candidate: String): String? {
        val value = candidate.trim()
        if (value.isEmpty()) return null

        // Date-like sequences are never phone numbers.
        if (Regex("""^\d{4}[-/.]\d{1,2}[-/.]\d{1,2}$""").matches(value)) return null
        if (Regex("""^\d{1,2}[-/.]\d{1,2}[-/.]\d{2,4}$""").matches(value)) return null
        if (Regex("""^(19|20)\d{6}$""").matches(value)) return null

        if (Regex("""^0800[\s.-]?\d{3}[\s.-]?\d{4}$""").matches(value)) {
            return value.filter(Char::isDigit)
        }

        val withDdd = Regex(
            """^(?:\+55\s*)?(?:\(\d{2}\)|\d{2})[\s.-]?\d{4,5}[\s.-]?\d{4}$"""
        )
        val countrySpaced = Regex(
            """^55\s+(?:\(\d{2}\)|\d{2})[\s.-]?\d{4,5}[\s.-]?\d{4}$"""
        )
        val countryPlain = Regex("""^55\d{10,11}$""")
        val local = Regex("""^\d{4,5}[\s.-]?\d{4}$""")
        if (!withDdd.matches(value) && !countrySpaced.matches(value) &&
            !countryPlain.matches(value) && !local.matches(value)
        ) {
            return null
        }

        val hasPlus = value.startsWith("+")
        var digits = value.filter(Char::isDigit)

        // Country code: "+55 ..." always, plain "55" only when the total
        // length proves it (12/13 digits), so DDD 55 numbers still work.
        if (hasPlus) {
            if (!digits.startsWith("55") || digits.length !in 12..13) return null
            digits = digits.drop(2)
        } else if (digits.startsWith("55") && digits.length in 12..13) {
            digits = digits.drop(2)
        }

        return when (digits.length) {
            11 -> { // DDD + mobile
                val ddd = digits.substring(0, 2).toIntOrNull() ?: return null
                if (ddd in validDdds && digits[2] == '9') {
                    if (hasPlus) "+55$digits" else digits
                } else {
                    null
                }
            }
            10 -> { // DDD + landline
                val ddd = digits.substring(0, 2).toIntOrNull() ?: return null
                if (ddd in validDdds && digits[2] in '2'..'5') {
                    if (hasPlus) "+55$digits" else digits
                } else {
                    null
                }
            }
            9 -> if (digits[0] == '9') digits else null // local mobile
            8 -> if (digits[0] in '2'..'5') digits else null // local landline
            else -> null
        }
    }

    // ------------------------------------------------------------------
    // Alarm: anchored "alarme/despertador/acorda" + time
    // ------------------------------------------------------------------

    private fun parseAlarm(core: String): ParsedAction? {
        if (!withinLimit(core, 80, 14)) return null
        val match = Regex(
            """(?i)^(?:me\s+acorda|acorda(?:-me)?|acordar|""" +
                """(?:(?:cria|crie|criar|coloca|coloque|colocar|define|defina|definir|""" +
                """marca|marque|marcar|ativa|ative|ativar|programa|programe|programar)\s+)?""" +
                """(?:um\s+)?(?:alarme|despertador))\s+""" +
                """(?:para\s+(?:às\s+|as\s+)?|às\s+|as\s+)?""" +
                """(\d{1,2})(?:[:h](\d{2})|h)?\b\s*""" +
                """(?:para\s+|com\s+(?:o\s+)?(?:nome|rótulo|rotulo)\s+)?(.*)$"""
        ).find(core) ?: return null

        val hour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].let { if (it.isEmpty()) 0 else it.toIntOrNull() }
            ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null

        var label = match.groupValues[3].trim().trimEnd('.', '!', ' ')
        if (label.equals("amanhã", ignoreCase = true) ||
            label.equals("amanha", ignoreCase = true)
        ) {
            label = ""
        }
        // A leftover date/number or a long tail means this was not a plain
        // alarm command; let the AI deal with it.
        if (wordCount(label) > 6) return null
        if (Regex("""\d{4}-\d{2}-\d{2}""").containsMatchIn(label)) return null
        return ParsedAction.SetAlarm(hour, minute, label)
    }

    // ------------------------------------------------------------------
    // Reminder: anchored "lembre-me/me lembre/lembrete" + short text
    // ------------------------------------------------------------------

    private fun parseReminder(core: String): ParsedAction? {
        if (!withinLimit(core, 140, 24)) return null
        val match = Regex(
            """(?i)^(?:me\s+lembre|lembre-me|lembre|""" +
                """(?:cria|crie|criar|coloca|coloque|colocar)\s+(?:um\s+)?lembrete|lembrete)""" +
                """\b\s*(?:de\s+|para\s+|:\s*)?(.+)$"""
        ).find(core) ?: return null

        var content = match.groupValues[1].trim().trimEnd('.', '!', ' ')
        content = Regex("""(?i)^que\s+""").replace(content, "").trim()
        if (content.isEmpty()) return null

        // Dates this parser cannot represent must not become a wrong
        // reminder today/in 30 minutes; the AI handles them.
        val lowerContent = content.lowercase()
        if (Regex("""\b(amanhã|amanha|semana que vem|mês que vem|mes que vem)\b""")
                .containsMatchIn(lowerContent) ||
            Regex("""\b\d{4}-\d{2}-\d{2}\b""").containsMatchIn(lowerContent) ||
            Regex("""\bdia\s+\d{1,2}\b""").containsMatchIn(lowerContent)
        ) {
            return null
        }

        // "... em 10 minutos" / "... daqui a 1 hora" / "... em 2 dias"
        val delayMatch = Regex(
            """(?i)^(.+?)\s+(?:em|daqui a|dentro de)\s+(\d{1,4})\s*""" +
                """(minutos?|min|horas?|h|dias?)$"""
        ).find(content)
        if (delayMatch != null) {
            val text = cleanReminderText(delayMatch.groupValues[1]) ?: return null
            val amount = delayMatch.groupValues[2].toIntOrNull() ?: return null
            val unit = delayMatch.groupValues[3].lowercase()
            val delayMinutes = when {
                unit.startsWith("min") -> amount
                unit.startsWith("hora") || unit == "h" -> amount * 60
                else -> amount * 24 * 60 // dias
            }
            if (delayMinutes !in 1..(30 * 24 * 60)) return null
            return ParsedAction.Reminder(text, delayMinutes)
        }

        // "... às 7:30"
        val atMatch = Regex(
            """(?i)^(.+?)\s+(?:para\s+)?(?:às|as)\s+(\d{1,2})(?:[:h](\d{2})|h)?$"""
        ).find(content)
        if (atMatch != null) {
            val text = cleanReminderText(atMatch.groupValues[1]) ?: return null
            val hour = atMatch.groupValues[2].toIntOrNull() ?: return null
            val minute = atMatch.groupValues[3]
                .let { if (it.isEmpty()) 0 else it.toIntOrNull() } ?: return null
            if (hour !in 0..23 || minute !in 0..59) return null
            return ParsedAction.ReminderAt(text, hour, minute)
        }

        // A time/delay expression somewhere else in the text is ambiguous;
        // do not silently fall back to the 30-minute default.
        if (findTime(lowerContent) != null ||
            Regex("""\b(em|daqui a|dentro de)\s+\d""").containsMatchIn(lowerContent) ||
            Regex("""\d+\s*(min|horas?)\b""").containsMatchIn(lowerContent)
        ) {
            return null
        }

        val text = cleanReminderText(content) ?: return null
        return ParsedAction.Reminder(text, 30)
    }

    private fun cleanReminderText(raw: String): String? {
        val text = raw.trim().trimEnd('.', '!', ' ', ',')
            .replace(Regex("""(?i)\s+para$"""), "").trim()
        if (text.isEmpty() || text.length > 110 || wordCount(text) > 18) return null
        if (text.all { it.isDigit() || it in ":h.-/ " }) return null
        // "me lembre disso em 10 minutos" has no reminder content of
        // its own; the AI resolves the reference from history.
        if (isDeicticOnly(text)) return null
        return text
    }

    // ------------------------------------------------------------------
    // Open site: explicit URL/domain, generic site/link/página, or a
    // bare pronoun continuation. None of these is an app name.
    // ------------------------------------------------------------------

    private fun parseOpenSite(core: String): ParsedAction? {
        if (!withinLimit(core, 160, 9)) return null
        val match = Regex(
            """(?i)^(abre|abra|abrir|open|acessa|acesse|acessar|entra|entre|entrar)\s+(.+)$"""
        ).find(core) ?: return null
        var target = match.groupValues[2].trim().trimEnd('.', '!', ' ')
        // "entra no site", "acessa a página", "abre o link aí"
        target = Regex("""(?i)^(no|na|em|o|a|os|as|um|uma)\s+""").replace(target, "").trim()
        val lower = target.lowercase()

        if (lower in setOf("navegador", "browser", "web", "internet")) {
            return ParsedAction.OpenBrowser
        }

        // Generic web words, alone or with a possessive tail:
        // "o site", "esse link", "a página dele", "o endereço aí".
        val genericWeb = Regex(
            """(?i)^(esse\s+|essa\s+|este\s+|esta\s+|aquele\s+|aquela\s+)?""" +
                """(site|link|página|pagina|url|endereço|endereco)""" +
                """(\s+(dele|dela|disso|desse|dessa|aí|ai|por favor))?$"""
        )
        if (genericWeb.matches(target)) {
            return ParsedAction.OpenRecentSite(explicitWeb = true)
        }

        // Bare pronoun continuation: "abra ele", "abre esse", "abre isso".
        // Resolved against a cited site when there is one; without one
        // it falls back to the AI, which knows what "ele" refers to.
        if (isDeicticOnly(target)) {
            return ParsedAction.OpenRecentSite(explicitWeb = false)
        }

        // Explicit site the user typed: "abra tenisbard.com.br",
        // "abre o site tenisbard.com.br", "abra https://exemplo.com/x".
        val explicit = Regex("""(?i)^(?:site|link|página|pagina|url)\s+(\S+)$""")
            .find(target)?.groupValues?.get(1) ?: target
        if (!explicit.contains(' ')) {
            RecentSiteResolver.extractSites(explicit).singleOrNull()?.let { site ->
                // The whole target must be the site, not a sentence
                // that merely mentions one.
                val bare = explicit.removePrefix("https://").removePrefix("http://")
                if (bare.startsWith(site.host) || bare.startsWith("www.${site.host}")) {
                    return ParsedAction.OpenSite(site.url, site.host)
                }
            }
        }
        return null
    }

    // ------------------------------------------------------------------
    // Open app: anchored verb + short app name
    // ------------------------------------------------------------------

    private fun parseOpenApp(core: String): ParsedAction? {
        if (!withinLimit(core, 64, 9)) return null
        val match = Regex(
            """(?i)^(abre|abra|abrir|open)\s+(?:o\s+|a\s+|um\s+|uma\s+)?""" +
                """(?:aplicativo\s+|app\s+)?(.+)$"""
        ).find(core) ?: return null

        var name = match.groupValues[2].trim().trimEnd('.', '!', ' ')
        // "abra o app do banco" / "o aplicativo da Caixa": the app is
        // "banco"/"Caixa", not "do banco". Only strip when the user
        // actually said app/aplicativo, so "Banco do Brasil" is intact.
        if (Regex("""(?i)^(abre|abra|abrir|open)\s+(?:o\s+|a\s+|um\s+|uma\s+)?(?:aplicativo|app)\s+""")
                .containsMatchIn(core)
        ) {
            name = Regex("""(?i)^(do|da|de|dos|das)\s+""").replace(name, "").trim()
        }
        if (name.isEmpty() || name.length > 40 || wordCount(name) > 5) return null

        // Generic words and bare references are not app names. Site/
        // link/página/pronoun already returned in parseOpenSite; this
        // is defense in depth so "esse app" never becomes an app
        // literally called "esse app" — the AI resolves it instead.
        val lowerName = name.lowercase()
        if (lowerName in setOf(
                "app", "aplicativo", "site", "link", "página", "pagina",
                "navegador", "esse app", "este app", "aquele app",
                "esse aplicativo", "este aplicativo", "o app", "um app"
            ) || isDeicticOnly(name)
        ) {
            return null
        }
        if (!Regex("""^[\p{L}\p{N}][\p{L}\p{N} +.\-']*$""").matches(name)) return null
        if (name.none { it.isLetter() }) return null // date/version/number, not an app

        // "abre o WhatsApp para mandar mensagem" is a request for the AI,
        // not just opening the app. ("Banco do Brasil" / "Pão de Açúcar"
        // stay valid: de/do/da are allowed inside a name.)
        val nameWords = name.lowercase().split(Regex("""\s+"""))
        val requestWords = setOf(
            "para", "pra", "pro", "e", "que", "quando", "como", "se",
            "depois", "porque", "manda", "mande", "envia", "envie"
        )
        if (nameWords.any { it in requestWords }) return null

        return ParsedAction.OpenApp(name)
    }

    fun findTime(lower: String): Pair<Int, Int>? {
        timePattern.find(lower)?.let {
            val h = it.groupValues[1].toIntOrNull() ?: return null
            val m = it.groupValues[2].toIntOrNull() ?: return null
            if (h in 0..23 && m in 0..59) return h to m
        }
        hourHPattern.find(lower)?.let {
            val h = it.groupValues[1].toIntOrNull() ?: return null
            if (h in 0..23) return h to 0
        }
        hourOnlyPattern.find(lower)?.let {
            val h = it.groupValues[1].toIntOrNull() ?: return null
            if (h in 0..23) return h to 0
        }
        return null
    }
}
