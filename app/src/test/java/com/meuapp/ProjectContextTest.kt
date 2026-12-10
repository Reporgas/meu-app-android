package com.meuapp

import com.meuapp.ai.ProjectContext
import com.meuapp.createapp.GeneratedProject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Limites de contexto por provedor (v1.5.5) e corte de anexo.
 * Teste puro de JVM: só java.io.File temporário, nenhum Context Android.
 */
class ProjectContextTest {

    @Test
    fun maxProjectCharsForIsPerProvider() {
        assertEquals(600_000, ProjectContext.maxProjectCharsFor("nvidia"))
        assertEquals(120_000, ProjectContext.maxProjectCharsFor("openrouter"))
        assertEquals(120_000, ProjectContext.maxProjectCharsFor("gemini"))
        assertEquals(120_000, ProjectContext.maxProjectCharsFor("desconhecido"))
        assertEquals(120_000, ProjectContext.maxProjectCharsFor(""))
    }

    @Test
    fun attachmentBlockReturnsEmptyForBlankContent() {
        assertEquals("", ProjectContext.attachmentBlock("vazio.kt", ""))
        assertEquals("", ProjectContext.attachmentBlock("vazio.kt", "   "))
    }

    @Test
    fun attachmentBlockTruncatesLargeFileKeepingStartAndEnd() {
        val start = "INICIO-" + "a".repeat(40_000)
        val end = "b".repeat(40_000) + "-FIM"
        val content = start + "MEIO".repeat(10_000) + end
        assertTrue(content.length > ProjectContext.MAX_ATTACHMENT_CHARS)
        val block = ProjectContext.attachmentBlock("grande.kt", content)
        assertTrue(block.contains("INICIO-"))
        assertTrue(block.contains("-FIM"))
        assertTrue(block.contains("cortado"))
        assertTrue(block.contains("grande.kt"))
        assertTrue(block.length < content.length)
    }

    @Test
    fun buildProjectContextReturnsSmallProjectContent() {
        val dir = File.createTempFile("synapse-test", "").apply { delete(); mkdirs() }
        try {
            File(dir, "Main.kt").writeText("fun main() { println(\"oi\") }")
            File(dir, "README.md").writeText("# Meu App")
            val project = GeneratedProject("Meu App", "com.teste", dir, listOf("Main.kt", "README.md"))
            val context = ProjectContext.buildProjectContext(project)
            assertTrue(context.contains("Meu App"))
            assertTrue(context.contains("ARQUIVO: Main.kt"))
            assertTrue(context.contains("println(\"oi\")"))
            assertTrue(context.contains("# Meu App"))
            assertFalse(context.contains("cortados"))
            // A sobrecarga com provedor dá o mesmo resultado para projeto pequeno.
            assertEquals(context, ProjectContext.buildProjectContext(project, "openrouter"))
            assertEquals("", ProjectContext.buildProjectContext(null))
            assertEquals("", ProjectContext.buildProjectContext(null, "nvidia"))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun buildProjectContextRespectsPerProviderLimit() {
        val dir = File.createTempFile("synapse-test", "").apply { delete(); mkdirs() }
        try {
            // Arquivo de ~130 mil caracteres: cabe no limite NIM (600k),
            // mas estoura o limite do OpenRouter/Gemini (120k).
            File(dir, "Grande.kt").writeText("x".repeat(130_000))
            val project = GeneratedProject("Grande", "com.teste", dir, listOf("Grande.kt"))
            val nim = ProjectContext.buildProjectContext(project, "nvidia")
            assertFalse(nim.contains("cortados"))
            val openRouter = ProjectContext.buildProjectContext(project, "openrouter")
            assertTrue(openRouter.contains("cortados"))
            // O limite padrão (1 argumento) é o do NIM.
            assertEquals(nim, ProjectContext.buildProjectContext(project))
        } finally {
            dir.deleteRecursively()
        }
    }
}
