package vn.edu.ute.week08.nhanvienapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object NhanVienRepository {
    // 10.0.2.2 is default host loopback IP when running Android Emulator to access local Node.js API (npm start)
    var baseUrl: String = "http://10.0.2.2:3000"

    val staffAccounts = mutableListOf(
        StaffAccount(
            staffId = "NV000001",
            password = "123456",
            fullName = "Ngọc Quý",
            email = "ngocquy.nv@lasach.vn",
            phone = "0912 888 999",
            branch = "Quầy 01 - Chi nhánh 1"
        ),
        StaffAccount(
            staffId = "NV000002",
            password = "123456",
            fullName = "Trần Văn Nam",
            email = "vannam.nv@lasach.vn",
            phone = "0905 123 456",
            branch = "Quầy 02 - Chi nhánh 1"
        ),
        StaffAccount(
            staffId = "NV000003",
            password = "123456",
            fullName = "Lê Thị Mai",
            email = "thimai.nv@lasach.vn",
            phone = "0935 789 012",
            branch = "Quầy 01 - Chi nhánh 2"
        )
    )

    fun validateLogin(staffId: String, password: String): StaffAccount? {
        val cleanId = staffId.trim()
        val account = staffAccounts.firstOrNull {
            it.staffId.equals(cleanId, ignoreCase = true) ||
                    (cleanId.startsWith("NV", ignoreCase = true) && it.staffId.endsWith(cleanId.takeLast(3)))
        }
        if (account != null && account.password == password.trim()) {
            return account
        }
        return null
    }

    var currentOtp: String = "123456"

    fun findStaffByEmail(email: String): StaffAccount? {
        return staffAccounts.firstOrNull { it.email.trim().equals(email.trim(), ignoreCase = true) }
    }

    fun updatePassword(staffId: String, newPass: String): Boolean {
        val account = staffAccounts.firstOrNull { it.staffId.equals(staffId.trim(), ignoreCase = true) }
        if (account != null) {
            account.password = newPass.trim()
            return true
        }
        return false
    }

    fun updatePasswordByEmail(email: String, newPass: String): Boolean {
        val account = findStaffByEmail(email)
        if (account != null) {
            account.password = newPass.trim()
            return true
        }
        return false
    }

    suspend fun getBooks(): List<BookItem> = withContext(Dispatchers.IO) {
        try {
            val jsonText = httpGet("$baseUrl/api/books") ?: return@withContext SampleNhanVienData.books
            val jsonArray = JSONArray(jsonText)
            val list = mutableListOf<BookItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    BookItem(
                        id = obj.optString("id", "B${i + 1}"),
                        title = obj.optString("title", obj.optString("Title", "Sách")),
                        author = obj.optString("author", obj.optString("Author", "Tác giả")),
                        code = obj.optString("code", obj.optString("Code", "BOOK-00$i")),
                        pricePerDay = obj.optLong("pricePerDay", obj.optLong("PricePerDay", 2000L)),
                        depositAmount = obj.optLong("depositAmount", obj.optLong("DepositAmount", 100000L)),
                        stockCount = obj.optInt("stockCount", obj.optInt("StockCount", 3)),
                        shelfLocation = obj.optString("shelfLocation", obj.optString("ShelfLocation", "Kệ A1"))
                    )
                )
            }
            if (list.isNotEmpty()) list else SampleNhanVienData.books
        } catch (e: Exception) {
            SampleNhanVienData.books
        }
    }

    suspend fun getOnlineOrders(): List<OnlineOrder> = withContext(Dispatchers.IO) {
        try {
            val jsonText = httpGet("$baseUrl/api/orders") ?: return@withContext SampleNhanVienData.initialOnlineOrders
            val jsonArray = JSONArray(jsonText)
            val list = mutableListOf<OnlineOrder>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val statusStr = obj.optString("status", "CHO_DUYET")
                val status = when (statusStr.uppercase()) {
                    "SAN_SANG", "SANSANG" -> OrderStatus.SAN_SANG
                    "DA_TU_CHOI", "DATUCHOI" -> OrderStatus.DA_TU_CHOI
                    else -> OrderStatus.CHO_DUYET
                }
                list.add(
                    OnlineOrder(
                        id = obj.optString("id", "#ON-102$i"),
                        createdAt = obj.optString("createdAt", "08:52 · 10/10/2026"),
                        customerName = obj.optString("customerName", "Trần Thu Hà"),
                        customerPhone = obj.optString("customerPhone", "0918 234 567"),
                        address = obj.optString("address", "24 Nguyễn Du, Q.1"),
                        rentalPeriod = obj.optString("rentalPeriod", "11–18/10/2026"),
                        days = obj.optInt("days", 7),
                        books = SampleNhanVienData.books.take(2),
                        depositCollected = obj.optLong("depositCollected", 200000L),
                        paidAmount = obj.optLong("paidAmount", 228000L),
                        status = status,
                        rejectReason = obj.optString("rejectReason", "")
                    )
                )
            }
            if (list.isNotEmpty()) list else SampleNhanVienData.initialOnlineOrders
        } catch (e: Exception) {
            SampleNhanVienData.initialOnlineOrders
        }
    }

    suspend fun getReturnLoans(): List<ReturnLoanItem> = withContext(Dispatchers.IO) {
        try {
            val jsonText = httpGet("$baseUrl/api/return-loans") ?: return@withContext SampleNhanVienData.initialReturnLoans
            val jsonArray = JSONArray(jsonText)
            val list = mutableListOf<ReturnLoanItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    ReturnLoanItem(
                        loanCode = obj.optString("loanCode", "#MT-093$i"),
                        customerName = obj.optString("customerName", "Lê Hoàng Nam"),
                        customerPhone = obj.optString("customerPhone", "0987 654 321"),
                        borrowDate = obj.optString("borrowDate", "30/09/2026"),
                        dueDate = obj.optString("dueDate", "07/10/2026"),
                        returnDate = obj.optString("returnDate", "10/10/2026"),
                        overdueDays = obj.optInt("overdueDays", 3),
                        bookTitle = obj.optString("bookTitle", "Nhà giả kim"),
                        bookAuthor = obj.optString("bookAuthor", "Paulo Coelho"),
                        bookCode = obj.optString("bookCode", "NGK-018"),
                        depositCollected = obj.optLong("depositCollected", 100000L),
                        isReturned = obj.optBoolean("isReturned", false)
                    )
                )
            }
            if (list.isNotEmpty()) list else SampleNhanVienData.initialReturnLoans
        } catch (e: Exception) {
            SampleNhanVienData.initialReturnLoans
        }
    }

    suspend fun getCustomers(): List<CustomerProfile> = withContext(Dispatchers.IO) {
        try {
            val jsonText = httpGet("$baseUrl/api/customers") ?: return@withContext SampleNhanVienData.customers
            val jsonArray = JSONArray(jsonText)
            val list = mutableListOf<CustomerProfile>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    CustomerProfile(
                        id = obj.optString("id", "KH008$i"),
                        name = obj.optString("name", "Nguyễn Văn An"),
                        badge = obj.optString("badge", "Thẻ VIP"),
                        phone = obj.optString("phone", "0987 654 321"),
                        email = obj.optString("email", "nguyenvanan@gmail.com"),
                        activeBooks = obj.optInt("activeBooks", 2),
                        totalHistory = obj.optInt("totalHistory", 15),
                        reputation = obj.optString("reputation", "Uy tín 100%")
                    )
                )
            }
            if (list.isNotEmpty()) list else SampleNhanVienData.customers
        } catch (e: Exception) {
            SampleNhanVienData.customers
        }
    }

    suspend fun getTransactions(): List<TransactionRecord> = withContext(Dispatchers.IO) {
        try {
            val jsonText = httpGet("$baseUrl/api/transactions") ?: return@withContext SampleNhanVienData.initialTransactions
            val jsonArray = JSONArray(jsonText)
            val list = mutableListOf<TransactionRecord>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val statusStr = obj.optString("status", "CHO_GIAO")
                val status = when (statusStr.uppercase()) {
                    "DANG_THUE", "DANGTHUE" -> TxStatus.DANG_THUE
                    "HOAN_TAT", "HOANTAT" -> TxStatus.HOAN_TAT
                    "QUA_HAN", "QUAHAN" -> TxStatus.QUA_HAN
                    else -> TxStatus.CHO_GIAO
                }
                list.add(
                    TransactionRecord(
                        code = obj.optString("code", "#TH-20261102-08$i"),
                        timeText = obj.optString("timeText", "02/11/2026 · 09:30"),
                        customerName = obj.optString("customerName", "Nguyễn Văn An"),
                        bookCount = obj.optInt("bookCount", 2),
                        amountText = obj.optString("amountText", "265.000 đ"),
                        status = status,
                        isPenalty = obj.optBoolean("isPenalty", false)
                    )
                )
            }
            if (list.isNotEmpty()) list else SampleNhanVienData.initialTransactions
        } catch (e: Exception) {
            SampleNhanVienData.initialTransactions
        }
    }

    suspend fun approveOrder(orderId: String): Boolean = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply { put("orderId", orderId) }
        val res = httpPost("$baseUrl/api/orders/approve", payload.toString())
        res != null
    }

    suspend fun rejectOrder(orderId: String, reason: String): Boolean = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply {
            put("orderId", orderId)
            put("reason", reason)
        }
        val res = httpPost("$baseUrl/api/orders/reject", payload.toString())
        res != null
    }

    private fun httpGet(urlStr: String): String? {
        return try {
            val url = URL(urlStr)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 1500
                readTimeout = 1500
            }
            if (conn.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val sb = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    sb.append(line)
                }
                reader.close()
                sb.toString()
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun httpPost(urlStr: String, jsonBody: String): String? {
        return try {
            val url = URL(urlStr)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 1500
                readTimeout = 1500
            }
            conn.outputStream.use { os ->
                os.write(jsonBody.toByteArray(Charsets.UTF_8))
            }
            if (conn.responseCode in 200..299) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val sb = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    sb.append(line)
                }
                reader.close()
                sb.toString()
            } else null
        } catch (e: Exception) {
            null
        }
    }
}
