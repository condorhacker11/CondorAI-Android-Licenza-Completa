package com.aistudio.condorai.data

import com.aistudio.condorai.BuildConfig
import com.aistudio.condorai.model.SeoData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class GeminiApiService(
    private val apiKeyProvider: () -> String = { BuildConfig.GEMINI_API_KEY }
) {
    private val models = listOf("gemini-4-hydrogen", "gemini-3.5-flash-lite")

    fun cleanHtml(code: String): String {
        var cleaned = code
            .replace(Regex("```html", RegexOption.IGNORE_CASE), "")
            .replace("```", "")
            .trim()
        val doctypeIdx = cleaned.lowercase().indexOf("<!doctype")
        if (doctypeIdx >= 0) {
            cleaned = cleaned.substring(doctypeIdx)
        } else {
            val htmlIdx = cleaned.indexOf("<html")
            if (htmlIdx >= 0) cleaned = cleaned.substring(htmlIdx)
        }
        val endIdx = cleaned.lowercase().lastIndexOf("</html>")
        if (endIdx >= 0) {
            cleaned = cleaned.substring(0, endIdx + 7)
        }
        return cleaned
    }

    fun generateWebsiteStream(prompt: String, template: String): Flow<String> = flow {
        val key = apiKeyProvider().trim()
        if (key.isEmpty()) {
            throw IllegalStateException(
                "GEMINI_API_KEY non configurata nel build Android. Impostala prima di compilare."
            )
        }

        val systemInstruction = """
            Sei un Senior Full-Stack Frontend Designer & Developer.
            Genera un sito web COMPLETO, REALE, RESPONSIVE in un unico file HTML su misura per la richiesta dell'utente.
            REGOLE:
            1. ADERENZA AL 100% AL PROMPT: dedica tutto al tema e ai prodotti indicati ($prompt).
            2. Testi reali in italiano, nessun segnaposto.
            3. Sezioni complete: Header, Hero, Vetrina prodotti/servizi, Chi Siamo, Recensioni, Form Contatti, Footer.
            4. Usa Tailwind CSS CDN (<script src="https://cdn.tailwindcss.com"></script>), FontAwesome CDN e foto Unsplash attinenti.
            5. Stile grafico: $template.
            Restituisci esclusivamente HTML grezzo da <!DOCTYPE html> a </html>.
        """.trimIndent()

        var lastError: Exception? = null
        var emittedAny = false

        for (model in models) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:streamGenerateContent?alt=sse&key=$key")
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15_000
                    readTimeout = 45_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }

                val thinkingLevel = if (model == "gemini-4-hydrogen") "LOW" else "MINIMAL"
                val payload = JSONObject().apply {
                    put("system_instruction", JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
                    })
                    put("contents", JSONArray().put(JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                    }))
                    put("generationConfig", JSONObject().apply {
                        put("thinkingConfig", JSONObject().put("thinkingLevel", thinkingLevel))
                    })
                }

                connection.outputStream.use { os ->
                    os.write(payload.toString().toByteArray(Charsets.UTF_8))
                }

                val status = connection.responseCode
                if (status !in 200..299) {
                    val errText = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    throw IllegalStateException(formatError(status, errText))
                }

                val accumulated = StringBuilder()
                BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        val trimmed = line!!.trim()
                        if (!trimmed.startsWith("data:")) continue
                        val dataStr = trimmed.removePrefix("data:").trim()
                        if (dataStr == "[DONE]" || dataStr.isEmpty()) continue
                        try {
                            val json = JSONObject(dataStr)
                            val delta = json.optJSONArray("candidates")
                                ?.optJSONObject(0)
                                ?.optJSONObject("content")
                                ?.optJSONArray("parts")
                                ?.optJSONObject(0)
                                ?.optString("text", "")
                                .orEmpty()
                            if (delta.isNotEmpty()) {
                                emittedAny = true
                                accumulated.append(delta)
                                emit(cleanHtml(accumulated.toString()))
                            }
                        } catch (_: Exception) {
                            // skip partial SSE frames
                        }
                    }
                }

                if (emittedAny) return@flow
            } catch (e: Exception) {
                lastError = e
            } finally {
                connection?.disconnect()
            }
        }

        throw lastError ?: IllegalStateException("Impossibile generare il sito. Riprova tra qualche secondo.")
    }.flowOn(Dispatchers.IO)

    suspend fun potenziaPrompt(prompt: String): String = withContext(Dispatchers.IO) {
        val key = apiKeyProvider().trim()
        if (key.isEmpty()) {
            throw IllegalStateException(
                "GEMINI_API_KEY non configurata nel build Android. Impostala prima di compilare."
            )
        }

        val systemInstruction = """
            Sei un esperto Web Architect e Senior Creative Director.
            POTENZIA ed espandi la seguente descrizione per la creazione di un sito web professionale completo.
            REGOLA FONDAMENTALE: mantieni AL 100% l'argomento, i prodotti o i servizi indicati dall'utente. Non cambiare mai settore.
            Includi: identità del brand e palette colori su misura, Hero magnetica, vetrina prodotti/servizi con dettagli e prezzi, Chi Siamo, recensioni clienti, form contatti/prenotazione, footer e interattività JS.
            Restituisci esclusivamente il testo del prompt potenziato in italiano, senza markdown né JSON.
        """.trimIndent()

        var lastError: Exception? = null
        for (model in models) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$key")
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15_000
                    readTimeout = 25_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }

                val thinkingLevel = if (model == "gemini-4-hydrogen") "LOW" else "MINIMAL"
                val payload = JSONObject().apply {
                    put("system_instruction", JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
                    })
                    put("contents", JSONArray().put(JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().put(
                            "text",
                            "Descrizione iniziale (mantieni esattamente questo tema):\n\"$prompt\"\n\nGenera la versione potenziata:"
                        )))
                    }))
                    put("generationConfig", JSONObject().apply {
                        put("thinkingConfig", JSONObject().put("thinkingLevel", thinkingLevel))
                    })
                }

                connection.outputStream.use { os ->
                    os.write(payload.toString().toByteArray(Charsets.UTF_8))
                }

                val status = connection.responseCode
                if (status !in 200..299) {
                    val errText = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    throw IllegalStateException(formatError(status, errText))
                }

                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val text = json.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text", "")
                    ?.trim()
                    .orEmpty()

                if (text.isNotEmpty()) return@withContext text
            } catch (e: Exception) {
                lastError = e
            } finally {
                connection?.disconnect()
            }
        }

        throw lastError ?: IllegalStateException("I server Gemini AI sono temporaneamente sovraccarichi. Riprova.")
    }

    suspend fun analyzeSeo(htmlCode: String): SeoData = withContext(Dispatchers.IO) {
        val key = apiKeyProvider().trim()
        if (key.isEmpty()) {
            return@withContext fallbackSeoFromHtml(htmlCode)
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=$key")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 15_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }

            val payload = JSONObject().apply {
                put("contents", JSONArray().put(JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put(
                        "text",
                        "Analizza questo HTML e restituisci solo un JSON valido con title (max 60 caratteri), description (max 160 caratteri), keywords (array di 6 parole), score (0-100):\n${htmlCode.take(4000)}"
                    )))
                }))
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                })
            }

            connection.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
            }

            if (connection.responseCode !in 200..299) {
                return@withContext fallbackSeoFromHtml(htmlCode)
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val text = JSONObject(body)
                .optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text", "")
                .orEmpty()

            val parsed = JSONObject(text)
            val kwArr = parsed.optJSONArray("keywords")
            val keywords = buildList {
                if (kwArr != null) {
                    for (i in 0 until kwArr.length()) add(kwArr.getString(i))
                }
            }.ifEmpty { listOf("web design", "responsive", "ai") }

            SeoData(
                title = parsed.optString("title", "Sito Web Professionale"),
                description = parsed.optString("description", "Sito web responsive ottimizzato con CondorAI."),
                keywords = keywords,
                score = parsed.optInt("score", 85)
            )
        } catch (_: Exception) {
            fallbackSeoFromHtml(htmlCode)
        } finally {
            connection?.disconnect()
        }
    }

    private fun fallbackSeoFromHtml(htmlCode: String): SeoData {
        val title = Regex("<title>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(htmlCode)?.groupValues?.getOrNull(1)?.trim() ?: "Sito Web Professionale"
        val desc = Regex("<meta[^>]*name=[\"']description[\"'][^>]*content=[\"']([^\"']*)[\"']", RegexOption.IGNORE_CASE)
            .find(htmlCode)?.groupValues?.getOrNull(1)?.trim() ?: "Sito web responsive e ottimizzato SEO."
        return SeoData(
            title = title,
            description = desc,
            keywords = listOf("web design", "responsive", "qualità", "digitale"),
            score = 84
        )
    }

    private fun formatError(status: Int, raw: String): String {
        return when {
            status == 503 || raw.contains("UNAVAILABLE", ignoreCase = true) || raw.contains("high demand", ignoreCase = true) ->
                "I server Gemini AI sono temporaneamente sovraccarichi (503). Riprova tra qualche secondo."
            status == 429 || raw.contains("RESOURCE_EXHAUSTED", ignoreCase = true) ->
                "Limite di richieste raggiunto (429). Attendi qualche secondo e riprova."
            status == 401 || status == 403 || raw.contains("API_KEY", ignoreCase = true) ->
                "Chiave API Gemini non valida o mancante nel build."
            else -> "Errore di comunicazione con Gemini AI ($status)."
        }
    }
}
