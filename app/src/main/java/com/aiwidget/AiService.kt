package com.aiwidget

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object AiService {

    private const val BASE_URL = "https://ninerouter-deploy.onrender.com/v1"
    private const val API_KEY = "sk-484cf09a949977b3-94bi6k-c2ec03f7"
    private const val MODEL = "gpt-3.5-turbo"

    suspend fun getReply(context: Context, message: String): String = withContext(Dispatchers.IO) {
        callApi(message)
    }

    private fun callApi(message: String): String {
        val url = URL("$BASE_URL/chat/completions")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Authorization", "Bearer $API_KEY")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true
        conn.connectTimeout = 15000
        conn.readTimeout = 15000

        val json = buildString {
            append("{\"model\":\"$MODEL\",\"messages\":[{\"role\":\"user\",\"content\":\"")
            append(message.replace("\"", "\\\"").replace("\n", "\\n"))
            append("\"}],\"max_tokens\":256}")
        }

        try {
            conn.outputStream.write(json.toByteArray())
            val response = BufferedReader(InputStreamReader(conn.inputStream)).readText()

            val content = response.split("\"content\":\"")
                .getOrNull(1)
                ?.split("\"")
                ?.getOrNull(0)
                ?.replace("\\n", "\n")
                ?.replace("\\\"", "\"")

            return content ?: "Maaf, saya tak dapat proses permintaan tu."
        } catch (e: Exception) {
            return "Ralat: ${e.message}"
        } finally {
            conn.disconnect()
        }
    }

    /** Guna mock je kalau nak offline */
    @Suppress("unused")
    private fun mockReply(message: String): String {
        val replies = listOf(
            "Saya faham. Boleh cerita lebih lanjut?",
            "Menarik! Apa lagi yang anda nak tahu?",
            "Baik, saya akan bantu. Apa yang anda perlukan?",
            "Saya sedang memproses soalan anda…",
            "Terima kasih! Ada apa-apa lagi yang saya boleh bantu?"
        )
        return replies[message.length % replies.size]
    }
}
