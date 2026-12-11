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

    // ------------------------------------------------------------------
    // Regression: a pasted master prompt must go to the AI, never to a
    // local action. This is the v1.7.0 bug where the date 2026-12-11 in
    // a long prompt became "Você quer mesmo ligar para 20261211?".
    // ------------------------------------------------------------------

    @Test
    fun masterPromptWithLigarAndDateIsNotACall() {
        val prompt = """
            # Prompt mestre do Synapse
            Você é um agente profissional. Data de referência: 2026-12-11.
            Antes de ligar qualquer recurso novo, revise o projeto inteiro,
            abra o aplicativo apenas quando o usuário pedir, crie um alarme
            somente com horário explícito e envie um lembrete somente com
            prazo claro. Nunca invente um número de telefone a partir de uma
            data, de uma versão ou de um código colado no meio do texto.
            Depois de revisar, explique o plano em detalhes e aguarde a
            aprovação antes de alterar qualquer arquivo do projeto.
        """.trimIndent()
        assertTrue(CommandParser.parse(prompt) is ParsedAction.Unknown)
        // The chained splitter must not slice the prompt into commands.
        assertEquals(listOf(prompt), CommandParser.splitChained(prompt))
    }

    @Test
    fun longTextWithOpenAlarmAndReminderWordsIsNotAnAction() {
        val text = "Explique em detalhes como um sistema poderia abrir o WhatsApp, " +
            "criar um alarme às 7:30 e enviar um lembrete para beber água em 10 minutos, " +
            "considerando permissões, bateria, notificações e o que acontece quando o " +
            "celular está bloqueado ou sem internet durante a madrugada inteira."
        assertTrue(CommandParser.parse(text) is ParsedAction.Unknown)
        assertEquals(listOf(text), CommandParser.splitChained(text))
    }

    @Test
    fun longSaveFactWithSeveralSentencesIsNotHijacked() {
        val text = "Lembre-se que o projeto tem várias regras importantes. " +
            "Primeiro, nunca ligue para um número retirado de uma data como 2026-12-11. " +
            "Segundo, abra o aplicativo somente quando houver um comando curto e claro. " +
            "Terceiro, qualquer prompt longo deve ser enviado para a inteligência artificial."
        assertTrue(CommandParser.parse(text) is ParsedAction.Unknown)
    }

    @Test
    fun questionWithLigarAndNumberIsNotACall() {
        assertTrue(
            CommandParser.parse("Você pode ligar para 11999998888?") is ParsedAction.Unknown
        )
        assertTrue(
            CommandParser.parse("Para qual número devo ligar em 2026-12-11?")
                is ParsedAction.Unknown
        )
    }

    @Test
    fun questionsWithAlarmReminderAndOpenAppAreUnknown() {
        assertTrue(CommandParser.parse("Você consegue criar um alarme às 7:30?")
            is ParsedAction.Unknown)
        assertTrue(CommandParser.parse("Pode me lembrar de beber água em 10 minutos?")
            is ParsedAction.Unknown)
        assertTrue(CommandParser.parse("Você pode abrir o WhatsApp?")
            is ParsedAction.Unknown)
    }

    @Test
    fun dateIsNeverAPhoneNumber() {
        assertTrue(CommandParser.parse("liga para 2026-12-11") is ParsedAction.Unknown)
        assertTrue(CommandParser.parse("liga para 20261211") is ParsedAction.Unknown)
        assertTrue(CommandParser.parse("ligue para 11/12/2026") is ParsedAction.Unknown)
    }

    @Test
    fun chainedLongPromptIsNotSplit() {
        val text = "Revise o projeto inteiro com calma e depois liga para 11999998888 " +
            "somente se todas as regras do prompt mestre tiverem sido conferidas, " +
            "incluindo a data 2026-12-11, o alarme às 7:30 e o lembrete de beber água."
        assertEquals(listOf(text), CommandParser.splitChained(text))
        assertTrue(CommandParser.parse(text) is ParsedAction.Unknown)
    }

    // ------------------------------------------------------------------
    // Short, clear commands keep working.
    // ------------------------------------------------------------------

    @Test
    fun callWithPlainNumberStillWorks() {
        val action = CommandParser.parse("liga para 11999998888")
        assertTrue(action is ParsedAction.Call)
        assertEquals("11999998888", (action as ParsedAction.Call).digits)
    }

    @Test
    fun callWithFormattedDddParsesDigits() {
        val action = CommandParser.parse("liga para (11) 99999-8888")
        assertTrue(action is ParsedAction.Call)
        assertEquals("11999998888", (action as ParsedAction.Call).digits)
        assertEquals("(11) 99999-8888", action.displayNumber)
    }

    @Test
    fun callWithCountryCodeAndPorFavorParses() {
        val action = CommandParser.parse("por favor, ligue para +55 (11) 99999-8888")
        assertTrue(action is ParsedAction.Call)
        assertEquals("+5511999998888", (action as ParsedAction.Call).digits)
    }

    @Test
    fun callWithContactAndNumberParses() {
        val action = CommandParser.parse("chame a Maria no 11 99999-8888")
        assertTrue(action is ParsedAction.Call)
        assertEquals("11999998888", (action as ParsedAction.Call).digits)

        val bare = CommandParser.parse("liga para Maria 11999998888")
        assertTrue(bare is ParsedAction.Call)
        assertEquals("11999998888", (bare as ParsedAction.Call).digits)
    }

    @Test
    fun alarmVariantsParse() {
        val created = CommandParser.parse("cria um alarme às 7:30")
        assertTrue(created is ParsedAction.SetAlarm)
        assertEquals(7, (created as ParsedAction.SetAlarm).hour)
        assertEquals(30, created.minute)

        val labelled = CommandParser.parse("alarme às 6:45 para academia")
        assertTrue(labelled is ParsedAction.SetAlarm)
        assertEquals("academia", (labelled as ParsedAction.SetAlarm).label)
    }

    @Test
    fun reminderVariantsParse() {
        val minutes = CommandParser.parse("me lembre de beber água em 10 minutos")
        assertTrue(minutes is ParsedAction.Reminder)
        assertEquals("beber água", (minutes as ParsedAction.Reminder).text)
        assertEquals(10, minutes.delayMinutes)

        val at = CommandParser.parse("lembre-me de sair às 18:30")
        assertTrue(at is ParsedAction.ReminderAt)
        assertEquals(18, (at as ParsedAction.ReminderAt).hour)
        assertEquals(30, at.minute)
    }

    @Test
    fun openAppVariantsParse() {
        val porFavor = CommandParser.parse("por favor, abre o WhatsApp")
        assertTrue(porFavor is ParsedAction.OpenApp)
        assertEquals("WhatsApp", (porFavor as ParsedAction.OpenApp).appName)

        val multiWord = CommandParser.parse("abrir o Banco do Brasil")
        assertTrue(multiWord is ParsedAction.OpenApp)
        assertEquals("Banco do Brasil", (multiWord as ParsedAction.OpenApp).appName)
    }

    @Test
    fun shortSaveFactAndListFactsStillWork() {
        val save = CommandParser.parse("lembre-se que meu nome é Gustavo")
        assertTrue(save is ParsedAction.SaveFact)
        assertEquals("meu nome é Gustavo", (save as ParsedAction.SaveFact).fact)

        assertTrue(CommandParser.parse("o que você lembra?") is ParsedAction.ListFacts)
        assertTrue(
            CommandParser.parse(
                "O que você lembra sobre todas as regras do prompt mestre colado ontem?"
            ) is ParsedAction.Unknown
        )
    }

    // ------------------------------------------------------------------
    // Regression v1.7.2: "abra o site" after the AI cited
    // tenisbard.com.br became "app chamado site não encontrado".
    // Generic web words and bare pronouns are never an app name.
    // ------------------------------------------------------------------

    @Test
    fun openSiteGenericWordsResolveFromContextNotApp() {
        for (text in listOf(
            "abra o site", "abre o link", "abre a página", "abra esse link",
            "entra no site", "acessa a pagina", "abra o site dele"
        )) {
            val action = CommandParser.parse(text)
            assertTrue("$text -> $action", action is ParsedAction.OpenRecentSite)
            assertTrue((action as ParsedAction.OpenRecentSite).explicitWeb)
        }
    }

    @Test
    fun openPronounContinuationResolvesFromContextNotApp() {
        for (text in listOf("abra ele", "abre esse", "abre isso", "abra essa")) {
            val action = CommandParser.parse(text)
            assertTrue("$text -> $action", action is ParsedAction.OpenRecentSite)
            assertTrue(!(action as ParsedAction.OpenRecentSite).explicitWeb)
        }
    }

    @Test
    fun openExplicitDomainParsesAsSite() {
        val bare = CommandParser.parse("abra tenisbard.com.br")
        assertTrue(bare is ParsedAction.OpenSite)
        assertEquals("tenisbard.com.br", (bare as ParsedAction.OpenSite).host)

        val withWord = CommandParser.parse("abre o site tenisbard.com.br")
        assertTrue(withWord is ParsedAction.OpenSite)
        assertEquals("https://tenisbard.com.br", (withWord as ParsedAction.OpenSite).url)

        val full = CommandParser.parse("abra https://exemplo.com/pagina")
        assertTrue(full is ParsedAction.OpenSite)
        assertEquals("exemplo.com", (full as ParsedAction.OpenSite).host)
    }

    @Test
    fun openBrowserWordOpensBrowserNotApp() {
        assertTrue(CommandParser.parse("abra o navegador") is ParsedAction.OpenBrowser)
    }

    @Test
    fun openRealAppStillWorks() {
        val whatsapp = CommandParser.parse("abra o WhatsApp")
        assertTrue(whatsapp is ParsedAction.OpenApp)
        assertEquals("WhatsApp", (whatsapp as ParsedAction.OpenApp).appName)

        val banco = CommandParser.parse("abra o app do banco")
        assertTrue(banco is ParsedAction.OpenApp)
        assertEquals("banco", (banco as ParsedAction.OpenApp).appName)

        val caixa = CommandParser.parse("abrir o aplicativo da Caixa")
        assertTrue(caixa is ParsedAction.OpenApp)
        assertEquals("Caixa", (caixa as ParsedAction.OpenApp).appName)
    }

    // ------------------------------------------------------------------
    // Continuations that only make sense with conversation context go
    // to the AI (Unknown here), never to a dumb local action. The AI
    // receives the recent history and decides tool or short question.
    // ------------------------------------------------------------------

    @Test
    fun contextContinuationsGoToAi() {
        for (text in listOf(
            "faz isso",
            "manda o link",
            "e o preço dele",
            "corrige esse código",
            "salva isso",
            "guarde disso",
            "me lembre disso em 10 minutos",
            "liga pra ele",
            "abre esse app",
            "manda pra ele",
            "e depois",
            "continua"
        )) {
            assertTrue(
                "$text -> ${CommandParser.parse(text)}",
                CommandParser.parse(text) is ParsedAction.Unknown
            )
        }
    }

    @Test
    fun clearCommandMentioningPronounStillWorks() {
        val reminder = CommandParser.parse("lembre-me de ligar pra ele em 10 minutos")
        assertTrue(reminder is ParsedAction.Reminder)
        assertEquals("ligar pra ele", (reminder as ParsedAction.Reminder).text)
    }
}
