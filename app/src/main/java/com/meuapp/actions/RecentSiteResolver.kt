package com.meuapp.actions

import java.text.Normalizer

/**
 * Resolve "abra o site" / "abre esse" against the recent conversation.
 *
 * Pure Kotlin so it is unit-testable. It only extracts URLs/domains that
 * were actually written in recent messages; it never invents a URL.
 * Bare domains need a known TLD so versions ("1.7.1"), dates, file
 * names ("app-debug.apk") and e-mails do not become sites.
 */
object RecentSiteResolver {

    data class Site(val url: String, val host: String)

    sealed class Resolution {
        data class One(val site: Site) : Resolution()
        data class Ambiguous(val sites: List<Site>) : Resolution()
        object None : Resolution()
    }

    /** How many messages back a cited site still counts as "the site". */
    private const val RECENT_MESSAGES = 8
    private const val MAX_CHOICES = 4

    private val siteRegex = Regex(
        """(?i)(?<![\w@.\-])(?:https?://[^\s<>"'()\[\]]+|www\.[^\s<>"'()\[\]]+|""" +
            """(?:[a-z0-9](?:[a-z0-9\-]*[a-z0-9])?\.)+""" +
            """(?:com\.br|gov\.br|org\.br|net\.br|com|net|org|io|app|dev|br|co|me|site|online|store|info)""" +
            """(?::\d{2,5})?(?:/[^\s<>"'()\[\]]*)?)"""
    )

    /** Every distinct site cited in [text], in the order first cited. */
    fun extractSites(text: String): List<Site> {
        val byHost = LinkedHashMap<String, Site>()
        for (match in siteRegex.findAll(text)) {
            val raw = match.value.trimEnd('.', ',', ';', ':', '!', '?', ')', ']', '}', '"', '\'')
            val site = normalize(raw) ?: continue
            // Same host cited again: keep the newest path, first position.
            byHost[site.host] = site
        }
        return byHost.values.toList()
    }

    /**
     * The most recent message that cites a site decides: one distinct
     * host opens directly, several hosts are a real ambiguity and the
     * caller asks which one instead of guessing.
     */
    fun resolve(recentMessages: List<String>): Resolution {
        for (message in recentMessages.takeLast(RECENT_MESSAGES).asReversed()) {
            val sites = extractSites(message)
            if (sites.isEmpty()) continue
            return if (sites.size == 1) {
                Resolution.One(sites.first())
            } else {
                Resolution.Ambiguous(sites.take(MAX_CHOICES))
            }
        }
        return Resolution.None
    }

    /**
     * Matches a short follow-up ("1", "o primeiro", "o segundo",
     * "tenisbard", "tenisbard.com.br") against pending [choices].
     * Returns null when the reply does not clearly pick one.
     */
    fun choose(text: String, choices: List<Site>): Site? {
        if (choices.isEmpty()) return null
        val normalized = normalizeWords(text)
        if (normalized.isEmpty() || normalized.split(" ").size > 5) return null

        val ordinal = when {
            normalized in setOf("1", "um", "o um", "primeiro", "o primeiro", "a primeira", "primeira") -> 0
            normalized in setOf("2", "dois", "o dois", "segundo", "o segundo", "a segunda", "segunda") -> 1
            normalized in setOf("3", "tres", "o tres", "terceiro", "o terceiro", "a terceira", "terceira") -> 2
            normalized in setOf("4", "quatro", "o quatro", "quarto", "o quarto", "a quarta", "quarta") -> 3
            else -> null
        }
        if (ordinal != null) return choices.getOrNull(ordinal)

        val words = normalized.split(" ").toSet()
        val matches = choices.filter { site ->
            val host = site.host.lowercase()
            val label = host.removePrefix("www.").substringBefore('.')
            normalized == host || normalized == "www.$host" ||
                label in words || host in words
        }
        return matches.singleOrNull()
    }

    private fun normalize(raw: String): Site? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val withScheme = when {
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            else -> "https://$trimmed"
        }
        val host = withScheme
            .substringAfter("://")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .substringBefore(':')
            .lowercase()
        if (!host.contains('.') || host.startsWith('.') || host.endsWith('.')) return null
        if (host.any { it.isWhitespace() }) return null
        return Site(url = withScheme, host = host.removePrefix("www."))
    }

    private fun normalizeWords(text: String): String {
        val noAccents = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("""\p{InCombiningDiacriticalMarks}+"""), "")
        return noAccents.replace(Regex("""[^a-z0-9. ]"""), " ")
            .replace(Regex("""\s+"""), " ").trim()
    }
}
