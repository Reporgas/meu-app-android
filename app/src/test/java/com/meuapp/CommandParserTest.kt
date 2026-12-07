package com.meuapp

import com.meuapp.actions.CommandParser
import com.meuapp.actions.ParsedAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandParserTest {

    @Test
    fun openAppParsesName() {
        val action = CommandParser.parse("abre o WhatsApp")
        assertTrue(action is ParsedAction.OpenApp)
        assertEquals("WhatsApp", (action as ParsedAction.OpenApp).appName)
    }

    @Test
    fun alarmParsesTime() {
        val action = CommandParser.parse("alarme às 7:30")
        assertTrue(action is ParsedAction.SetAlarm)
        val alarm = action as ParsedAction.SetAlarm
        assertEquals(7, alarm.hour)
        assertEquals(30, alarm.minute)
    }

    @Test
    fun reminderParsesMinutes() {
        val action = CommandParser.parse("lembre-me de beber água em 10 minutos")
        assertTrue(action is ParsedAction.Reminder)
        assertEquals(10, (action as ParsedAction.Reminder).delayMinutes)
    }

    @Test
    fun chainedCommandsSplit() {
        val parts = CommandParser.splitChained("abre o WhatsApp e depois liga para 11999998888")
        assertEquals(2, parts.size)
        assertTrue(CommandParser.parse(parts[1]) is ParsedAction.Call)
    }

    @Test
    fun unknownStaysUnknown() {
        assertTrue(CommandParser.parse("qual é a capital da França?") is ParsedAction.Unknown)
    }
}
