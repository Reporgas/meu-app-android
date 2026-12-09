package com.meuapp

import com.meuapp.ai.AiRouter
import com.meuapp.ai.ModelCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiRouterTest {

    @Test
    fun codeTaskGoesToNeonWhenGeminiKeyExists() {
        val model = AiRouter.chooseAuto("crie um app de lista de compras em Kotlin", true, false)
        assertEquals("gemini-4-neon", model?.id)
    }

    @Test
    fun codeTaskFallsBackToClaudeFableOnOpenRouter() {
        val model = AiRouter.chooseAuto("corrija o bug neste código", false, true)
        assertEquals("anthropic/claude-fable-5.2", model?.id)
    }

    @Test
    fun codeTaskWithNoKeyReturnsNull() {
        assertNull(AiRouter.chooseAuto("gere o código do jogo do aquário", false, false))
    }

    @Test
    fun fastQuestionGoesToHydrogenWhenGeminiKeyExists() {
        val model = AiRouter.chooseAuto("que horas são?", true, false)
        assertEquals("gemini-4-hydrogen", model?.id)
    }

    @Test
    fun fastQuestionFallsBackToFreeDeepSeekOnOpenRouter() {
        val model = AiRouter.chooseAuto("quanto é 12 vezes 8?", false, true)
        assertEquals("deepseek/deepseek-chat:free", model?.id)
    }

    @Test
    fun generalChatPrefersNeonThenSonnet() {
        assertEquals(
            "gemini-4-neon",
            AiRouter.chooseAuto("me conta uma história", true, true)?.id
        )
        assertEquals(
            "anthropic/claude-sonnet-5.5",
            AiRouter.chooseAuto("me conta uma história", false, true)?.id
        )
    }

    @Test
    fun catalogHasUniqueIdsAndKnownProviders() {
        val ids = ModelCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ModelCatalog.all.all { it.providerId == "gemini" || it.providerId == "openrouter" })
        assertNotNull(ModelCatalog.byId("deepseek/deepseek-chat:free"))
        assertNotNull(ModelCatalog.byId("gemini-4-neon"))
    }

    @Test
    fun freeModelsAreLabeledFree() {
        val deepSeek = ModelCatalog.byId("deepseek/deepseek-chat:free")!!
        assertEquals("Grátis", ModelCatalog.tierLabel(deepSeek))
        val fable = ModelCatalog.byId("anthropic/claude-fable-5.2")!!
        assertTrue(ModelCatalog.tierLabel(fable).startsWith("Pago"))
    }

    @Test
    fun isCodeTaskDetectsPortugueseKeywords() {
        assertTrue(AiRouter.isCodeTask("crie um código em Lua para o Roblox"))
        assertFalse(AiRouter.isCodeTask("que horas são?"))
    }
}
