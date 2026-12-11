package com.meuapp

import com.meuapp.ui.MarkdownBlock
import com.meuapp.ui.MarkdownParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownParserTest {

    @Test
    fun headingParagraphAndLists() {
        val blocks = MarkdownParser.parse(
            "# Título\n\nTexto com **negrito**.\n\n- um\n- dois\n\n1. primeiro\n2. segundo"
        )
        assertEquals(MarkdownBlock.Heading(1, "Título"), blocks[0])
        assertTrue(blocks[1] is MarkdownBlock.Paragraph)
        assertEquals("um", (blocks[2] as MarkdownBlock.BulletItem).text)
        assertEquals("dois", (blocks[3] as MarkdownBlock.BulletItem).text)
        assertEquals(1, (blocks[4] as MarkdownBlock.OrderedItem).number)
        assertEquals(2, (blocks[5] as MarkdownBlock.OrderedItem).number)
    }

    @Test
    fun closedCodeBlockKeepsLanguageAndCode() {
        val blocks = MarkdownParser.parse("Antes\n\n```kotlin\nval x = 1\n```\n\nDepois")
        val code = blocks.filterIsInstance<MarkdownBlock.Code>().single()
        assertEquals("kotlin", code.language)
        assertEquals("val x = 1", code.code)
        assertTrue(code.closed)
    }

    @Test
    fun unclosedFenceDuringStreamingBecomesCodeWithoutFence() {
        val blocks = MarkdownParser.parse("Veja:\n\n```kotlin\nval x =")
        val code = blocks.filterIsInstance<MarkdownBlock.Code>().single()
        assertEquals("kotlin", code.language)
        assertEquals("val x =", code.code)
        assertFalse(code.closed)
    }

    @Test
    fun quoteAndRule() {
        val blocks = MarkdownParser.parse("> frase citada\n> continua\n\n---\n\nfim")
        assertEquals("frase citada continua", (blocks[0] as MarkdownBlock.Quote).text)
        assertTrue(blocks[1] is MarkdownBlock.Rule)
    }

    @Test
    fun boldLineIsNotBullet() {
        val blocks = MarkdownParser.parse("**Importante:** leia isto")
        assertTrue(blocks.single() is MarkdownBlock.Paragraph)
    }

    @Test
    fun blankIsEmpty() {
        assertTrue(MarkdownParser.parse("  \n\n ").isEmpty())
    }
}
