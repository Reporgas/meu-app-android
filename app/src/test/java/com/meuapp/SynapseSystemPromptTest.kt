package com.meuapp

import com.meuapp.ai.SynapseSystemPrompt
import com.meuapp.ai.ToolCatalog
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SynapseSystemPromptTest {

    private val prompt = SynapseSystemPrompt.build(listOf("meu nome é Gustavo"))

    @Test
    fun identitySaysModelIsConfiguredAndCanCode() {
        assertTrue(prompt.contains("agente de IA pessoal do Gustavo"))
        assertTrue(prompt.contains("Poco X7 Pro"))
        assertTrue(prompt.contains("há um modelo de IA configurado"))
        assertTrue(prompt.contains("nunca diga que não tem LLM configurado"))
        assertTrue(prompt.contains("escrever, revisar e corrigir código"))
    }

    @Test
    fun oldLimitingPhraseIsGone() {
        assertFalse(prompt.contains("só executa as ações que o app oferece"))
        assertFalse(prompt.contains("Não gero código"))
        assertFalse(SynapseSystemPrompt.IDENTITY.contains("assistente pessoal no celular do usuário"))
    }

    @Test
    fun noPcAndNoInternalToolNames() {
        assertTrue(prompt.contains("não tem PC"))
        assertTrue(prompt.contains("nunca mande ele abrir Android Studio ou VS Code"))
        assertTrue(prompt.contains("GitHub Actions"))
        assertTrue(prompt.contains("Nunca exponha nome interno de ferramenta"))
        assertTrue(prompt.contains("criar rascunho do app, buscar na web, ler a página"))
    }

    @Test
    fun githubCodingToolsAreNextPhaseNotImpossible() {
        assertTrue(prompt.contains("ferramentas de agente de código no GitHub"))
        assertTrue(prompt.contains("ainda são uma fase seguinte"))
        assertTrue(prompt.contains("sem dizer que programar é impossível"))
    }

    @Test
    fun createAppUsesSensibleDefaults() {
        assertTrue(prompt.contains("gere você mesmo o nome técnico do pacote"))
        assertTrue(prompt.contains("Nada de interrogatório"))
        val createApp = ToolCatalog.byName("create_app_draft")
        assertTrue(createApp != null)
        assertFalse(createApp!!.requiredArgs.contains("packageName"))
        assertTrue(createApp.optionalArgs.contains("packageName"))
    }

    @Test
    fun factsAndExtraSystemAreIncluded() {
        val built = SynapseSystemPrompt.build(listOf("fato um"), "BLOCO EXTRA")
        assertTrue(built.contains("fato um"))
        assertTrue(built.contains("BLOCO EXTRA"))
    }
}
