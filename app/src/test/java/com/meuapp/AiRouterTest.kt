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
    fun codeTaskGoesToFreeNemotronFirst() {
        // Auto mode never picks a paid model: code goes to the free
        // Nemotron 3 Ultra (OpenRouter) when that key exists (v1.5.3:
        // Ultra is the default for code, Super VL is the fast fallback).
        val model = AiRouter.chooseAuto("corrija o bug neste código", false, true)
        assertEquals("nvidia/nemotron-3-ultra-550b-a55b:free", model?.id)
    }

    @Test
    fun codeTaskPrefersNvidiaNimOverOpenRouter() {
        // NVIDIA NIM has a much bigger free limit (~10.000 req/dia vs
        // 50/dia on OpenRouter), so it wins when its key is set.
        val model = AiRouter.chooseAuto("corrija o bug neste código", false, true, true)
        assertEquals("nvidia/nemotron-3-ultra-550b-a55b", model?.id)
    }

    @Test
    fun codeTaskWithNvidiaKeyOnlyGoesToNimNemotron() {
        val model = AiRouter.chooseAuto("crie um app de lista de compras em Kotlin", false, false, true)
        assertEquals("nvidia/nemotron-3-ultra-550b-a55b", model?.id)
    }

    @Test
    fun codeTaskFallsBackToFreeFlashOnGeminiOnly() {
        val model = AiRouter.chooseAuto("crie um app de lista de compras em Kotlin", true, false)
        assertEquals("gemini-3.8-flash", model?.id)
    }

    @Test
    fun codeTaskWithNoKeyReturnsNull() {
        assertNull(AiRouter.chooseAuto("gere o código do jogo do aquário", false, false))
    }

    @Test
    fun fastQuestionGoesToFreeFlashWhenGeminiKeyExists() {
        val model = AiRouter.chooseAuto("que horas são?", true, false)
        assertEquals("gemini-3.8-flash", model?.id)
    }

    @Test
    fun fastQuestionFallsBackToFreeNemotronOnOpenRouter() {
        val model = AiRouter.chooseAuto("quanto é 12 vezes 8?", false, true)
        assertEquals("nvidia/nemotron-3.5-super-vl:free", model?.id)
    }

    @Test
    fun generalChatUsesFreeModelsOnly() {
        assertEquals(
            "gemini-3.8-flash",
            AiRouter.chooseAuto("me conta uma história", true, true)?.id
        )
        assertEquals(
            "nvidia/nemotron-3.5-super-vl:free",
            AiRouter.chooseAuto("me conta uma história", false, true)?.id
        )
    }

    @Test
    fun autoNeverPicksPaidModels() {
        // Every text shape, with either key, must resolve to a FREE model.
        val texts = listOf(
            "crie um app de lista de compras em Kotlin",
            "que horas são?",
            "me conta uma história",
            "pesquise o preço da Hyper-G"
        )
        for (text in texts) {
            for ((gemini, openRouter, nvidia) in listOf(
                Triple(true, false, false),
                Triple(false, true, false),
                Triple(true, true, false),
                Triple(false, false, true),
                Triple(false, true, true)
            )) {
                val model = AiRouter.chooseAuto(text, gemini, openRouter, nvidia)
                assertNotNull("auto returned null for '$text' ($gemini/$openRouter/$nvidia)", model)
                assertEquals(
                    "auto picked a paid model for '$text'",
                    com.meuapp.ai.ModelTier.FREE, model!!.tier
                )
            }
        }
    }

    @Test
    fun catalogHasUniqueIdsAndKnownProviders() {
        val ids = ModelCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ModelCatalog.all.all {
            it.providerId == "gemini" || it.providerId == "openrouter" || it.providerId == "nvidia"
        })
        assertNotNull(ModelCatalog.byId("meta/muse-ember-1.1:free"))
        assertNotNull(ModelCatalog.byId("gemini-3.8-flash"))
        assertNotNull(ModelCatalog.byId("gemini-4-neon"))
        // Nemotron, free, both routes — OpenRouter ":free" and NIM direct
        // (NIM ids have NO ":free" suffix).
        assertNotNull(ModelCatalog.byId("nvidia/nemotron-3.5-super-vl:free"))
        assertNotNull(ModelCatalog.byId("nvidia/nemotron-3-ultra-550b-a55b:free"))
        assertNotNull(ModelCatalog.byId("nvidia/nemotron-3.5-super-vl-120b-a12b"))
        assertNotNull(ModelCatalog.byId("nvidia/nemotron-3-ultra-550b-a55b"))
        assertNull(ModelCatalog.byId("nvidia/nemotron-3.5-super-vl-120b-a12b:free"))
        // The dead DeepSeek slug must not be shipped anymore.
        assertNull(ModelCatalog.byId("deepseek/deepseek-chat:free"))
    }

    @Test
    fun nemotronModelsAreLabeledFreeAndNeedTheRightKey() {
        val viaOpenRouter = ModelCatalog.byId("nvidia/nemotron-3.5-super-vl:free")!!
        assertEquals(com.meuapp.ai.ModelTier.FREE, viaOpenRouter.tier)
        assertEquals("Grátis", ModelCatalog.tierLabel(viaOpenRouter))
        assertEquals("openrouter", AiRouter.keyNeededFor(viaOpenRouter))
        val viaNvidia = ModelCatalog.byId("nvidia/nemotron-3.5-super-vl-120b-a12b")!!
        assertEquals(com.meuapp.ai.ModelTier.FREE, viaNvidia.tier)
        assertEquals("Grátis", ModelCatalog.tierLabel(viaNvidia))
        assertEquals("nvidia", AiRouter.keyNeededFor(viaNvidia))
        assertTrue(AiRouter.missingKeyMessage(viaNvidia).contains("build.nvidia.com"))
    }

    @Test
    fun freeModelsAreLabeledFree() {
        val ember = ModelCatalog.byId("meta/muse-ember-1.1:free")!!
        assertEquals("Grátis", ModelCatalog.tierLabel(ember))
        val flash = ModelCatalog.byId("gemini-3.8-flash")!!
        assertEquals("Grátis", ModelCatalog.tierLabel(flash))
        val fable = ModelCatalog.byId("anthropic/claude-fable-5.2")!!
        assertTrue(ModelCatalog.tierLabel(fable).startsWith("Pago"))
        // Paid Gemini models must not be labeled free.
        val hydrogen = ModelCatalog.byId("gemini-4-hydrogen")!!
        assertTrue(ModelCatalog.tierLabel(hydrogen).startsWith("Pago"))
    }

    @Test
    fun ultraFallbackChainIsFreeOnly() {
        // The 429 fallback must never land on a paid model: every model
        // the router can pick in auto mode is FREE.
        val ultraNim = ModelCatalog.byId("nvidia/nemotron-3-ultra-550b-a55b")!!
        val ultraOr = ModelCatalog.byId("nvidia/nemotron-3-ultra-550b-a55b:free")!!
        assertEquals(com.meuapp.ai.ModelTier.FREE, ultraNim.tier)
        assertEquals(com.meuapp.ai.ModelTier.FREE, ultraOr.tier)
        assertEquals("nvidia", AiRouter.keyNeededFor(ultraNim))
        assertEquals("openrouter", AiRouter.keyNeededFor(ultraOr))
        assertTrue(AiRouter.missingKeyMessage(ultraNim).contains("build.nvidia.com"))
    }

    @Test
    fun shortAnalysisDoesNotTriggerThreeCallResearchMode() {
        assertFalse(AiRouter.shouldUseResearchMode("analise isso"))
        assertTrue(AiRouter.shouldUseResearchMode("pesquise e compare as opções"))
    }

    @Test
    fun isCodeTaskDetectsPortugueseKeywords() {
        assertTrue(AiRouter.isCodeTask("crie um código em Lua para o Roblox"))
        assertFalse(AiRouter.isCodeTask("que horas são?"))
    }
}
