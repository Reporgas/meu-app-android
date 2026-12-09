package com.meuapp

import com.meuapp.skills.SkillRegistry
import com.meuapp.skills.SkillRouter
import com.meuapp.skills.TaskType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillRouterTest {

    @Test
    fun bugMessageRoutesToSystematicDebugging() {
        val routed = SkillRouter.route("o app travou com um bug, não funciona", TaskType.CODE)
        assertTrue(routed.any { it.skill.slug == "systematic-debugging" })
    }

    @Test
    fun testMessageRoutesToTestDrivenDevelopment() {
        val routed = SkillRouter.route("escreva o teste primeiro para esta função", TaskType.CODE)
        assertTrue(routed.any { it.skill.slug == "test-driven-development" })
    }

    @Test
    fun reviewMessageRoutesToCodeReview() {
        val routed = SkillRouter.route("revise este código e ache os problemas", TaskType.CODE)
        assertTrue(routed.any { it.skill.slug == "code-review" })
    }

    @Test
    fun ideaMessageRoutesToIdeaValidation() {
        val routed = SkillRouter.route("vale a pena construir essa ideia de app?", TaskType.CHAT)
        assertTrue(routed.any { it.skill.slug == "idea-validation" })
    }

    @Test
    fun atMostTwoSkillsReturned() {
        // Matches many skills at once: bug + test + review + plan.
        val routed = SkillRouter.route(
            "o app tem um bug, escreva o teste, revise o código e faça um plano",
            TaskType.CODE
        )
        assertTrue(routed.size <= SkillRouter.MAX_SKILLS)
        assertTrue(routed.isNotEmpty())
    }

    @Test
    fun noKeywordMatchReturnsEmpty() {
        val routed = SkillRouter.route("bom dia, tudo bem?", TaskType.CHAT)
        assertTrue(routed.isEmpty())
    }

    @Test
    fun honestFeedbackIsNeverRouted() {
        val routed = SkillRouter.route(
            "seja sincero comigo, me diga a verdade sem filtro",
            TaskType.CHAT
        )
        assertFalse(routed.any { it.skill.slug == SkillRegistry.SKILL_HONEST_FEEDBACK })
    }

    @Test
    fun resultsAreBestFirst() {
        val routed = SkillRouter.route("bug bug bug, e escreva o teste", TaskType.CODE)
        assertTrue(routed.size >= 2)
        assertTrue(routed[0].score >= routed[1].score)
    }

    @Test
    fun codeTaskBonusLiftsProgrammingSkillOverTiedStrategySkill() {
        // "plano" hits writing-plans once; "bug" hits systematic-debugging once.
        // The CODE task bonus (+1 for Programação) must put debugging first.
        val routed = SkillRouter.route("tem um bug no plano", TaskType.CODE)
        assertEquals("systematic-debugging", routed.first().skill.slug)
    }

    @Test
    fun truncateBodyKeepsShortBodiesUntouched() {
        val body = "linha 1\nlinha 2"
        assertEquals(body, SkillRouter.truncateBody(body))
    }

    @Test
    fun truncateBodyCapsLongBodies() {
        val body = "x".repeat(SkillRouter.MAX_BODY_CHARS + 500)
        val truncated = SkillRouter.truncateBody(body)
        assertTrue(truncated.length <= SkillRouter.MAX_BODY_CHARS + 100)
        assertTrue(truncated.contains("trecho resumido"))
    }
}
