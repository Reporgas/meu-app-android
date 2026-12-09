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

    /** Histórico máximo enviado ao Ultra (caracteres somados). */
    const val MAX_HISTORY_CHARS_ULTRA = 120_000

    fun isUltra(model: AiModel): Boolean = "ultra" in model.id

    /** Histórico a enviar: Ultra recebe mais (até 40 msgs), os outros, 10. */
    fun selectHistory(model: AiModel, messages: List<ChatMessage>): List<ChatMessage> {
        if (!isUltra(model)) return messages.takeLast(10)
        val recent = messages.takeLast(40)
        var total = 0
        val kept = ArrayDeque<ChatMessage>()
        for (msg in recent.reversed()) {
            if (kept.isNotEmpty() && total + msg.text.length > MAX_HISTORY_CHARS_ULTRA) break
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
     */
    fun buildProjectContext(project: GeneratedProject?): String {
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
            if (used + block.length > MAX_PROJECT_CHARS) {
                // Orçamento estourou: inclui o começo do arquivo e AVISA.
                val room = MAX_PROJECT_CHARS - used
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
