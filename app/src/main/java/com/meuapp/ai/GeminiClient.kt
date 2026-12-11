package com.meuapp.ai

import com.meuapp.data.ChatMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Minimal Gemini client. The API key is supplied at call time from the
 * encrypted settings on the phone — it is never stored in this file.
 * If the key is missing, the caller must not call this client at all.
 */
class GeminiClient {

    /**
     * Streaming de verdade (SSE): o endpoint :streamGenerateContent
     * devolve um evento "data: {...}" por trecho gerado; cada trecho
     * traz candidates[0].content.parts[].text. O texto acumulado vai
     * para [onPartial] a cada trecho, para a bolha crescer na tela.
     * Em erro HTTP, o errorStream é lido por completo como antes.
     */
    suspend fun generate(
        apiKey: String,
        history: List<ChatMessage>,
        userText: String,
        facts: List<String>,
        model: String = "gemini-3.8-flash",
        extraSystem: String = "",
        onPartial: (String) -> Unit = {}
    ): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
                val url = URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/$model:streamGenerateContent?alt=sse&key=$encodedKey"
                )
                val contextText = buildString {
                    append("Você é o Synapse, um assistente pessoal no celular do usuário. ")
                    append("Responda em português, de forma direta e prática. ")
                    append("Você não controla o celular inteiro: só executa as ações que o app oferece (abrir apps, alarme, lembrete e ligação), com as permissões que o usuário conceder. ")
                    if (facts.isNotEmpty()) {
                        append("Fatos que o usuário pediu para lembrar: ")
                        append(facts.joinToString("; "))
                        append(". ")
                    }
                    if (extraSystem.isNotBlank()) append("\n").append(extraSystem)
                    append("Conversa recente:\n")
                    run {
                        var used = 0
                        val recent = history.takeLast(12).reversed().takeWhile { msg ->
                            val fits = used == 0 || used + msg.text.length <= 30_000
                            if (fits) used += msg.text.length
                            fits
                        }.reversed()
                        recent.forEach { append(it.role).append(": ").append(it.text).append("\n") }
                    }
                    append("user: ").append(userText)
                }
                val body = JSONObject().apply {
                    put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", contextText)))))
                }
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 30_000
                    readTimeout = 30_000
                    doOutput = true
                }
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = connection.responseCode
                if (code !in 200..299) {
                    val errorBody = connection.errorStream?.bufferedReader()?.readText() ?: ""
                    connection.disconnect()
                    return@withContext Result.failure(Exception(geminiError(model, code, errorBody)))
                }
                val accumulated = StringBuilder()
                connection.inputStream.bufferedReader().useLines { lines ->
                    for (line in lines) {
                    ensureActive()
                        val data = line.trim()
                        if (!data.startsWith("data:")) continue
                        val json = data.removePrefix("data:").trim()
                        if (json == "[DONE]" || json.isEmpty()) continue
                        val chunk = runCatching {
                            JSONObject(json).optJSONArray("candidates")
                                ?.optJSONObject(0)
                                ?.optJSONObject("content")
                                ?.optJSONArray("parts")
                        }.getOrNull() ?: continue
                        val piece = buildString {
                            for (i in 0 until chunk.length()) {
                                append(chunk.optJSONObject(i)?.optString("text", "").orEmpty())
                            }
                        }
                        if (piece.isNotEmpty()) {
                            accumulated.append(piece)
                            onPartial(accumulated.toString())
                        }
                    }
                }
                connection.disconnect()
                val text = accumulated.toString().trim()
                if (text.isEmpty()) {
                    Result.failure(Exception("A IA não devolveu uma resposta. Tente de novo."))
                } else {
                    Result.success(text)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(Exception("Não consegui falar com a IA agora: ${e.message ?: "sem conexão"}."))
            }
        }

    /**
     * Translates a Gemini HTTP failure into a specific Portuguese message.
     * The error body carries the real reason (error.message, e.g.
     * RESOURCE_EXHAUSTED for a free key calling a paid model) — parse it
     * and show it, instead of the old generic "verifique a chave", which
     * blamed a key that was fine.
     */
    private fun geminiError(model: String, code: Int, body: String): String {
        val detail = runCatching {
            JSONObject(body).optJSONObject("error")?.optString("message", "")
        }.getOrNull().orEmpty().trim().take(200)
        val suffix = if (detail.isNotBlank()) " Detalhe do Google: $detail" else ""
        return when (code) {
            429 -> if (model == "gemini-4-neon" || model == "gemini-4-hydrogen") {
                "Sem cota para esse modelo (código 429): sua chave grátis não cobre modelos pagos — o modelo gratuito é o Gemini 3.8 Flash.$suffix"
            } else {
                "Limite de uso atingido (código 429): muitas requisições em pouco tempo — espere um pouco e tente de novo.$suffix"
            }
            404 -> "Modelo não encontrado (código 404).$suffix"
            401, 403 -> "Chave inválida ou sem permissão (código $code): confira a chave em Ajustes.$suffix"
            else -> "O Gemini respondeu com o código $code.$suffix"
        }
    }
}
