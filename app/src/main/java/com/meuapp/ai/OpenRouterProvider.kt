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

/**
 * OpenRouter provider — one key unlocks Claude, GPT, Muse Ember, Kimi, GLM,
 * Grok and Gemini (via OpenRouter) through the OpenAI-compatible chat API.
 *
 * Endpoint: https://openrouter.ai/api/v1/chat/completions
 * Auth: Authorization: Bearer <key> (key typed in the app settings only).
 * The HTTP-Referer and X-Title headers identify the app, as OpenRouter
 * asks for; they contain no credential.
 *
 * Free models (ids ending in ":free") work on a free OpenRouter account
 * with no card. Paid models need credits on the same account.
 */
class OpenRouterProvider : AiProvider {

    override val id: String = ModelCatalog.PROVIDER_OPENROUTER
    override val displayName: String = "OpenRouter"

    override suspend fun chat(
        model: AiModel,
        messages: List<ChatMessage>,
        facts: List<String>,
        apiKey: String,
        extraSystem: String,
        onPartial: (String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://openrouter.ai/api/v1/chat/completions")
            val systemText = buildString {
                append("Você é o Synapse, um assistente pessoal no celular do usuário. ")
                append("Responda em português, de forma direta e prática. ")
                append("Você não controla o celular inteiro: só executa as ações que o app oferece (abrir apps, alarme, lembrete e ligação), com as permissões que o usuário conceder. ")
                if (facts.isNotEmpty()) {
                    append("Fatos que o usuário pediu para lembrar: ")
                    append(facts.joinToString("; "))
                    append(". ")
                }
                if (extraSystem.isNotBlank()) append("\n").append(extraSystem)
            }
            val apiMessages = JSONArray().apply {
                put(JSONObject().put("role", "system").put("content", systemText))
                ProjectContext.selectHistory(model, messages).forEach { msg ->
                    val role = if (msg.role == "user") "user" else "assistant"
                    put(JSONObject().put("role", role).put("content", msg.text))
                }
            }
            val body = JSONObject().apply {
                put("model", model.id)
                put("messages", apiMessages)
                put("temperature", 0.7)
                // Streaming (SSE): a resposta chega em eventos "data: {...}"
                // com choices[0].delta.content; a bolha cresce na tela.
                put("stream", true)
                // Ultra is slow (~29 tok/s) and writes long code: give it
                // room for a complete file and time to finish it.
                if (ProjectContext.isUltra(model)) put("max_tokens", 32768)
            }
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("HTTP-Referer", "https://github.com/Reporgas/meu-app-android")
                setRequestProperty("X-Title", "Synapse")
                connectTimeout = 30_000
                readTimeout = if (ProjectContext.isUltra(model)) 120_000 else 60_000
                doOutput = true
            }
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code !in 200..299) {
                val errorBody = connection.errorStream?.bufferedReader()?.readText() ?: ""
                connection.disconnect()
                return@withContext Result.failure(Exception(friendlyHttpError(code, errorBody, model)))
            }
            val accumulated = StringBuilder()
            connection.inputStream.bufferedReader().useLines { lines ->
                for (line in lines) {
                    ensureActive()
                    val data = line.trim()
                    if (!data.startsWith("data:")) continue
                    val json = data.removePrefix("data:").trim()
                    if (json == "[DONE]" || json.isEmpty()) continue
                    val piece = runCatching {
                        JSONObject(json).optJSONArray("choices")
                            ?.optJSONObject(0)
                            ?.optJSONObject("delta")
                            ?.optString("content", "")
                            .orEmpty()
                    }.getOrNull().orEmpty()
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
            Result.failure(
                Exception("Não consegui falar com o ${model.displayName} agora: ${e.message ?: "sem conexão"}. Verifique a internet e tente de novo.")
            )
        }
    }

    /** Translates HTTP failures into plain Portuguese the user can act on. */
    private fun friendlyHttpError(code: Int, body: String, model: AiModel): String {
        val detail = runCatching {
            JSONObject(body).optJSONObject("error")?.optString("message", "")
        }.getOrNull().orEmpty().trim().take(200)
        val suffix = if (detail.isNotBlank()) " Detalhe: $detail" else ""
        return when (code) {
            401 -> "Chave do OpenRouter inválida. Confira a chave em Ajustes (ela começa com \"sk-or-\")."
            402 -> "Sem créditos no OpenRouter para este modelo pago. Coloque créditos em openrouter.ai ou use o Nemotron 3 Ultra (grátis)."
            404 -> "Modelo não encontrado no OpenRouter. Ele pode ter mudado de nome — tente outro modelo.$suffix"
            429 -> if (model.tier == ModelTier.FREE) {
                "Limite de uso atingido (código 429): muitas requisições em pouco tempo — espere um pouco e tente de novo.$suffix"
            } else {
                "Sem cota para esse modelo (código 429): ele é pago e sua conta não tem créditos para ele — o modelo gratuito é o Nemotron 3 Ultra.$suffix"
            }
            in 500..599 -> "O OpenRouter está com problema no momento (código $code). Tente de novo em alguns minutos."
            else -> "O OpenRouter respondeu com o código $code.$suffix"
        }
    }
}
