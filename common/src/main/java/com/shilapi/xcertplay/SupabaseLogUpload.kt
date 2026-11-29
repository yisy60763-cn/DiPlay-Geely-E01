package com.shilapi.xcertplay

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Sends a user-generated diagnostic report through the project's Supabase Edge Function.
 * GitHub and email credentials remain on the server; the app only carries public Supabase keys.
 */
internal object SupabaseLogUpload {
    const val MAX_BYTES = 5 * 1024 * 1024

    data class Result(
        val githubUploaded: Boolean,
        val emailSent: Boolean,
        val githubUrl: String?,
        val emailRecipient: String?,
        val failures: List<String>,
    ) {
        val complete: Boolean get() = githubUploaded && emailSent
    }

    fun enabled(url: String, publishableKey: String, anonJwt: String): Boolean =
        url.startsWith("https://") &&
            url.substringAfter("https://").substringBefore('/').endsWith(".supabase.co") &&
            publishableKey.isNotBlank() &&
            anonJwt.split('.').size == 3

    /**
     * The gateway validates the legacy anon JWT when verify_jwt is enabled. The apikey header
     * may use the current sb_publishable key; it is not itself a bearer JWT.
     */
    fun post(
        projectUrl: String,
        publishableKey: String,
        anonJwt: String,
        fileName: String,
        report: String,
    ): Result {
        check(enabled(projectUrl, publishableKey, anonJwt)) {
            "Supabase upload is not configured. Set the project URL, publishable API key, and legacy anon JWT."
        }
        val reportBytes = report.toByteArray(Charsets.UTF_8)
        check(reportBytes.isNotEmpty()) { "The diagnostic report is empty." }
        check(reportBytes.size <= MAX_BYTES) {
            "The diagnostic report is ${reportBytes.size} bytes; the server limit is $MAX_BYTES bytes."
        }

        val safeName = fileName.map { ch ->
            if (ch.isLetterOrDigit() || ch == '-' || ch == '_' || ch == '.') ch else '-'
        }.joinToString("").ifBlank { "DiPlay-diagnostic.txt" }
        val endpoint = URL(projectUrl.trimEnd('/') + "/functions/v1/diagnostic-upload")
        val payload = JSONObject()
            .put("fileName", safeName)
            .put("report", report)
            .toString()
            .toByteArray(Charsets.UTF_8)

        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 20_000
            readTimeout = 120_000
            setFixedLengthStreamingMode(payload.size)
            setRequestProperty("apikey", publishableKey)
            setRequestProperty("Authorization", "Bearer $anonJwt")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            connection.outputStream.use { it.write(payload) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                error("Supabase function HTTP $code: ${body.take(500).ifBlank { "No response body" }}")
            }

            val json = runCatching { JSONObject(body) }.getOrElse {
                error("Supabase returned an unreadable response (HTTP $code).")
            }
            val github = json.optJSONObject("github")
            val email = json.optJSONObject("email")
            val failuresJson = json.optJSONArray("failures")
            val failures = (0 until (failuresJson?.length() ?: 0)).mapNotNull { failuresJson?.optString(it) }
            Result(
                githubUploaded = github?.optBoolean("uploaded", false) == true,
                emailSent = email?.optBoolean("sent", false) == true,
                githubUrl = github?.optString("url")?.takeUnless { it == "null" || it.isBlank() },
                emailRecipient = email?.optString("recipient")?.takeUnless { it == "null" || it.isBlank() },
                failures = failures,
            )
        } finally {
            connection.disconnect()
        }
    }
}
