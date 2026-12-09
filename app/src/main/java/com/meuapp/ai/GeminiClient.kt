package com.meuapp.ai

import com.meuapp.data.ChatMessage
import kotlinx.coroutines.Dispatchers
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

    suspend fun generate(
        apiKey: String,
        history: List<ChatMessage>,
        userText: String,
        facts: List<String>,
        model: String = "gemini-4-neon",
        extraSystem: String = ""
    ): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
                val url = URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$encodedKey"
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
                    history.takeLast(10).forEach { append(it.role).append(": ").append(it.text).append("\n") }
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
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val responseText = stream?.bufferedReader()?.readText() ?: ""
                connection.disconnect()
                if (code !in 200..299) {
                    return@withContext Result.failure(Exception("Gemini respondeu com o código $code. Verifique a chave em Ajustes."))
                }
                val root = JSONObject(responseText)
                val candidates = root.optJSONArray("candidates")
                val text = candidates?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text", "")
                    ?.trim().orEmpty()
                if (text.isEmpty()) {
                    Result.failure(Exception("A IA não devolveu uma resposta. Tente de novo."))
                } else {
                    Result.success(text)
                }
            } catch (e: Exception) {
                Result.failure(Exception("Não consegui falar com a IA agora: ${e.message ?: "sem conexão"}."))
            }
        }
}
