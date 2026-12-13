package com.thuvienlasach.khachhang

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.thuvienlasach.khachhang.network.ApiService
import com.thuvienlasach.khachhang.screens.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { LaSachApp() } }
    }
}

@Composable
fun LaSachApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("la_sach_session", 0) }

    // Khach vang lai duoc vao trang chu ngay, khong bat buoc dang nhap.
    var screen by rememberSaveable { mutableStateOf("trangchu") }
    var user by remember { mutableStateOf<CustomerUser?>(null) }
    var isChecking by remember { mutableStateOf(true) }
    var chosenBook by rememberSaveable { mutableIntStateOf(0) }
    var chosenOrder by rememberSaveable { mutableIntStateOf(0) }

    // Ghi nho trang muon truy cap va trang dang xem truoc khi yeu cau dang nhap.
    var afterAuthScreen by rememberSaveable { mutableStateOf("trangchu") }
    var browseBeforeAuth by rememberSaveable { mutableStateOf("trangchu") }
    var loginReason by rememberSaveable { mutableStateOf("") }

    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun notify(message: String) { scope.launch { snack.showSnackbar(message) } }

    fun requestLogin(destination: String, reason: String = "Đăng nhập hoặc đăng ký để tiếp tục.") {
        browseBeforeAuth = when (screen) {
            "trangchu", "goiy", "chiTiet" -> screen
            else -> "trangchu"
        }
        afterAuthScreen = destination
        loginReason = reason
        screen = "dangnhap"
    }

    fun navigate(destination: String) {
        val privatePages = setOf(
            "giohang", "donthue", "chitietdon", "taikhoan", "yeuthich", "thongbao", "hotro"
        )
        if (user == null && destination in privatePages) {
            val description = when (destination) {
                "giohang" -> "Đăng nhập để thêm sách vào giỏ và đặt thuê."
                "donthue", "chitietdon" -> "Đăng nhập để xem đơn thuê của bạn."
                else -> "Đăng nhập để sử dụng chức năng tài khoản."
            }
            requestLogin(destination, description)
        } else {
            screen = destination
        }
    }

    fun openBook(id: Int) {
        chosenBook = id
        screen = "chiTiet"
    }

    fun logout() {
        ApiService.token = null
        prefs.edit().remove("token").apply()
        user = null
        screen = "trangchu" // Dang xuat xong van xem duoc sach.
        notify("Đã đăng xuất. Bạn vẫn có thể xem sách với tư cách khách.")
    }

    LaunchedEffect(Unit) {
        val storedToken = prefs.getString("token", null)
        ApiService.token = storedToken
        if (!storedToken.isNullOrBlank()) {
            try {
                val restored = CustomerUser.fromJson(ApiService.thongTin())
                if (restored.role == "CUSTOMER") {
                    user = restored
                } else {
                    ApiService.token = null
                    prefs.edit().remove("token").apply()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Phien het han: tro ve khach vang lai thay vi khoa ung dung o man dang nhap.
                ApiService.token = null
                prefs.edit().remove("token").apply()
            }
        }
        if (user == null && screen !in setOf("trangchu", "goiy", "chiTiet", "dangnhap", "dangky")) {
            screen = "trangchu"
        }
        isChecking = false
    }

    BackHandler(enabled = screen == "dangnhap" || screen == "dangky") {
        screen = if (screen == "dangky") "dangnhap" else browseBeforeAuth
    }

    Scaffold(snackbarHost = { SnackbarHost(snack) }) { outerPadding ->
        Box(Modifier.fillMaxSize().padding(outerPadding)) {
            when {
                isChecking -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                screen == "dangnhap" -> LoginScreen(
                    onLogin = { email, password ->
                        scope.launch {
                            try {
                                val result = ApiService.dangNhap(email, password)
                                val account = CustomerUser.fromJson(result.getJSONObject("user"))
                                if (account.role != "CUSTOMER") {
                                    notify("Ứng dụng này dành cho khách hàng, không dành cho nhân viên/Admin.")
                                } else {
                                    val token = result.getString("token")
                                    ApiService.token = token
                                    prefs.edit().putString("token", token).apply()
                                    user = account
                                    screen = afterAuthScreen
                                    notify("Xin chào ${account.name}!")
                                }
                            } catch (e: CancellationException) { throw e }
                            catch (e: Exception) { notify(e.message ?: "Đăng nhập thất bại") }
                        }
                    },
                    onRegister = { screen = "dangky" },
                    onBrowse = { screen = browseBeforeAuth },
                    subtitle = loginReason
                )

                screen == "dangky" -> RegisterScreen(
                    onRegister = { name, email, phone, password ->
                        scope.launch {
                            try {
                                val result = ApiService.dangKy(name, email, phone, password)
                                val token = result.getString("token")
                                val account = CustomerUser.fromJson(result.getJSONObject("user"))
                                ApiService.token = token
                                prefs.edit().putString("token", token).apply()
                                user = account
                                screen = afterAuthScreen
                                notify("Đăng ký thành công · Mã ${account.id}")
                            } catch (e: CancellationException) { throw e }
                            catch (e: Exception) { notify(e.message ?: "Đăng ký thất bại") }
                        }
                    },
                    onBackToLogin = { screen = "dangnhap" },
                    onBrowse = { screen = browseBeforeAuth }
                )

                screen == "trangchu" -> HomeScreen(
                    tenKhachHang = user?.name ?: "Khách vãng lai",
                    onBookClick = ::openBook,
                    onCartClick = { navigate("giohang") },
                    onProfileClick = { navigate("taikhoan") },
                    onSuggestionClick = { navigate("goiy") },
                    onOrdersClick = { navigate("donthue") },
                    isGuest = user == null,
                    onLoginClick = { requestLogin("trangchu", "Đăng nhập để thuê sách, lưu yêu thích và quản lý đơn.") }
                )

                else -> {
                    val tabs = setOf("goiy", "giohang", "donthue", "taikhoan")
                    Scaffold(bottomBar = {
                        if (screen in tabs) NavigationBar {
                            listOf(
                                "trangchu" to "Trang chủ", "goiy" to "Gợi ý",
                                "giohang" to "Giỏ hàng", "donthue" to "Đơn thuê", "taikhoan" to "Tài khoản"
                            ).forEach { (key, title) ->
                                NavigationBarItem(
                                    selected = screen == key,
                                    onClick = { navigate(key) },
                                    icon = {
                                        Icon(
                                            imageVector = when (key) {
                                                "trangchu" -> if (screen == "trangchu") Icons.Filled.Home else Icons.Outlined.Home
                                                "goiy" -> if (screen == "goiy") Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
                                                "giohang" -> if (screen == "giohang") Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart
                                                "donthue" -> if (screen == "donthue") Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong
                                                else -> if (screen == "taikhoan") Icons.Filled.Person else Icons.Outlined.Person
                                            },
                                            contentDescription = title
                                        )
                                    },
                                    label = { Text(title) }
                                )
                            }
                        }
                    }) { innerPadding ->
                        Box(Modifier.fillMaxSize().padding(innerPadding)) {
                            when (screen) {
                                // Hai trang sau hoat dong voi API cong khai, ke ca khong co token.
                                "goiy" -> BookCollectionPage(false, { navigate("trangchu") }, ::openBook, ::notify)
                                "chiTiet" -> BookDetailPage(
                                    id = chosenBook,
                                    onBack = { navigate("trangchu") },
                                    onCart = { navigate("giohang") },
                                    notify = ::notify,
                                    isGuest = user == null,
                                    onLoginRequired = { requestLogin("chiTiet", "Đăng nhập hoặc đăng ký để thuê, lưu yêu thích và đánh giá sách.") }
                                )
                                "yeuthich" -> if (user != null) BookCollectionPage(true, { navigate("taikhoan") }, ::openBook, ::notify)
                                "giohang" -> if (user != null) CartPage({ navigate("trangchu") }, { navigate("donthue") }, ::notify)
                                "donthue" -> if (user != null) OrdersPage({ navigate("trangchu") }, { id -> chosenOrder = id; navigate("chitietdon") }, ::notify)
                                "chitietdon" -> if (user != null) OrderDetailsPage(chosenOrder, { navigate("donthue") }, ::notify)
                                "thongbao" -> if (user != null) NotificationsPage({ navigate("taikhoan") }, ::notify)
                                "hotro" -> if (user != null) SupportPage({ navigate("taikhoan") }, ::notify)
                                "taikhoan" -> user?.let { currentUser ->
                                    ProfilePage(
                                        user = currentUser,
                                        onBack = { navigate("trangchu") },
                                        onProfile = { user = it },
                                        onFavorites = { navigate("yeuthich") },
                                        onNotifications = { navigate("thongbao") },
                                        onSupport = { navigate("hotro") },
                                        onLogout = ::logout,
                                        notify = ::notify
                                    )
                                }
                                else -> HomeScreen(
                                    user?.name ?: "Khách vãng lai", ::openBook,
                                    { navigate("giohang") }, { navigate("taikhoan") },
                                    { navigate("goiy") }, { navigate("donthue") },
                                    isGuest = user == null,
                                    onLoginClick = { requestLogin("trangchu") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
