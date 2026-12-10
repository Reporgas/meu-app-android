package com.meuapp

import com.meuapp.ai.ProjectContext
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AttachmentTest {

    @Test
    fun attachmentBlockIncludesFileNameAndContent() {
        val block = ProjectContext.attachmentBlock("MainActivity.kt", "fun main() {}")
        assertTrue(block.contains("MainActivity.kt"))
        assertTrue(block.contains("fun main() {}"))
    }

    @Test
    fun attachmentBlockTruncatesKeepingStartAndEndAndWarns() {
        val content = "A".repeat(40_000) + "MEIO" + "B".repeat(40_000)
        val block = ProjectContext.attachmentBlock("Longo.kt", content)
        assertTrue(block.contains("cortado"))
        assertTrue(block.startsWith("\n\nARQUIVO ANEXADO"))
        assertTrue(block.contains("A".repeat(100)))
        assertTrue(block.contains("B".repeat(100)))
        assertFalse(block.contains("MEIO"))
    }

    @Test
    fun attachmentExtensionsCoverCodeAndText() {
        val accepted = ProjectContext.ATTACHMENT_EXTENSIONS
        assertTrue(accepted.contains("kt"))
        assertTrue(accepted.contains("java"))
        assertTrue(accepted.contains("kts"))
        assertTrue(accepted.contains("txt"))
        assertTrue(accepted.contains("md"))
        assertTrue(accepted.contains("json"))
        assertTrue(accepted.contains("xml"))
        assertTrue(accepted.contains("gradle"))
        assertTrue(accepted.contains("properties"))
        assertFalse(accepted.contains("pdf"))
        assertFalse(accepted.contains("apk"))
    }
}
