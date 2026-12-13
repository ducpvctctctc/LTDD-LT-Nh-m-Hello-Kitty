package com.ute.studentapp.trangadmin

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors

/** Shared REST client. Android must call an API; it must never connect directly to SQL Server. */
class AdminApiClient(context: Context) {
    private val baseUrl = context.getString(R.string.api_base_url).trimEnd('/') + "/"
    private val executor = Executors.newSingleThreadExecutor()
    @Volatile private var token: String? = null

    data class Result(val ok: Boolean, val body: JSONObject?, val message: String)

    fun login(email: String, password: String, done: (Result) -> Unit) = request(
        path = "auth/login",
        method = "POST",
        body = JSONObject().put("email", email).put("password", password),
        authenticated = false
    ) { result ->
        val role = result.body?.optJSONObject("user")?.optString("role")
        if (result.ok && role.equals("ADMIN", ignoreCase = true)) {
            token = result.body?.optString("accessToken")?.takeIf { it.isNotBlank() }
            done(result)
        } else if (result.ok) {
            done(Result(false, null, "Tài khoản này không có quyền ADMIN."))
        } else done(result)
    }

    fun get(path: String, done: (Result) -> Unit) = request(path, "GET", null, true, done)
    fun post(path: String, body: JSONObject, done: (Result) -> Unit) = request(path, "POST", body, true, done)
    fun put(path: String, body: JSONObject, done: (Result) -> Unit) = request(path, "PUT", body, true, done)
    fun delete(path: String, done: (Result) -> Unit) = request(path, "DELETE", null, true, done)

    private fun request(
        path: String,
        method: String,
        body: JSONObject?,
        authenticated: Boolean,
        done: (Result) -> Unit
    ) {
        executor.execute {
            val result = try {
                val connection = (URL(baseUrl + path.trimStart('/')).openConnection() as HttpURLConnection).apply {
                    requestMethod = method
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("Accept", "application/json")
                    body?.let {
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    }
                    if (authenticated && !token.isNullOrBlank()) {
                        setRequestProperty("Authorization", "Bearer $token")
                    }
                }
                body?.let { payload ->
                    connection.outputStream.use { it.write(payload.toString().toByteArray(StandardCharsets.UTF_8)) }
                }
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val text = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()
                connection.disconnect()
                val json = text.takeIf { it.isNotBlank() }?.let { runCatching { JSONObject(it) }.getOrNull() }
                Result(status in 200..299, json, json?.optString("message")?.takeIf { it.isNotBlank() }
                    ?: if (status in 200..299) "Thành công" else "Máy chủ trả về HTTP $status")
            } catch (error: Exception) {
                Result(false, null, error.localizedMessage ?: "Không thể kết nối máy chủ")
            }
            done(result)
        }
    }
}
