package vn.edu.ute.week08.nhanvienapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StaffApiException(val status: Int, message: String) : Exception(message)
data class StaffWorkspace(val books: List<BookItem>, val orders: List<OnlineOrder>, val loans: List<ReturnLoanItem>, val customers: List<CustomerProfile>, val transactions: List<TransactionRecord>)

object NhanVienRepository {
    // Emulator: adb reverse tcp:5088 tcp:5088. Phone: replace with laptop IPv4.
    var baseUrl: String = "http://127.0.0.1:5088"
    private var token = ""
    val staffAccounts = mutableListOf<StaffAccount>() // only authenticated profile, no password
    private fun obj(vararg pairs: Pair<String, Any>): JSONObject = JSONObject().apply { pairs.forEach { put(it.first, it.second) } }
    private fun JSONObject.rows(key: String): List<JSONObject> = getJSONArray(key).let { a -> (0 until a.length()).map { a.getJSONObject(it) } }
    private fun JSONObject.str(key: String): String = if (isNull(key)) "" else optString(key)
    private suspend fun request(path: String, method: String = "GET", body: JSONObject? = null): JSONObject = withContext(Dispatchers.IO) {
        val conn = URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = method
            conn.connectTimeout = 10000
            conn.readTimeout = 20000
            conn.instanceFollowRedirects = false
            conn.setRequestProperty("Accept", "application/json")
            if (token.isNotEmpty()) conn.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val text = (if (code in 200..299) conn.inputStream else conn.errorStream)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val json = try { JSONObject(text) } catch (_: Exception) { throw StaffApiException(code, "API trả về dữ liệu không hợp lệ ($code)") }
            if (code !in 200..299 || !json.optBoolean("success")) throw StaffApiException(code, json.optString("message", "Lỗi API ($code)"))
            json
        } finally { conn.disconnect() }
    }
    fun logout() { token = ""; staffAccounts.clear() }
    suspend fun login(email: String, password: String): StaffAccount {
        logout()
        val response = request("/api/auth/login", "POST", obj("email" to email.trim(), "password" to password))
        val u = response.getJSONObject("user")
        if (u.getString("role") != "EMPLOYEE") throw StaffApiException(403, "Chỉ tài khoản nhân viên được đăng nhập")
        val account = StaffAccount(u.getString("userId"), "", u.str("fullName"), u.str("email"), u.str("phone"), "Thư viện Lá Sách")
        token = response.getString("token")
        staffAccounts.add(account)
        return account
    }
    suspend fun updateProfile(name: String, phone: String) {
        val u = request("/api/me", "PUT", obj("fullName" to name, "phone" to phone)).getJSONObject("user")
        staffAccounts.firstOrNull()?.apply { fullName = u.str("fullName"); this.phone = u.str("phone") }
    }
    suspend fun changePassword(old: String, new: String) {
        request("/api/me/password", "PUT", obj("oldPassword" to old, "newPassword" to new))
        logout()
    }
    // Legacy OTP screens are retained as source only and cannot reset real credentials.
    val currentOtp: String get() = ""
    fun findStaffByEmail(email: String): StaffAccount? = null
    fun updatePasswordByEmail(email: String, newPass: String): Boolean = false
    private fun date(s: String): String {
        if(s.isBlank()) return ""
        return try {
            val parser=SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss",Locale.US).apply { timeZone=java.util.TimeZone.getTimeZone("UTC") }
            val d=parser.parse(s.take(19)) ?: return s
            SimpleDateFormat("dd/MM/yyyy",Locale.US).apply { timeZone=java.util.TimeZone.getTimeZone("Asia/Ho_Chi_Minh") }.format(d)
        } catch (_: Exception) { s.take(10).split('-').let { if(it.size==3) "${it[2]}/${it[1]}/${it[0]}" else s } }
    }
    private fun book(b: JSONObject, historical: Boolean = false): BookItem = BookItem(
        b.getString("BookId"), b.str("Title"), b.str("Author"), b.str("ISBN").ifBlank { b.getString("BookId") },
        b.getLong(if(historical) "UnitDailyPrice" else "RentalPricePerDay"), b.getLong(if(historical) "UnitDeposit" else "DepositAmount"), b.optInt("AvailableQuantity"), "Chưa có vị trí kệ")
    suspend fun workspace(): StaffWorkspace {
        val j = request("/api/staff/workspace")
        val raw = j.rows("orders")
        val items = j.rows("items").groupBy { it.getString("OrderId") }
        val orders = raw.map { o ->
            val id=o.getString("OrderId")
            val books=items[id].orEmpty().flatMap { b -> List(b.getInt("Quantity")) { book(b,true) } }
            val status=when(o.getString("Status")) {
                "PENDING" -> OrderStatus.CHO_DUYET
                "APPROVED" -> OrderStatus.SAN_SANG
                "ACTIVE","OVERDUE" -> OrderStatus.DA_GIAO
                "RETURNED" -> OrderStatus.DA_TRA
                "CANCELLED" -> OrderStatus.DA_HUY
                else -> OrderStatus.DA_TU_CHOI
            }
            OnlineOrder(id,date(o.str("CreatedAt")),o.str("CustomerName"),o.str("CustomerPhone"),o.str("Address"),
                if(o.str("DueDate").isBlank()) "${o.getInt("RentalDays")} ngày kể từ giao sách" else "${date(o.str("StartDate"))} – ${date(o.str("DueDate"))}",
                o.getInt("RentalDays"),books,o.getLong("DepositTotal"),o.getLong("PaidAmount"),status,
                customerId=o.str("CustomerId"), payable=o.getLong("RentalTotal")+o.getLong("DepositTotal")-o.getLong("DiscountAmount"), discount=o.getLong("DiscountAmount"), orderSource=o.str("OrderSource"), createdBy=o.str("CreatedBy"), createdByName=o.str("CreatedByName"))
        }
        val loans=raw.filter { it.getString("Status") in listOf("ACTIVE","OVERDUE","RETURNED") }.map { o ->
            val id=o.getString("OrderId"); val bs=items[id].orEmpty()
            ReturnLoanItem(id,o.str("CustomerName"),o.str("CustomerPhone"),date(o.str("StartDate")),date(o.str("DueDate")),
                if(o.str("CompletedAt").isBlank()) SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) else date(o.str("CompletedAt")),
                o.optInt("OverdueDays"),bs.joinToString("; "){ "${it.str("Title")} × ${it.optInt("Quantity")}" },bs.joinToString("; "){ it.str("Author") },id,o.getLong("PaidDeposit"),o.getString("Status")=="RETURNED",o.str("CustomerId"))
        }
        val customers=j.rows("customers").map { c -> CustomerProfile(c.getString("UserId"),c.str("FullName"),if(c.optBoolean("IsActive")) "Hoạt động" else "Đã khóa",c.str("Phone"),c.str("Email"),c.optInt("ActiveBooks"),c.optInt("TotalHistory"),"",c.optBoolean("IsActive")) }
        val transactions=j.rows("payments").map { p ->
            val type=when(p.str("PaymentType")) { "RENT"->"Thuê"; "DEPOSIT"->"Cọc"; "FINE"->"Phạt"; "DEPOSIT_REFUND"->"Hoàn cọc"; else->"Thanh toán" }
            TransactionRecord("GD-${p.getString("PaymentId")} / Đơn ${p.getString("OrderId")}",date(p.str("PaidAt")),p.str("CustomerName"),p.optInt("BookCount"),"$type: ${formatVnd(p.getLong("Amount"))}",TxStatus.HOAN_TAT,p.str("PaymentType")=="FINE")
        }
        return StaffWorkspace(j.rows("books").map { book(it) },orders,loans,customers,transactions)
    }
    suspend fun approveOrder(id: String) { request("/api/staff/orders/$id/approve","POST",obj()) }
    suspend fun rejectOrder(id: String, reason: String) { request("/api/staff/orders/$id/reject","POST",obj("reason" to reason)) }
    suspend fun handover(id: String, due: Long) { request("/api/staff/orders/$id/handover-paid","POST",obj("confirmed" to true, "expectedDue" to due)) }
    suspend fun counter(renter: CounterRenter, ids: List<String>, days: Int, total: Long, method: String) {
        val payload = obj("customerType" to if(renter.isGuest) "GUEST" else "MEMBER", "bookIds" to JSONArray(ids),"rentalDays" to days,"expectedTotal" to total,"method" to method)
        if(renter.isGuest) { payload.put("guestName",renter.guestName); payload.put("guestPhone",renter.guestPhone) }
        else payload.put("customerId",renter.customerId)
        request("/api/staff/counter-orders","POST",payload)
    }
    suspend fun settleReturn(id: String, condition: Int, note: String, fine: Long, refund: Long) {
        request("/api/staff/orders/$id/settle-return","POST",obj("condition" to condition,"note" to note,"expectedFine" to fine,"expectedRefund" to refund))
    }
}
