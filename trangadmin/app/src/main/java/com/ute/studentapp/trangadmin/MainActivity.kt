package com.ute.studentapp.trangadmin

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

private data class BookRow(
    val id: Int, var title: String, var author: String, var categoryId: Int,
    var dailyPrice: Int, var deposit: Int, var total: Int, var available: Int
)
private data class PersonRow(
    val id: String, var name: String, var email: String, var phone: String,
    var detail: String, val role: String
)

class MainActivity : AppCompatActivity() {
    private val green = Color.rgb(27, 73, 55)
    private val greenLight = Color.rgb(232, 242, 234)
    private val cream = Color.rgb(250, 248, 239)
    private val ink = Color.rgb(34, 45, 39)
    private val muted = Color.rgb(112, 122, 115)
    private val line = Color.rgb(227, 231, 225)
    private val orange = Color.rgb(194, 132, 53)
    private val api by lazy { AdminApiClient(this) }
    private lateinit var root: LinearLayout
    private var demoMode = true
    private var currentTab = "Tổng quan"
    private var nextBookId = 11
    private var nextEmployeeId = 1
    private var nextCustomerId = 1
    private val categories = listOf(
        1 to "Tiểu thuyết", 2 to "Kỹ năng sống", 3 to "Văn học Việt Nam",
        4 to "Văn học nước ngoài", 5 to "Khoa học", 6 to "Lịch sử",
        7 to "Tâm lý học", 8 to "Phát triển bản thân"
    )
    private val books = mutableListOf(
        BookRow(1, "Nhà giả kim", "Paulo Coelho", 1, 10000, 100000, 12, 12),
        BookRow(2, "Đắc nhân tâm", "Dale Carnegie", 2, 12000, 100000, 10, 10),
        BookRow(3, "Dế mèn phiêu lưu ký", "Tô Hoài", 3, 8000, 80000, 15, 15),
        BookRow(4, "Cây cam ngọt của tôi", "José Mauro de Vasconcelos", 1, 15000, 100000, 8, 8),
        BookRow(5, "Atomic Habits", "James Clear", 8, 15000, 150000, 10, 10),
        BookRow(6, "Không gia đình", "Hector Malot", 4, 12000, 100000, 7, 7),
        BookRow(7, "Sapiens: Lược sử loài người", "Yuval Noah Harari", 6, 16000, 150000, 9, 9),
        BookRow(8, "Tuổi trẻ đáng giá bao nhiêu?", "Rosie Nguyễn", 8, 10000, 100000, 11, 11),
        BookRow(9, "Tư duy nhanh và chậm", "Daniel Kahneman", 7, 18000, 180000, 6, 6),
        BookRow(10, "Đi tìm lẽ sống", "Viktor E. Frankl", 8, 13000, 100000, 8, 8)
    )
    private val employees = mutableListOf<PersonRow>()
    private val customers = mutableListOf<PersonRow>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = cream
        window.navigationBarColor = Color.WHITE
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cream)
        }
        setContentView(root)
        showLogin()
    }

    private fun showLogin() {
        root.removeAllViews()
        root.gravity = Gravity.CENTER
        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(26))
        }
        val logo = TextView(this).apply {
            text = "Lá Sách"
            textSize = 32f
            setTextColor(green)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        page.addView(logo, matchWrap())
        page.addView(label("CỔNG QUẢN TRỊ", 12f, orange, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(4))
        }, matchWrap())
        page.addView(label("Chào mừng trở lại", 25f, ink, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(8))
        }, matchWrap())
        page.addView(label("Đăng nhập tài khoản quản trị thư viện", 14f, muted).apply {
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(24))
        }, matchWrap())

        val email = input("Email quản trị", "admin@lasach.vn", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        val password = input("Mật khẩu", "Nhập mật khẩu", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        page.addView(email, matchWrap())
        page.addView(space(12), matchWrap())
        page.addView(password, matchWrap())
        val error = label("", 13f, Color.rgb(176, 61, 54)).apply { setPadding(0, dp(8), 0, 0) }
        page.addView(error, matchWrap())

        val signIn = button("Đăng nhập", green)
        signIn.setOnClickListener {
            val e = email.text.toString().trim()
            val p = password.text.toString()
            if (e.isBlank() || p.isBlank()) {
                error.text = "Vui lòng nhập email và mật khẩu."
                return@setOnClickListener
            }
            signIn.isEnabled = false
            signIn.text = "Đang kết nối…"
            api.login(e, p) { result -> runOnUiThread {
                signIn.isEnabled = true
                signIn.text = "Đăng nhập"
                if (result.ok) {
                    demoMode = false
                    currentTab = "Tổng quan"
                    showAdmin()
                } else error.text = result.message
            } }
        }
        page.addView(signIn, matchWrap())
        val demo = textButton("Xem giao diện demo", green)
        demo.setOnClickListener {
            demoMode = true
            currentTab = "Tổng quan"
            showAdmin()
        }
        page.addView(demo, matchWrap())
        page.addView(label("API: ${getString(R.string.api_base_url)}", 11f, muted).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        }, matchWrap())
        scroll.addView(page)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
    }

    private fun showAdmin() {
        root.removeAllViews()
        root.gravity = Gravity.TOP
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(10))
            setBackgroundColor(Color.WHITE)
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(label("Lá Sách", 20f, green, true), matchWrap())
        brand.addView(label("QUẢN TRỊ THƯ VIỆN", 9f, muted, true), matchWrap())
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        val account = TextView(this).apply {
            text = if (demoMode) "DEMO" else "ADMIN"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
            setPadding(dp(11), dp(7), dp(11), dp(7))
            background = pill(greenLight)
        }
        top.addView(account)
        val logout = textButton("Thoát", muted)
        logout.setOnClickListener { showLogin() }
        top.addView(logout)
        root.addView(top, matchWrap())

        root.addView(label(
            if (demoMode) "  Dữ liệu demo • thay đổi chỉ lưu trong phiên hiện tại"
            else "  Đã xác thực API • CRUD đang dùng dữ liệu trong bộ nhớ; cần backend để lưu SQL",
            11f, orange
        ).apply {
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.rgb(255, 246, 226))
        }, matchWrap())

        val content = ScrollView(this)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(24))
        }
        content.addView(body)
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        when (currentTab) {
            "Tổng quan" -> dashboard(body)
            "Sách" -> booksPage(body)
            "Nhân viên" -> peoplePage(body, employees, true)
            "Khách hàng" -> peoplePage(body, customers, false)
            else -> reportsPage(body)
        }
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(5), dp(5), dp(5))
            setBackgroundColor(Color.WHITE)
        }
        val destinations = listOf(
            Triple("Tổng quan", R.drawable.ic_dashboard, "Tổng quan"),
            Triple("Sách", R.drawable.ic_book, "Sách"),
            Triple("Nhân viên", R.drawable.ic_groups, "Nhân viên"),
            Triple("Khách hàng", R.drawable.ic_person, "Khách hàng"),
            Triple("Báo cáo", R.drawable.ic_chart, "Báo cáo")
        )
        destinations.forEach { (name, iconRes, description) ->
            val selected = name == currentTab
            val color = if (selected) green else muted
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(2), dp(5), dp(2), dp(4))
                background = rounded(if (selected) greenLight else Color.TRANSPARENT, dp(11))
                isClickable = true
                isFocusable = true
                contentDescription = description
                setOnClickListener { currentTab = name; showAdmin() }
            }
            val icon = ImageView(this).apply {
                setImageResource(iconRes)
                setColorFilter(color)
                contentDescription = null
                layoutParams = LinearLayout.LayoutParams(dp(21), dp(21))
            }
            val caption = label(name, 10f, color, selected).apply {
                gravity = Gravity.CENTER
                maxLines = 1
                includeFontPadding = false
            }
            item.addView(icon)
            item.addView(caption, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(3) })
            nav.addView(item, LinearLayout.LayoutParams(0, dp(54), 1f))
        }
        root.addView(nav, LinearLayout.LayoutParams(-1, dp(64)))
    }

    private fun dashboard(parent: LinearLayout) {
        title(parent, "Tổng quan", "Chào mừng đến với trang quản trị Lá Sách")
        val stats = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        stats.addView(statPair("Đầu sách", books.size.toString(), "Đang kinh doanh", "Nhân viên", employees.size.toString(), "Hồ sơ nhân viên"), matchWrap())
        stats.addView(space(10), matchWrap())
        stats.addView(statPair("Khách hàng", customers.size.toString(), "Tài khoản khách", "Doanh thu tháng", money(0), "Chưa có dữ liệu thanh toán"), matchWrap())
        parent.addView(stats, matchWrap())
        parent.addView(space(20), matchWrap())
        sectionHeading(parent, "Truy cập nhanh", "")
        actionCard(parent, "Quản lý sách", "Danh mục, giá thuê và số lượng tồn", "Mở danh sách") { currentTab = "Sách"; showAdmin() }
        actionCard(parent, "Quản lý nhân sự", "Tài khoản và thông tin nhân viên", "Mở danh sách") { currentTab = "Nhân viên"; showAdmin() }
        actionCard(parent, "Báo cáo doanh thu", "Theo dõi khoản thanh toán thành công", "Xem báo cáo") { currentTab = "Báo cáo"; showAdmin() }
        parent.addView(space(8), matchWrap())
        parent.addView(label("Dữ liệu mẫu hiện có 10 đầu sách, 8 danh mục và 2 mã giảm giá. Chưa có giao dịch, nhân viên hoặc khách hàng mẫu.", 13f, muted).apply {
            setPadding(dp(14)); background = rounded(Color.WHITE, dp(14))
        }, matchWrap())
    }

    private fun booksPage(parent: LinearLayout) {
        title(parent, "Quản lý sách", "${books.size} đầu sách trong danh mục")
        val add = button("＋  Thêm sách", green)
        add.setOnClickListener { bookDialog(null) }
        parent.addView(add, matchWrap())
        val search = input("Tìm theo tên sách hoặc tác giả", "", InputType.TYPE_CLASS_TEXT)
        search.setSingleLine(true)
        parent.addView(search, matchWrap())
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        parent.addView(list, matchWrap())
        fun update(query: String) {
            list.removeAllViews()
            val q = query.trim().lowercase(Locale("vi", "VN"))
            books.filter { it.title.lowercase(Locale("vi", "VN")).contains(q) || it.author.lowercase(Locale("vi", "VN")).contains(q) }
                .forEach { book ->
                    val card = card()
                    card.addView(label("${book.title}", 17f, ink, true), matchWrap())
                    card.addView(label("${book.author}  •  ${categoryName(book.categoryId)}", 13f, muted).apply { setPadding(0, dp(5), 0, dp(8)) }, matchWrap())
                    card.addView(label("${money(book.dailyPrice)} / ngày     Cọc ${money(book.deposit)}", 13f, green, true), matchWrap())
                    card.addView(label("Còn ${book.available}/${book.total} cuốn", 12f, muted).apply { setPadding(0, dp(5), 0, dp(9)) }, matchWrap())
                    card.addView(buttonRow("Sửa", "Xóa", { bookDialog(book) }) {
                        confirmDelete("Xóa sách ${book.title}?") { books.remove(book); showAdmin() }
                    }, matchWrap())
                    list.addView(card, matchWrap())
                }
            if (list.childCount == 0) list.addView(emptyState("Không tìm thấy sách phù hợp."), matchWrap())
        }
        search.addTextChangedListener(watcher { update(it) })
        update("")
    }

    private fun peoplePage(parent: LinearLayout, data: MutableList<PersonRow>, isEmployee: Boolean) {
        val titleText = if (isEmployee) "Quản lý nhân viên" else "Quản lý khách hàng"
        title(parent, titleText, "${data.size} tài khoản")
        val add = button(if (isEmployee) "＋  Thêm nhân viên" else "＋  Thêm khách hàng", green)
        add.setOnClickListener { personDialog(data, isEmployee, null) }
        parent.addView(add, matchWrap())
        val search = input("Tìm theo tên, email hoặc mã", "", InputType.TYPE_CLASS_TEXT).apply { setSingleLine(true) }
        parent.addView(search, matchWrap())
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        parent.addView(list, matchWrap())
        fun update(query: String) {
            list.removeAllViews()
            val q = query.trim().lowercase(Locale.ROOT)
            data.filter { it.name.lowercase(Locale.ROOT).contains(q) || it.email.lowercase(Locale.ROOT).contains(q) || it.id.lowercase(Locale.ROOT).contains(q) }
                .forEach { person ->
                    val card = card()
                    card.addView(label(person.name, 17f, ink, true), matchWrap())
                    card.addView(label("${person.id}  •  ${if (isEmployee) person.detail else "Khách hàng"}", 12f, orange, true).apply { setPadding(0, dp(5), 0, dp(3)) }, matchWrap())
                    card.addView(label(person.email, 13f, muted), matchWrap())
                    if (person.phone.isNotBlank()) card.addView(label("Điện thoại: ${person.phone}", 12f, muted).apply { setPadding(0, dp(3), 0, dp(8)) }, matchWrap())
                    card.addView(buttonRow("Sửa", "Xóa", { personDialog(data, isEmployee, person) }) {
                        confirmDelete("Xóa tài khoản ${person.name}?") { data.remove(person); showAdmin() }
                    }, matchWrap())
                    list.addView(card, matchWrap())
                }
            if (list.childCount == 0) list.addView(emptyState(if (q.isEmpty()) "Chưa có dữ liệu. Thêm tài khoản để bắt đầu." else "Không tìm thấy tài khoản."), matchWrap())
        }
        search.addTextChangedListener(watcher { update(it) })
        update("")
    }

    private fun reportsPage(parent: LinearLayout) {
        title(parent, "Báo cáo doanh thu", "Thống kê theo các khoản thanh toán đã ghi nhận")
        val period = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Tháng này", "Tháng trước", "Năm nay"))
            background = rounded(Color.WHITE, dp(12))
        }
        parent.addView(period, LinearLayout.LayoutParams(-1, dp(48)).apply { bottomMargin = dp(12) })
        val revenueCard = card()
        revenueCard.addView(label("DOANH THU ĐÃ THU", 11f, muted, true), matchWrap())
        revenueCard.addView(label(money(0), 30f, green, true).apply { setPadding(0, dp(5), 0, dp(4)) }, matchWrap())
        revenueCard.addView(label("0 khoản thanh toán thành công", 13f, muted), matchWrap())
        parent.addView(revenueCard, matchWrap())
        parent.addView(space(12), matchWrap())
        sectionHeading(parent, "Nguồn dữ liệu", "SQL: Payments và RentalOrders")
        parent.addView(label("Do file SQL chỉ tạo cấu trúc và dữ liệu mẫu sách, chưa có đơn thuê hoặc thanh toán, doanh thu hiện hiển thị 0 ₫. Khi API được kết nối, báo cáo cần cộng Payments.Amount có Status = PAID theo PaidAt.", 14f, muted).apply {
            setPadding(dp(15)); background = rounded(Color.WHITE, dp(14))
        }, matchWrap())
    }

    private fun bookDialog(item: BookRow?) {
        val form = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(4), dp(20), 0) }
        val title = input("Tên sách", item?.title.orEmpty(), InputType.TYPE_CLASS_TEXT)
        val author = input("Tác giả", item?.author.orEmpty(), InputType.TYPE_CLASS_TEXT)
        val category = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, categories.map { "${it.first}. ${it.second}" })
            setSelection(categories.indexOfFirst { it.first == item?.categoryId }.coerceAtLeast(0))
        }
        val price = input("Giá thuê mỗi ngày (đồng)", item?.dailyPrice?.toString().orEmpty(), InputType.TYPE_CLASS_NUMBER)
        val deposit = input("Tiền cọc (đồng)", item?.deposit?.toString().orEmpty(), InputType.TYPE_CLASS_NUMBER)
        val total = input("Tổng số lượng", item?.total?.toString().orEmpty(), InputType.TYPE_CLASS_NUMBER)
        listOf(title, author, category, price, deposit, total).forEach { form.addView(it, matchWrap()); form.addView(space(8), matchWrap()) }
        AlertDialog.Builder(this).setTitle(if (item == null) "Thêm sách" else "Cập nhật sách")
            .setView(form)
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Lưu", null)
            .create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val p = price.text.toString().toIntOrNull() ?: 0
                        val d = deposit.text.toString().toIntOrNull() ?: 0
                        val q = total.text.toString().toIntOrNull() ?: 0
                        if (title.text.isBlank() || author.text.isBlank() || p <= 0 || d < 0 || q < 0) {
                            toast("Vui lòng kiểm tra tên, tác giả, giá và số lượng.")
                        } else {
                            val categoryId = categories[category.selectedItemPosition].first
                            if (item == null) books.add(BookRow(nextBookId++, title.text.toString().trim(), author.text.toString().trim(), categoryId, p, d, q, q))
                            else {
                                item.title = title.text.toString().trim(); item.author = author.text.toString().trim()
                                item.categoryId = categoryId; item.dailyPrice = p; item.deposit = d
                                val borrowed = item.total - item.available
                                item.total = q; item.available = (q - borrowed).coerceAtLeast(0)
                            }
                            dialog.dismiss(); showAdmin()
                        }
                    }
                }
                dialog.show()
            }
    }

    private fun personDialog(data: MutableList<PersonRow>, employee: Boolean, item: PersonRow?) {
        val form = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(4), dp(20), 0) }
        val name = input("Họ và tên", item?.name.orEmpty(), InputType.TYPE_CLASS_TEXT)
        val email = input("Email", item?.email.orEmpty(), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        val phone = input("Số điện thoại", item?.phone.orEmpty(), InputType.TYPE_CLASS_PHONE)
        val detail = input(if (employee) "Chức vụ" else "Địa chỉ", item?.detail.orEmpty(), InputType.TYPE_CLASS_TEXT)
        listOf(name, email, phone, detail).forEach { form.addView(it, matchWrap()); form.addView(space(8), matchWrap()) }
        AlertDialog.Builder(this).setTitle(if (item == null) if (employee) "Thêm nhân viên" else "Thêm khách hàng" else "Cập nhật thông tin")
            .setView(form).setNegativeButton("Hủy", null).setPositiveButton("Lưu", null).create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val n = name.text.toString().trim(); val e = email.text.toString().trim()
                        val duplicate = data.any { it.email.equals(e, true) && it.id != item?.id }
                        if (n.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches() || duplicate) {
                            toast(if (duplicate) "Email đã được sử dụng." else "Vui lòng nhập họ tên và email hợp lệ.")
                        } else {
                            if (item == null) {
                                val id = if (employee) "NV${(nextEmployeeId++).toString().padStart(6, '0')}" else "KH${(nextCustomerId++).toString().padStart(6, '0')}"
                                data.add(PersonRow(id, n, e, phone.text.toString().trim(), detail.text.toString().trim(), if (employee) "EMPLOYEE" else "CUSTOMER"))
                            } else {
                                item.name = n; item.email = e; item.phone = phone.text.toString().trim(); item.detail = detail.text.toString().trim()
                            }
                            dialog.dismiss(); showAdmin()
                        }
                    }
                }
                dialog.show()
            }
    }

    private fun statPair(a: String, av: String, an: String, b: String, bv: String, bn: String): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(statCard(a, av, an), LinearLayout.LayoutParams(0, dp(112), 1f))
        row.addView(space(9), LinearLayout.LayoutParams(dp(9), 1))
        row.addView(statCard(b, bv, bn), LinearLayout.LayoutParams(0, dp(112), 1f))
        return row
    }

    private fun statCard(title: String, value: String, note: String): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14))
        background = rounded(Color.WHITE, dp(15))
        addView(label(title.uppercase(Locale.ROOT), 10f, muted, true), matchWrap())
        addView(label(value, if (value.length > 10) 19f else 25f, green, true).apply { setPadding(0, dp(6), 0, dp(2)) }, matchWrap())
        addView(label(note, 11f, muted), matchWrap())
    }

    private fun actionCard(parent: LinearLayout, title: String, subtitle: String, action: String, click: () -> Unit) {
        val c = card()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        labels.addView(label(title, 16f, ink, true), matchWrap())
        labels.addView(label(subtitle, 12f, muted).apply { setPadding(0, dp(4), 0, 0) }, matchWrap())
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        val btn = textButton(action, green); btn.setOnClickListener { click() }; row.addView(btn)
        c.addView(row, matchWrap()); parent.addView(c, matchWrap())
    }

    private fun title(parent: LinearLayout, text: String, subtitle: String) {
        parent.addView(label(text, 25f, ink, true), matchWrap())
        parent.addView(label(subtitle, 13f, muted).apply { setPadding(0, dp(4), 0, dp(16)) }, matchWrap())
    }

    private fun sectionHeading(parent: LinearLayout, text: String, note: String) {
        parent.addView(label(text, 17f, ink, true), matchWrap())
        if (note.isNotBlank()) parent.addView(label(note, 12f, muted).apply { setPadding(0, dp(3), 0, dp(10)) }, matchWrap())
    }

    private fun buttonRow(left: String, right: String, onLeft: () -> Unit, onRight: () -> Unit): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val edit = textButton("✎  $left", green); edit.setOnClickListener { onLeft() }
        val del = textButton("⌫  $right", Color.rgb(165, 67, 61)); del.setOnClickListener { onRight() }
        row.addView(edit, LinearLayout.LayoutParams(0, dp(42), 1f))
        row.addView(space(8), LinearLayout.LayoutParams(dp(8), 1))
        row.addView(del, LinearLayout.LayoutParams(0, dp(42), 1f))
        return row
    }

    private fun input(hintText: String, value: String, type: Int): EditText = EditText(this).apply {
        hint = hintText
        setText(value)
        inputType = type
        textSize = 14f
        setSingleLine(true)
        imeOptions = EditorInfo.IME_ACTION_NEXT
        setTextColor(ink)
        setHintTextColor(muted)
        setPadding(dp(13), dp(10), dp(13), dp(10))
        background = rounded(Color.WHITE, dp(12), line)
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    }

    private fun button(text: String, color: Int) = MaterialButton(this).apply {
        this.text = text
        textSize = 14f
        isAllCaps = false
        setTextColor(Color.WHITE)
        backgroundTintList = android.content.res.ColorStateList.valueOf(color)
        cornerRadius = dp(12)
        insetTop = 0; insetBottom = 0
        minHeight = dp(48)
    }

    private fun textButton(text: String, color: Int) = TextView(this).apply {
        this.text = text
        textSize = 12f
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        setTextColor(color)
        gravity = Gravity.CENTER
        setPadding(dp(9), dp(9), dp(9), dp(9))
        isClickable = true
        isFocusable = true
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14))
        background = rounded(Color.WHITE, dp(15))
        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(10)
        layoutParams = params
    }

    private fun emptyState(message: String) = TextView(this).apply {
        text = message
        textSize = 14f
        setTextColor(muted)
        gravity = Gravity.CENTER
        setPadding(dp(18), dp(28), dp(18), dp(28))
        background = rounded(Color.WHITE, dp(14))
    }

    private fun space(height: Int) = View(this).apply {
        minimumHeight = dp(height)
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun rounded(color: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius.toFloat()
        stroke?.let { setStroke(dp(1), it) }
    }
    private fun pill(color: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(20).toFloat() }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun categoryName(id: Int) = categories.firstOrNull { it.first == id }?.second ?: "Khác"
    private fun money(value: Int): String = NumberFormat.getCurrencyInstance(Locale("vi", "VN")).format(value)
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    private fun confirmDelete(message: String, action: () -> Unit) {
        AlertDialog.Builder(this).setMessage(message).setNegativeButton("Hủy", null)
            .setPositiveButton("Xóa") { _, _ -> action() }.show()
    }
    private fun watcher(onChange: (String) -> Unit) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { onChange(s?.toString().orEmpty()) }
        override fun afterTextChanged(s: Editable?) = Unit
    }
}
