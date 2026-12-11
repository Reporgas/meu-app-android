package com.meuapp.ai

import com.meuapp.createapp.GeneratedProject
import com.meuapp.data.ChatMessage
import java.io.File

/**
 * Contexto grande para o Nemotron Ultra (v1.5.3).
 *
 * O Ultra tem 1M de tokens de contexto, mas até a v1.5.2 o app mandava
 * só as últimas 10 mensagens do chat para o modelo — o contexto gigante
 * ficava sem uso e o arquivo que estava sendo editado nem chegava ao
 * modelo (o `attemptCodeFix` pedia o arquivo corrigido sem mandar o
 * conteúdo dele). Este objeto corrige isso:
 *
 * - Histórico: para o Ultra, até 40 mensagens / 120 mil caracteres;
 *   para os outros modelos, continua 10 mensagens.
 * - Projeto gerado: quando o pedido é de código e existe um projeto
 *   gerado no celular, o conteúdo COMPLETO dos arquivos dele vai junto
 *   (até 600 mil caracteres, ~150 mil tokens — bem dentro do 1M),
 *   com o arquivo principal primeiro. Se o projeto for maior que o
 *   orçamento, o corte é por arquivo e AVISADO no texto — nunca
 *   silencioso, nunca cortando o arquivo principal.
 */
object ProjectContext {

    /** Orçamento do contexto do projeto (~150 mil tokens, folga para a resposta). */
    const val MAX_PROJECT_CHARS = 600_000

    /** Limite de contexto do projeto por provedor (v1.5.5). */
    const val MAX_PROJECT_CHARS_NIM = 600_000
    const val MAX_PROJECT_CHARS_OPENROUTER = 120_000
    const val MAX_PROJECT_CHARS_GEMINI = 120_000

    /** Limite de caracteres do projeto para cada provedor (desconhecido = 120 mil). */
    fun maxProjectCharsFor(providerId: String) = when (providerId) {
        "nvidia" -> MAX_PROJECT_CHARS_NIM
        "openrouter" -> MAX_PROJECT_CHARS_OPENROUTER
        "gemini" -> MAX_PROJECT_CHARS_GEMINI
        else -> 120_000
    }

    /** Orçamento de um arquivo anexado no chat (~15 mil tokens). */
    const val MAX_ATTACHMENT_CHARS = 60_000

    /** Tipos de arquivo aceitos no anexo do chat (v1.5.4). */
    val ATTACHMENT_EXTENSIONS = setOf("kt", "java", "kts", "txt", "md", "json", "xml", "gradle", "properties")

    /** Tamanho máximo de um arquivo anexado no chat: 2 MB. */
    const val MAX_ATTACHMENT_BYTES = 2 * 1024 * 1024

    /**
     * Bloco de um arquivo anexado no chat, pronto para ir no pedido à IA.
     * O nome do arquivo vai junto para o modelo saber o que está lendo.
     * Se o conteúdo passar do orçamento, o corte guarda o começo e o fim
     * e AVISA no texto — nunca silencioso, nunca só o começo.
     */
    fun attachmentBlock(fileName: String, content: String): String {
        if (content.isBlank()) return ""
        val body = if (content.length <= MAX_ATTACHMENT_CHARS) {
            content
        } else {
            val half = MAX_ATTACHMENT_CHARS / 2
            content.take(half) +
                "\n\n[... trecho do meio cortado: o arquivo tem ${content.length} caracteres e só couberam $MAX_ATTACHMENT_CHARS no contexto ...]\n\n" +
                content.takeLast(half)
        }
        val warning = if (content.length > MAX_ATTACHMENT_CHARS) {
            "\n[AVISO: o arquivo $fileName foi cortado (começo e fim enviados, meio cortado). Peça ao usuário o trecho que falta se precisar dele.]\n"
        } else {
            ""
        }
        return "\n\nARQUIVO ANEXADO PELO USUÁRIO: $fileName\n" +
            "Leia este arquivo e use-o para responder — é o código que o usuário quer melhorar. " +
            "Não invente o conteúdo dele, e quando devolver código, devolva o arquivo COMPLETO, nunca só um trecho.\n" +
            "===== CONTEÚDO DE $fileName =====\n$body\n===== FIM DE $fileName =====$warning"
    }

    /** Histórico máximo enviado ao Ultra (caracteres somados). */
    const val MAX_HISTORY_CHARS_ULTRA = 60_000

    /** Orçamento de histórico para modelos comuns (v1.7.0): conversa longa não pesa cada chamada. */
    const val MAX_HISTORY_CHARS = 30_000
    const val MAX_HISTORY_MESSAGES = 12
    const val MAX_HISTORY_MESSAGES_ULTRA = 24

    fun isUltra(model: AiModel): Boolean = "ultra" in model.id

    /**
     * Histórico a enviar (v1.7.0): limitado por mensagens E caracteres.
     * Ultra recebe mais, mas não a conversa inteira; os fatos salvos
     * continuam indo no prompt do sistema. A última mensagem sempre vai.
     */
    fun selectHistory(model: AiModel, messages: List<ChatMessage>): List<ChatMessage> {
        val maxMessages = if (isUltra(model)) MAX_HISTORY_MESSAGES_ULTRA else MAX_HISTORY_MESSAGES
        val maxChars = if (isUltra(model)) MAX_HISTORY_CHARS_ULTRA else MAX_HISTORY_CHARS
        val recent = messages.takeLast(maxMessages)
        var total = 0
        val kept = ArrayDeque<ChatMessage>()
        for (msg in recent.reversed()) {
            if (kept.isNotEmpty() && total + msg.text.length > maxChars) break
            kept.addFirst(msg)
            total += msg.text.length
        }
        return kept.toList()
    }

    /**
     * Conteúdo completo do projeto gerado, pronto para ir no prompt.
     * Arquivos .kt primeiro (o código é o que o modelo mais precisa),
     * depois o resto, na ordem do projeto. Retorna "" quando não há
     * projeto — nesse caso o modelo trabalha só com o pedido.
     * Limite padrão: 600 mil caracteres (NVIDIA NIM).
     */
    fun buildProjectContext(project: GeneratedProject?): String =
        buildProjectContext(project, MAX_PROJECT_CHARS)

    /** Mesmo que [buildProjectContext], com o limite do provedor escolhido. */
    fun buildProjectContext(project: GeneratedProject?, providerId: String): String =
        buildProjectContext(project, maxProjectCharsFor(providerId))

    private fun buildProjectContext(project: GeneratedProject?, limit: Int): String {
        if (project == null) return ""
        val ordered = project.files.sortedWith(
            compareByDescending<String> { it.endsWith(".kt") }.thenBy { it }
        )
        val out = StringBuilder()
        out.append("CONTEXTO DO PROJETO \"${project.appName}\" (arquivos completos — use-os, não invente nomes de arquivos, classes ou funções que não estão aqui):\n")
        var used = out.length
        var cutFiles = 0
        for (path in ordered) {
            val content = runCatching { File(project.directory, path).readText() }.getOrNull() ?: continue
            val block = "\n===== ARQUIVO: $path =====\n$content\n"
            if (used + block.length > limit) {
                // Orçamento estourou: inclui o começo do arquivo e AVISA.
                val room = limit - used
                if (room > 500) {
                    out.append("\n===== ARQUIVO: $path (CORTADO — só o começo, por limite de contexto) =====\n")
                    out.append(block.take(room))
                }
                cutFiles++
                break
            }
            out.append(block)
            used += block.length
        }
        if (cutFiles > 0) {
            out.append("\n[AVISO: $cutFiles arquivo(s) foram cortados pelo limite de contexto. Peça ao usuário qual arquivo priorizar se precisar do resto.]\n")
        }
        return out.toString()
    }

    /** Bloco de instrução que acompanha o contexto do projeto (código). */
    fun codeSystemBlock(projectContext: String): String {
        if (projectContext.isBlank()) return ""
        return "\n\n$projectContext\n\n" +
            "Você tem 1M de tokens de contexto e recebeu o projeto COMPLETO acima. " +
            "Antes de gerar ou corrigir código, leia todos os arquivos. " +
            "Devolva sempre o arquivo COMPLETO corrigido/criado, nunca só um trecho, " +
            "e não mude nomes de arquivos, pacotes ou funções que já existem no projeto " +
            "sem dizer o motivo. Se algo do projeto não coube no contexto, diga qual arquivo faltou em vez de inventar."
    }
}
