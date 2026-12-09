package com.meuapp

import com.meuapp.ai.ToolCallParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolCallParserTest {

    @Test
    fun validCallParsesNameAndArgs() {
        val reply = "Vou abrir o app.\n```tool\n{\"name\": \"open_app\", \"args\": {\"appName\": \"WhatsApp\"}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertEquals(1, parsed.calls.size)
        assertEquals("open_app", parsed.calls[0].name)
        assertEquals("WhatsApp", parsed.calls[0].stringArg("appName"))
        assertTrue(parsed.rejected.isEmpty())
    }

    @Test
    fun unknownToolIsRejected() {
        val reply = "```tool\n{\"name\": \"delete_all\", \"args\": {}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertTrue(parsed.calls.isEmpty())
        assertEquals(1, parsed.rejected.size)
    }

    @Test
    fun malformedJsonIsRejected() {
        val reply = "```tool\n{\"name\": \"open_app\", \"args\": \n```"
        val parsed = ToolCallParser.parse(reply)
        assertTrue(parsed.calls.isEmpty())
        assertTrue(parsed.rejected.isNotEmpty())
    }

    @Test
    fun multipleCallsKeepOrder() {
        val reply = "```tool\n{\"name\": \"open_app\", \"args\": {\"appName\": \"WhatsApp\"}}\n```\n" +
            "```tool\n{\"name\": \"save_fact\", \"args\": {\"fact\": \"gosta de tênis\"}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertEquals(listOf("open_app", "save_fact"), parsed.calls.map { it.name })
    }

    @Test
    fun missingRequiredArgIsRejected() {
        val reply = "```tool\n{\"name\": \"set_alarm\", \"args\": {\"hour\": 7}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertTrue(parsed.calls.isEmpty())
        assertTrue(parsed.rejected.isNotEmpty())
    }

    @Test
    fun outOfRangeHourIsRejected() {
        val reply = "```tool\n{\"name\": \"set_alarm\", \"args\": {\"hour\": 25, \"minute\": 0}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertTrue(parsed.calls.isEmpty())
    }

    @Test
    fun zeroMinuteReminderIsRejected() {
        val reply = "```tool\n{\"name\": \"set_reminder\", \"args\": {\"text\": \"ligar\", \"minutesFromNow\": 0}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertTrue(parsed.calls.isEmpty())
    }

    @Test
    fun numericArgsParseAsInts() {
        val reply = "```tool\n{\"name\": \"set_alarm\", \"args\": {\"hour\": 7, \"minute\": 30, \"label\": \"acordar\"}}\n```"
        val parsed = ToolCallParser.parse(reply)
        assertEquals(7, parsed.calls[0].intArg("hour"))
        assertEquals(30, parsed.calls[0].intArg("minute"))
        assertEquals("acordar", parsed.calls[0].stringArg("label"))
    }

    @Test
    fun plainTextHasNoCallsAndNoRejections() {
        val parsed = ToolCallParser.parse("Olá! Tudo bem?")
        assertTrue(parsed.calls.isEmpty())
        assertTrue(parsed.rejected.isEmpty())
    }

    @Test
    fun stripToolBlocksKeepsProse() {
        val text = "Abrindo!\n```tool\n{\"name\": \"open_app\", \"args\": {\"appName\": \"WhatsApp\"}}\n```\nPronto."
        val stripped = ToolCallParser.stripToolBlocks(text)
        assertFalse(stripped.contains("```tool"))
        assertTrue(stripped.contains("Abrindo!"))
        assertTrue(stripped.contains("Pronto."))
    }
}
