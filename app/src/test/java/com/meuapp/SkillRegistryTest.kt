package com.meuapp

import com.meuapp.skills.SkillRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillRegistryTest {

    @Test
    fun catalogHasTwentyEightSkillsWithUniqueSlugs() {
        val slugs = SkillRegistry.all.map { it.slug }
        assertEquals(28, slugs.size)
        assertEquals(28, slugs.toSet().size)
        assertTrue(slugs.contains("agir-por-gustavo"))
        assertTrue(slugs.contains("nao-repetir-erros"))
    }

    @Test
    fun routableExcludesOnlyTheCoreSkill() {
        val routable = SkillRegistry.routable()
        assertEquals(27, routable.size)
        assertFalse(routable.any { it.isCore })
        assertTrue(routable.all { it.keywords.isNotEmpty() })
    }

    @Test
    fun honestFeedbackIsTheOnlyCoreSkill() {
        val core = SkillRegistry.all.filter { it.isCore }
        assertEquals(1, core.size)
        assertEquals(SkillRegistry.SKILL_HONEST_FEEDBACK, core.first().slug)
    }

    @Test
    fun modoRealBlockIsShortAndRequiresPortuguese() {
        val block = SkillRegistry.MODO_REAL_BLOCK
        assertTrue(block.isNotBlank())
        assertTrue(block.length < 1500)
        assertTrue(block.contains("pt-BR"))
        assertTrue(block.contains("Never flatter"))
    }

    @Test
    fun borgheiSkillsCarryTheCommonsClauseNote() {
        val market = SkillRegistry.bySlug("market-research")
        val analytics = SkillRegistry.bySlug("product-analytics")
        assertNotNull(market)
        assertNotNull(analytics)
        assertTrue(market!!.licenseNote.contains("Commons Clause"))
        assertTrue(analytics!!.licenseNote.contains("Commons Clause"))
    }

    @Test
    fun parseFrontmatterExtractsNameAndDescription() {
        val text = "---\nname: test-driven-development\n" +
            "description: Enforce RED-GREEN-REFACTOR for new code.\n---\n\n# Test-Driven Development\n"
        val parsed = SkillRegistry.parseFrontmatter(text)
        assertNotNull(parsed)
        assertEquals("test-driven-development", parsed!!.first)
        assertEquals("Enforce RED-GREEN-REFACTOR for new code.", parsed.second)
    }

    @Test
    fun parseFrontmatterHandlesQuotedDescription() {
        val text = "---\nname: honest-feedback\n" +
            "description: \"Modo Real\" — be direct with the user.\n---\n"
        val parsed = SkillRegistry.parseFrontmatter(text)
        assertNotNull(parsed)
        assertEquals("honest-feedback", parsed!!.first)
        assertTrue(parsed.second.contains("Modo Real"))
    }

    @Test
    fun parseFrontmatterReturnsNullWithoutFrontmatter() {
        assertNull(SkillRegistry.parseFrontmatter("# Just a title\nNo frontmatter here.\n"))
        assertNull(SkillRegistry.parseFrontmatter("---\nname: only-name\n---\n"))
    }

    @Test
    fun stripFrontmatterRemovesLeadingBlock() {
        val text = "---\nname: x\ndescription: y\n---\n\n# Title\nBody here."
        val stripped = SkillRegistry.stripFrontmatter(text)
        assertFalse(stripped.contains("name: x"))
        assertTrue(stripped.startsWith("# Title"))
    }

    @Test
    fun stripFrontmatterLeavesPlainTextUntouched() {
        val text = "# Title\nBody here."
        assertEquals(text, SkillRegistry.stripFrontmatter(text))
    }
}
