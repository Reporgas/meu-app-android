package com.meuapp

import com.meuapp.actions.RecentSiteResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentSiteResolverTest {

    @Test
    fun oneRecentDomainOpensDirectly() {
        val resolution = RecentSiteResolver.resolve(
            listOf(
                "qual o site da Bard?",
                "A Loja Tenis Bard fica em Curitiba. Site: tenisbard.com.br, " +
                    "atende de segunda a sexta."
            )
        )
        assertTrue(resolution is RecentSiteResolver.Resolution.One)
        val site = (resolution as RecentSiteResolver.Resolution.One).site
        assertEquals("tenisbard.com.br", site.host)
        assertEquals("https://tenisbard.com.br", site.url)
    }

    @Test
    fun twoRecentDomainsAreAmbiguousInCitedOrder() {
        // The exact shape of Gustavo's screenshot: the AI cited two
        // different sites and asked which one he meant.
        val resolution = RecentSiteResolver.resolve(
            listOf(
                "Tem duas coisas diferentes com esse nome: " +
                    "1. Loja Tenis Bard, site tenisbard.com.br. " +
                    "2. Tênis Adidas Bard, vendido na Netshoes " +
                    "(netshoes.com.br/busca/tenis-adidas-bard). " +
                    "Qual dos dois você procura?"
            )
        )
        assertTrue(resolution is RecentSiteResolver.Resolution.Ambiguous)
        val sites = (resolution as RecentSiteResolver.Resolution.Ambiguous).sites
        assertEquals(listOf("tenisbard.com.br", "netshoes.com.br"), sites.map { it.host })
        assertEquals(
            "https://netshoes.com.br/busca/tenis-adidas-bard",
            sites[1].url
        )
    }

    @Test
    fun noSiteInContextResolvesToNone() {
        assertTrue(
            RecentSiteResolver.resolve(
                listOf("oi", "Oi! Em que posso ajudar?", "abra o site")
            ) is RecentSiteResolver.Resolution.None
        )
        assertTrue(
            RecentSiteResolver.resolve(emptyList())
                is RecentSiteResolver.Resolution.None
        )
    }

    @Test
    fun siteCitedByUserStillCountsWhenAiReplyHasNone() {
        val resolution = RecentSiteResolver.resolve(
            listOf(
                "olha esse aqui: www.exemplo.com.br/pagina",
                "Vi, é a página inicial deles.",
                "abre esse"
            )
        )
        assertTrue(resolution is RecentSiteResolver.Resolution.One)
        val site = (resolution as RecentSiteResolver.Resolution.One).site
        assertEquals("exemplo.com.br", site.host)
        assertEquals("https://www.exemplo.com.br/pagina", site.url)
    }

    @Test
    fun versionsDatesFilesAndEmailsAreNotSites() {
        val sites = RecentSiteResolver.extractSites(
            "Synapse v1.7.1 de 2026-12-11, arquivo app-debug.apk, " +
                "contato@tenisbard.com.br e preço 159.90"
        )
        assertTrue(sites.isEmpty())
    }

    @Test
    fun markdownAndFullUrlsExtractCleanly() {
        val sites = RecentSiteResolver.extractSites(
            "Veja [a loja](https://tenisbard.com.br) ou https://exemplo.com/x."
        )
        assertEquals(
            listOf("tenisbard.com.br", "exemplo.com"),
            sites.map { it.host }
        )
        assertEquals("https://exemplo.com/x", sites[1].url)
    }

    @Test
    fun shortChoicePicksPendingSite() {
        val choices = listOf(
            RecentSiteResolver.Site("https://tenisbard.com.br", "tenisbard.com.br"),
            RecentSiteResolver.Site("https://netshoes.com.br", "netshoes.com.br")
        )
        assertEquals("tenisbard.com.br", RecentSiteResolver.choose("o primeiro", choices)?.host)
        assertEquals("netshoes.com.br", RecentSiteResolver.choose("2", choices)?.host)
        assertEquals("tenisbard.com.br", RecentSiteResolver.choose("tenisbard", choices)?.host)
        assertEquals(
            "netshoes.com.br",
            RecentSiteResolver.choose("abre o netshoes.com.br", choices)?.host
        )
        assertNull(RecentSiteResolver.choose("faz isso", choices))
        assertNull(RecentSiteResolver.choose("e o preço dele", choices))
    }
}
