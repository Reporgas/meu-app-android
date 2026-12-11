package com.meuapp

import com.meuapp.data.ChatMessage
import com.meuapp.data.Conversation
import com.meuapp.data.ConversationLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationLogicTest {

    @Test
    fun titleComesFromFirstUserMessage() {
        val messages = listOf(
            ChatMessage("synapse", "Oi", time = 1),
            ChatMessage("user", "  Como   melhorar o chat do Synapse?  ", time = 2)
        )
        assertEquals("Como melhorar o chat do Synapse?", ConversationLogic.titleFor(messages))
    }

    @Test
    fun emptyConversationHasDefaultTitle() {
        assertEquals(
            ConversationLogic.DEFAULT_TITLE,
            ConversationLogic.titleFor(emptyList())
        )
    }

    @Test
    fun summariesSkipEmptyAndSortByRecent() {
        val old = Conversation(
            id = "old", title = "Antiga", createdAt = 1, updatedAt = 10,
            messages = mutableListOf(ChatMessage("user", "oi", time = 10))
        )
        val recent = Conversation(
            id = "recent", title = "Recente", createdAt = 2, updatedAt = 20,
            messages = mutableListOf(ChatMessage("user", "olá", time = 20))
        )
        val empty = Conversation(id = "empty", createdAt = 3, updatedAt = 30)
        val summaries = ConversationLogic.summaries(listOf(old, empty, recent))
        assertEquals(listOf("recent", "old"), summaries.map { it.id })
    }

    @Test
    fun searchMatchesTitleAndMessageWithoutAccent() {
        val conversation = Conversation(
            id = "1", title = "Encordoamento", createdAt = 1, updatedAt = 2,
            messages = mutableListOf(
                ChatMessage("user", "Quanto custa a mão de obra?", time = 2)
            )
        )
        assertTrue(ConversationLogic.matches(conversation, "encordoamento"))
        assertTrue(ConversationLogic.matches(conversation, "mao de obra"))
        assertFalse(ConversationLogic.matches(conversation, "bicicleta"))
    }
}
