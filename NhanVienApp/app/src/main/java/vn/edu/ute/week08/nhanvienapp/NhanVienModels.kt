package vn.edu.ute.week08.nhanvienapp

import java.text.NumberFormat
import java.text.Normalizer
import java.util.Locale

enum class NhanVienRoute {
    LOGIN,
    FORGOT_PASSWORD,
    OTP_VERIFY,
    RESET_PASSWORD,
    MAIN
}

enum class NhanVienTab {
    HOME,
    RENT_AT_COUNTER,
    ONLINE_ORDERS,
    RETURN_FINE
}

enum class NhanVienSubScreen {
    NONE,
    CUSTOMER_LOOKUP,
    ORDER_DETAIL,
    CONFIRM_HANDOVER,
    CONFIRM_PAYMENT,
    TRANSACTION_HISTORY,
    STAFF_PROFILE
}

enum class OrderStatus(val label: String) {
    CHO_DUYET("Chờ duyệt"),
    SAN_SANG("Sẵn sàng"),
    DA_GIAO("Đang thuê"),
    DA_TU_CHOI("Đã từ chối"), DA_TRA("Đã trả"), DA_HUY("Đã hủy")
}

enum class TxStatus(val label: String) {
    CHO_GIAO("Chờ giao sách"),
    DANG_THUE("Đang thuê"),
    HOAN_TAT("Đã hoàn tất"),
    QUA_HAN("Quá hạn"), DA_HUY("Đã hủy/từ chối")
}

data class BookItem(
    val id: String,
    val title: String,
    val author: String,
    val code: String,
    val pricePerDay: Long,
    val depositAmount: Long,
    val stockCount: Int,
    val shelfLocation: String
)

data class OnlineOrder(
    val id: String,
    val createdAt: String,
    val customerName: String,
    val customerPhone: String,
    val address: String,
    val rentalPeriod: String,
    val days: Int,
    val books: List<BookItem>,
    val depositCollected: Long,
    val paidAmount: Long,
    val status: OrderStatus,
    val rejectReason: String = "",
    val customerId: String = "",
    val payable: Long = paidAmount,
    val discount: Long = 0,
    val orderSource: String = "",
    val createdBy: String = "",
    val createdByName: String = ""
) {
    val rentalFee: Long
        get() = books.sumOf { it.pricePerDay } * days
}

data class ReturnLoanItem(
    val loanCode: String,
    val customerName: String,
    val customerPhone: String,
    val borrowDate: String,
    val dueDate: String,
    val returnDate: String,
    val overdueDays: Int,
    val bookTitle: String,
    val bookAuthor: String,
    val bookCode: String,
    val depositCollected: Long,
    val isReturned: Boolean = false,
    val customerId: String = ""
)

data class CounterRenter(val customerId: String? = null, val guestName: String = "", val guestPhone: String = "") {
    val isGuest: Boolean get() = customerId == null
}

data class CustomerProfile(
    val id: String,
    val name: String,
    val badge: String,
    val phone: String,
    val email: String,
    val activeBooks: Int,
    val totalHistory: Int,
    val reputation: String,
    val active: Boolean = true
)

data class TransactionRecord(
    val code: String,
    val timeText: String,
    val customerName: String,
    val bookCount: Int,
    val amountText: String,
    val status: TxStatus,
    val isPenalty: Boolean = false
)

data class StaffAccount(
    val staffId: String,
    var password: String,
    var fullName: String,
    var email: String,
    var phone: String,
    val branch: String
)

fun String.removeAccents(): String {
    val unaccented = Normalizer.normalize(this, Normalizer.Form.NFD)
    return Regex("\\p{InCombiningDiacriticalMarks}+")
        .replace(unaccented, "")
        .replace('đ', 'd')
        .replace('Đ', 'D')
}

fun formatVnd(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
    return "${formatter.format(amount)} đ"
}

fun calculateFineAndRefund(
    depositCollected: Long,
    isLate: Boolean,
    lateDays: Int,
    conditionIndex: Int // 0: Nguyên vẹn, 1: Hỏng hóc, 2: Mất trang
): Triple<Long, Long, Long> {
    val lateFee = if (isLate) lateDays.coerceAtLeast(0) * 5_000L else 0L
    val conditionFee = when (conditionIndex) {
        1 -> 15_000L
        2 -> 20_000L
        else -> 0L
    }
    val totalFine = lateFee + conditionFee
    val refund = (depositCollected - totalFine).coerceAtLeast(0L)
    return Triple(totalFine, refund, lateFee)
}

object SampleNhanVienData {
    val branches = listOf(
        "Chi nhánh 1: 120 Hai Bà Trưng, Q.1",
        "Chi nhánh 2: 97 Cao Thắng, Q. Hải Châu",
        "Chi nhánh 3: 45 Lê Lợi, Tam Kỳ"
    )

    // Matching exact 10 books from 02_Du_Lieu_Mau.sql
    val books = listOf(
        BookItem(
            id = "1",
            title = "Nhà giả kim",
            author = "Paulo Coelho",
            code = "NGK-018",
            pricePerDay = 10_000L,
            depositAmount = 100_000L,
            stockCount = 12,
            shelfLocation = "Kệ B1 · Ô 05"
        ),
        BookItem(
            id = "2",
            title = "Đắc nhân tâm",
            author = "Dale Carnegie",
            code = "BK-DNT-0921",
            pricePerDay = 12_000L,
            depositAmount = 100_000L,
            stockCount = 10,
            shelfLocation = "Kệ A1 · Ô 08"
        ),
        BookItem(
            id = "3",
            title = "Dế mèn phiêu lưu ký",
            author = "Tô Hoài",
            code = "NGK-001",
            pricePerDay = 8_000L,
            depositAmount = 80_000L,
            stockCount = 15,
            shelfLocation = "Kệ A2 · Ô 03"
        ),
        BookItem(
            id = "4",
            title = "Cây cam ngọt của tôi",
            author = "José Mauro de Vasconcelos",
            code = "CC-004",
            pricePerDay = 15_000L,
            depositAmount = 100_000L,
            stockCount = 8,
            shelfLocation = "Kệ C1 · Ô 02"
        ),
        BookItem(
            id = "5",
            title = "Atomic Habits",
            author = "James Clear",
            code = "AH-005",
            pricePerDay = 15_000L,
            depositAmount = 150_000L,
            stockCount = 10,
            shelfLocation = "Kệ B2 · Ô 01"
        ),
        BookItem(
            id = "6",
            title = "Không gia đình",
            author = "Hector Malot",
            code = "KGD-006",
            pricePerDay = 12_000L,
            depositAmount = 100_000L,
            stockCount = 7,
            shelfLocation = "Kệ A3 · Ô 04"
        ),
        BookItem(
            id = "7",
            title = "Sapiens: Lược sử loài người",
            author = "Yuval Noah Harari",
            code = "SP-007",
            pricePerDay = 16_000L,
            depositAmount = 150_000L,
            stockCount = 9,
            shelfLocation = "Kệ C2 · Ô 03"
        ),
        BookItem(
            id = "8",
            title = "Tuổi trẻ đáng giá bao nhiêu?",
            author = "Rosie Nguyễn",
            code = "TT-008",
            pricePerDay = 10_000L,
            depositAmount = 100_000L,
            stockCount = 11,
            shelfLocation = "Kệ B3 · Ô 06"
        ),
        BookItem(
            id = "9",
            title = "Tư duy nhanh và chậm",
            author = "Daniel Kahneman",
            code = "TD-009",
            pricePerDay = 18_000L,
            depositAmount = 180_000L,
            stockCount = 6,
            shelfLocation = "Kệ C3 · Ô 01"
        ),
        BookItem(
            id = "10",
            title = "Đi tìm lẽ sống",
            author = "Viktor E. Frankl",
            code = "LS-010",
            pricePerDay = 13_000L,
            depositAmount = 100_000L,
            stockCount = 8,
            shelfLocation = "Kệ A1 · Ô 02"
        )
    )

    val initialOnlineOrders = listOf(
        OnlineOrder(
            id = "#ON-1028",
            createdAt = "08:52 · 10/10/2026",
            customerName = "Trần Thu Hà",
            customerPhone = "0918 234 567",
            address = "24 Nguyễn Du, phường Bến Thành, TP. Hồ Chí Minh",
            rentalPeriod = "11–18/10/2026",
            days = 7,
            books = listOf(books[0], books[2]),
            depositCollected = 180_000L,
            paidAmount = 306_000L,
            status = OrderStatus.CHO_DUYET
        ),
        OnlineOrder(
            id = "#ON-1029",
            createdAt = "09:10 · 10/10/2026",
            customerName = "Nguyễn Đức Minh",
            customerPhone = "0905 112 334",
            address = "18 Phan Châu Trinh, Đà Nẵng",
            rentalPeriod = "12–17/10/2026",
            days = 5,
            books = listOf(books[1]),
            depositCollected = 100_000L,
            paidAmount = 160_000L,
            status = OrderStatus.CHO_DUYET
        ),
        OnlineOrder(
            id = "#TH-20261102-088",
            createdAt = "09:30 · 02/11/2026",
            customerName = "Nguyễn Văn An",
            customerPhone = "0987 654 321",
            address = "Điểm nhận: Quầy Chi Nhánh 1 (Quận 1)",
            rentalPeriod = "02–09/11/2026",
            days = 7,
            books = listOf(books[1], books[0]),
            depositCollected = 200_000L,
            paidAmount = 354_000L,
            status = OrderStatus.SAN_SANG
        )
    )

    val initialReturnLoans = listOf(
        ReturnLoanItem(
            loanCode = "#MT-0930",
            customerName = "Lê Hoàng Nam",
            customerPhone = "0987 654 321",
            borrowDate = "30/09/2026",
            dueDate = "07/10/2026",
            returnDate = "10/10/2026",
            overdueDays = 3,
            bookTitle = "Nhà giả kim",
            bookAuthor = "Paulo Coelho",
            bookCode = "NGK-018",
            depositCollected = 100_000L
        ),
        ReturnLoanItem(
            loanCode = "#MT-1003",
            customerName = "Phạm Ngọc Mai",
            customerPhone = "0935 778 899",
            borrowDate = "03/10/2026",
            dueDate = "10/10/2026",
            returnDate = "10/10/2026",
            overdueDays = 0,
            bookTitle = "Đắc nhân tâm",
            bookAuthor = "Dale Carnegie",
            bookCode = "BK-DNT-0921",
            depositCollected = 100_000L
        ),
        ReturnLoanItem(
            loanCode = "#MT-1012",
            customerName = "Trần Thị Mai",
            customerPhone = "0912 345 678",
            borrowDate = "01/10/2026",
            dueDate = "08/10/2026",
            returnDate = "10/10/2026",
            overdueDays = 2,
            bookTitle = "Cây cam ngọt của tôi",
            bookAuthor = "José Mauro de Vasconcelos",
            bookCode = "CC-004",
            depositCollected = 100_000L
        )
    )

    val customers = listOf(
        CustomerProfile(
            id = "KH000001",
            name = "Nguyễn Văn An",
            badge = "Thẻ VIP",
            phone = "0987 654 321",
            email = "nguyenvanan@gmail.com",
            activeBooks = 2,
            totalHistory = 15,
            reputation = "Uy tín 100%"
        ),
        CustomerProfile(
            id = "KH000002",
            name = "Trần Thị Mai",
            badge = "Sinh viên",
            phone = "0912 345 678",
            email = "maitran@gmail.com",
            activeBooks = 0,
            totalHistory = 4,
            reputation = "Uy tín 98%"
        ),
        CustomerProfile(
            id = "KH000003",
            name = "Lê Hoàng Nam",
            badge = "Thẻ VIP",
            phone = "0903 456 789",
            email = "hoangnam.le@gmail.com",
            activeBooks = 1,
            totalHistory = 8,
            reputation = "Uy tín 95%"
        ),
        CustomerProfile(
            id = "KH000004",
            name = "Phạm Ngọc Mai",
            badge = "Sinh viên",
            phone = "0935 778 899",
            email = "ngocmai.pham@gmail.com",
            activeBooks = 1,
            totalHistory = 22,
            reputation = "Uy tín 100%"
        )
    )

    val initialTransactions = listOf(
        TransactionRecord(
            code = "#TH-20261102-088",
            timeText = "02/11/2026 · 09:30",
            customerName = "Nguyễn Văn An",
            bookCount = 2,
            amountText = "354.000 đ",
            status = TxStatus.CHO_GIAO
        ),
        TransactionRecord(
            code = "#TH-20261028-045",
            timeText = "28/10/2026 · 15:45",
            customerName = "Lê Hoàng Nam",
            bookCount = 1,
            amountText = "170.000 đ",
            status = TxStatus.DANG_THUE
        ),
        TransactionRecord(
            code = "#TH-20261025-019",
            timeText = "25/10/2026 · 11:20",
            customerName = "Phạm Thu Hằng",
            bookCount = 3,
            amountText = "480.000 đ",
            status = TxStatus.HOAN_TAT
        ),
        TransactionRecord(
            code = "#TH-20261020-008",
            timeText = "20/10/2026 · 14:10",
            customerName = "Vũ Minh Đức",
            bookCount = 1,
            amountText = "Phạt: 35.000 đ",
            status = TxStatus.QUA_HAN,
            isPenalty = true
        )
    )
}
