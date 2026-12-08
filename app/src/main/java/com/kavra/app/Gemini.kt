package com.kavra.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Gemini {
    private const val HOST = "https://googleapis.com"
    private const val PATH = "/v1beta/models/gemini-2.5-flash:generateContent"

    fun chat(ctx: Context, system: String, history: List<Pair<String, String>>): String {
        return KeyVault.use(ctx) { key -> call(key, system, history) }
            ?: throw IllegalStateException("API anahtarı yok. Önce Anahtar ekranından kaydet.")
    }

    private fun call(key: String, system: String, history: List<Pair<String, String>>): String {
        val body = JSONObject()
        body.put(
            "systemInstruction",
            JSONObject().put("parts", JSONArray().put(JSONObject().put("text", system)))
        )
        val contents = JSONArray()
        for ((role, text) in history) {
            contents.put(
                JSONObject().put("role", role)
                    .put("parts", JSONArray().put(JSONObject().put("text", text)))
            )
        }
        body.put("contents", contents)

        val conn = URL("https", HOST, PATH).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 90000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.setRequestProperty("x-goog-api-key", key)
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val txt = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                val msg = try {
                    JSONObject(txt).getJSONObject("error").getString("message")
                } catch (e: Exception) { txt.take(200) }
                throw RuntimeException("HTTP $code: $msg")
            }
            val cands = JSONObject(txt).optJSONArray("candidates")
            val parts = cands?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
                ?: throw RuntimeException("Boş yanıt (içerik filtrelenmiş olabilir).")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
            return sb.toString().trim()
        } finally {
            conn.disconnect()
        }
    }
}
