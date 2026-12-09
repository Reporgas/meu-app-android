package com.meuapp

import com.meuapp.ai.PlanExecutor
import com.meuapp.ai.PlanStep
import com.meuapp.ai.StepOutcome
import com.meuapp.ai.ToolCall
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanExecutorTest {

    @Test
    fun parsePlanMixesToolAndNoteSteps() {
        val text = "1. ```tool\n{\"name\": \"open_app\", \"args\": {\"appName\": \"WhatsApp\"}}\n```\n" +
            "2. Resumir o que foi feito."
        val steps = PlanExecutor.parsePlan(text)
        assertEquals(2, steps.size)
        assertTrue(steps[0] is PlanStep.Tool)
        assertEquals("open_app", (steps[0] as PlanStep.Tool).call.name)
        assertTrue(steps[1] is PlanStep.Note)
    }

    @Test
    fun parsePlanCapsAtSixSteps() {
        val text = (1..9).joinToString("\n") { "$it. Passo $it." }
        assertEquals(6, PlanExecutor.parsePlan(text).size)
    }

    @Test
    fun parsePlanWithoutNumbersIsEmpty() {
        assertTrue(PlanExecutor.parsePlan("Olá, tudo bem?").isEmpty())
    }

    @Test
    fun parseNumberedItemsKeepsMultilineBodies() {
        val text = "1. Primeira pergunta\ncom continuação\n2. Segunda pergunta"
        val items = PlanExecutor.parseNumberedItems(text, 3)
        assertEquals(2, items.size)
        assertTrue(items[0].contains("continuação"))
    }

    @Test
    fun executeRunsAllStepsInOrder() = runBlocking {
        val seen = mutableListOf<String>()
        val steps = listOf(PlanStep.Note("um"), PlanStep.Note("dois"))
        val outcomes = PlanExecutor.execute(steps, { _, _, _ -> }) { step ->
            val text = (step as PlanStep.Note).text
            seen.add(text)
            StepOutcome(true, "ok $text")
        }
        assertEquals(listOf("um", "dois"), seen)
        assertTrue(outcomes.all { it.ok })
    }

    @Test
    fun executeRetriesOnceThenSucceeds() = runBlocking {
        var attempts = 0
        val steps = listOf(PlanStep.Tool(ToolCall("open_app", mapOf("appName" to "Whats App"))))
        val outcomes = PlanExecutor.execute(steps, { _, _, _ -> }) {
            attempts++
            if (attempts == 1) StepOutcome(false, "não encontrei") else StepOutcome(true, "abri")
        }
        assertEquals(2, attempts)
        assertTrue(outcomes[0].ok)
    }

    @Test
    fun executeContinuesAfterDoubleFailure() = runBlocking {
        val steps = listOf(PlanStep.Note("falha"), PlanStep.Note("depois"))
        val outcomes = PlanExecutor.execute(steps, { _, _, _ -> }) { step ->
            if ((step as PlanStep.Note).text == "falha") StepOutcome(false, "falhou")
            else StepOutcome(true, "ok")
        }
        assertEquals(2, outcomes.size)
        assertFalse(outcomes[0].ok)
        assertTrue(outcomes[1].ok)
    }

    @Test
    fun simplifiedOpenAppUsesFirstWord() {
        val step = PlanStep.Tool(ToolCall("open_app", mapOf("appName" to "Whats App")))
        val simple = step.simplified() as PlanStep.Tool
        assertEquals("Whats", simple.call.stringArg("appName"))
    }

    @Test
    fun simplifiedNoteIsUnchanged() {
        val step = PlanStep.Note("resumir")
        assertEquals(step, step.simplified())
    }
}
