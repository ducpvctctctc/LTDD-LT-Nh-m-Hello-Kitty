package com.thuvienlasach.khachhang.network

import com.thuvienlasach.khachhang.models.Sach
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// Emulator + adb reverse tcp:5088 tcp:5088
// Khi dung emulator khong reverse: doi thanh http://10.0.2.2:5088
object ApiService {


    private const val BASE_URL = "http://10.120.199.91:5088"
    @Volatile var token: String? = null
    fun imageUrl(path: String?): String? = when {
        path.isNullOrBlank() -> null
        path.startsWith("http://") || path.startsWith("https://") -> path
        path.startsWith("/") -> BASE_URL + path
        else -> "$BASE_URL/$path"
    }

    private suspend fun req(method: String, route: String, body: JSONObject? = null): JSONObject = withContext(Dispatchers.IO) {
        val conn = URL(BASE_URL + route).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = method
            conn.connectTimeout = 10000
            conn.readTimeout = 20000
            conn.setRequestProperty("Accept", "application/json")
            token?.let { conn.setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body.toString()) }
            }
            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else conn.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val json = try { JSONObject(response) } catch (_: Exception) { JSONObject() }
            if (status !in 200..299 || !json.optBoolean("success", false)) {
                throw IllegalStateException(json.optString("message", "Lỗi máy chủ HTTP $status"))
            }
            json
        } finally { conn.disconnect() }
    }

    fun parseBook(item: JSONObject) = Sach(
        bookId = item.getInt("BookId"),
        tenSach = item.optString("Title"),
        tacGia = item.optString("Author"),
        theLoai = item.optString("CategoryName"),
        moTa = item.optString("Description"),
        giaThue = item.optInt("RentalPricePerDay"),
        tienCoc = item.optInt("DepositAmount"),
        soLuongCon = item.optInt("AvailableQuantity"),
        anhBia = item.optString("CoverUrl").takeIf { it.isNotBlank() && it != "null" }
    )
    private fun bookList(array: JSONArray): List<Sach> = (0 until array.length()).map { parseBook(array.getJSONObject(it)) }
    suspend fun layDanhSachSach() = bookList(req("GET", "/api/books").getJSONArray("books"))
    suspend fun goiYSach() = bookList(req("GET", "/api/recommendations").getJSONArray("books"))
    suspend fun sachYeuThich() = bookList(req("GET", "/api/favorites").getJSONArray("books"))
    suspend fun chiTietSach(id: Int) = req("GET", "/api/books/$id")
    suspend fun luotXem(id: Int) = req("POST", "/api/books/$id/view", JSONObject())
    suspend fun yeuThich(id: Int) = req("POST", "/api/favorites/$id", JSONObject())
    suspend fun boYeuThich(id: Int) = req("DELETE", "/api/favorites/$id")
    suspend fun danhGia(id: Int, rating: Int, comment: String) = req("POST", "/api/reviews/$id", JSONObject().put("rating", rating).put("comment", comment))
    suspend fun gioHang() = req("GET", "/api/cart").getJSONArray("items")
    suspend fun themGioHang(id: Int, qty: Int) = req("PUT", "/api/cart/$id", JSONObject().put("quantity", qty))
    suspend fun xoaGioHang(id: Int) = req("DELETE", "/api/cart/$id")
    suspend fun datThue(days: Int, method: String, code: String, note: String) = req("POST", "/api/orders", JSONObject()
        .put("rentalDays", days).put("paymentMethod", method).put("discountCode", code).put("note", note))
    suspend fun danhSachDon() = req("GET", "/api/orders").getJSONArray("orders")
    suspend fun chiTietDon(id: Int) = req("GET", "/api/orders/$id")
    suspend fun huyDon(id: Int) = req("POST", "/api/orders/$id/cancel", JSONObject())
    suspend fun thongBao() = req("GET", "/api/notifications").getJSONArray("notifications")
    suspend fun daDoc(id: Int) = req("POST", "/api/notifications/$id/read", JSONObject())
    suspend fun hoTro() = req("GET", "/api/support").getJSONArray("tickets")
    suspend fun guiHoTro(subject: String, content: String) = req("POST", "/api/support", JSONObject().put("subject", subject).put("content", content))

    suspend fun dangNhap(email: String, pw: String) = req("POST", "/api/auth/login", JSONObject().put("email", email).put("password", pw))
    suspend fun dangKy(name: String, email: String, phone: String, pw: String) = req("POST", "/api/auth/register", JSONObject()
        .put("fullName", name).put("email", email).put("phone", phone).put("password", pw))
    suspend fun thongTin() = req("GET", "/api/me").getJSONObject("user")
    suspend fun capNhat(name: String, phone: String, address: String) = req("PUT", "/api/me", JSONObject()
        .put("fullName", name).put("phone", phone).put("address", address)).getJSONObject("user")
    suspend fun doiMatKhau(old: String, next: String) = req("PUT", "/api/me/password", JSONObject()
        .put("oldPassword", old).put("newPassword", next))
}
