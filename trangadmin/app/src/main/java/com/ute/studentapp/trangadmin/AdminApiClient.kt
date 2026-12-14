package com.ute.studentapp.trangadmin

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors

/** Admin calls the shared REST API; SQL credentials stay on the backend. */
class AdminApiClient(context: Context) {
    private val baseUrl = context.getString(R.string.api_base_url).trimEnd('/') + "/"
    private val executor = Executors.newSingleThreadExecutor()
    @Volatile private var token: String? = null

    data class Result(val ok: Boolean, val body: JSONObject?, val message: String, val status: Int = 0)

    fun logout() { token = null }

    fun login(email: String, password: String, done: (Result) -> Unit) {
        token = null
        request("auth/login", "POST", JSONObject().put("email", email).put("password", password), false) { result ->
            val role = result.body?.optJSONObject("user")?.optString("role")
            val jwt = result.body?.optString("token")?.takeIf { it.isNotBlank() && it != "null" }
            if (result.ok && role.equals("ADMIN", ignoreCase = true) && jwt != null) {
                token = jwt; done(result)
            } else if (result.ok) {
                done(Result(false, null, if (!role.equals("ADMIN", true)) "Tài khoản này không có quyền ADMIN." else "API không trả token hợp lệ.", 403))
            } else done(result)
        }
    }

    fun get(path: String, done: (Result) -> Unit) = request(path, "GET", null, true, done)
    fun post(path: String, body: JSONObject, done: (Result) -> Unit) = request(path, "POST", body, true, done)
    fun put(path: String, body: JSONObject, done: (Result) -> Unit) = request(path, "PUT", body, true, done)
    fun delete(path: String, done: (Result) -> Unit) = request(path, "DELETE", null, true, done)

    private fun request(path: String, method: String, body: JSONObject?, authenticated: Boolean, done: (Result) -> Unit) {
        val authToken = token
        executor.execute {
            var connection: HttpURLConnection? = null
            val result = try {
                if (authenticated && authToken.isNullOrBlank()) {
                    Result(false, null, "Bạn cần đăng nhập lại", 401)
                } else {
                    val conn = URL(baseUrl + path.trimStart('/')).openConnection() as HttpURLConnection
                    connection = conn
                    conn.instanceFollowRedirects = false
                    conn.requestMethod = method
                    conn.connectTimeout = 10_000
                    conn.readTimeout = 20_000
                    conn.setRequestProperty("Accept", "application/json")
                    if (authenticated) conn.setRequestProperty("Authorization", "Bearer $authToken")
                    body?.let {
                        conn.doOutput = true
                        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                        conn.outputStream.use { out -> out.write(it.toString().toByteArray(StandardCharsets.UTF_8)) }
                    }
                    val status = conn.responseCode
                    val stream = if (status in 200..299) conn.inputStream else conn.errorStream
                    val text = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()
                    val json = runCatching { JSONObject(text) }.getOrNull()
                    val ok = status in 200..299 && json?.optBoolean("success", false) == true
                    Result(ok, json, json?.optString("message")?.takeIf { it.isNotBlank() }
                        ?: if (ok) "Thành công" else "API trả về HTTP $status hoặc dữ liệu không hợp lệ", status)
                }
            } catch (error: Exception) {
                Result(false, null, error.localizedMessage ?: "Không thể kết nối máy chủ")
            } finally { connection?.disconnect() }
            done(result)
        }
    }
}
