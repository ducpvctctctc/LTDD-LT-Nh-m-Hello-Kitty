package com.thuvienlasach.khachhang.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thuvienlasach.khachhang.models.Sach
import com.thuvienlasach.khachhang.network.ApiService
import kotlinx.coroutines.CancellationException
import java.text.NumberFormat
import java.util.Locale

private val XanhLa = Color(0xFF176854)
private val XanhDam = Color(0xFF124D3D)
private val NenKem = Color(0xFFF6F8F4)
private val XanhNhat = Color(0xFFE3F1E9)

private fun dinhDangTien(soTien: Int): String {
    return NumberFormat
        .getNumberInstance(Locale("vi", "VN"))
        .format(soTien) + " đ"
}

@Composable
fun HomeScreen(
    tenKhachHang: String,
    onBookClick: (Int) -> Unit,
    onCartClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSuggestionClick: () -> Unit,
    onOrdersClick: () -> Unit,
    isGuest: Boolean = false,
    onLoginClick: () -> Unit = {}
) {
    var danhSachSach by remember {
        mutableStateOf<List<Sach>>(emptyList())
    }

    var dangTai by remember {
        mutableStateOf(true)
    }

    var thongBaoLoi by remember {
        mutableStateOf("")
    }

    var tuKhoa by rememberSaveable {
        mutableStateOf("")
    }

    var theLoaiChon by rememberSaveable {
        mutableStateOf("Tất cả")
    }

    var lanTai by remember {
        mutableIntStateOf(0)
    }

    // Goi API khi mo man hinh hoac nhan Tai lai
    LaunchedEffect(lanTai) {
        dangTai = true
        thongBaoLoi = ""

        try {
            danhSachSach = ApiService.layDanhSachSach()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            thongBaoLoi = e.message
                ?: "Không thể kết nối máy chủ."
        } finally {
            dangTai = false
        }
    }

    // Danh muc lay tu du lieu Database
    val danhMuc = listOf("Tất cả") +
            danhSachSach.map { it.theLoai }.distinct()

    val sachHienThi = danhSachSach.filter { sach ->
        val dungTheLoai =
            theLoaiChon == "Tất cả" ||
                    sach.theLoai == theLoaiChon

        val dungTuKhoa =
            sach.tenSach.contains(tuKhoa, true) ||
                    sach.tacGia.contains(tuKhoa, true) ||
                    sach.theLoai.contains(tuKhoa, true)

        dungTheLoai && dungTuKhoa
    }

    Scaffold(
        containerColor = NenKem,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = {
                        Icon(Icons.Filled.Home, contentDescription = "Trang chủ")
                    },
                    label = {
                        Text("Trang chủ")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onSuggestionClick,
                    icon = {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = "Gợi ý")
                    },
                    label = {
                        Text("Gợi ý")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onCartClick,
                    icon = {
                        Icon(Icons.Outlined.ShoppingCart, contentDescription = "Giỏ hàng")
                    },
                    label = {
                        Text("Giỏ hàng")
                    }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onOrdersClick,
                    icon = {
                        Icon(Icons.Outlined.ReceiptLong, contentDescription = "Đơn thuê")
                    },
                    label = { Text("Đơn thuê") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onProfileClick,
                    icon = {
                        Icon(Icons.Outlined.Person, contentDescription = "Tài khoản")
                    },
                    label = {
                        Text("Tài khoản")
                    }
                )
            }
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(15.dp)
        ) {

            // TIEU DE
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = XanhLa,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "THƯ VIỆN LÁ SÁCH",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = XanhDam
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = if (isGuest) "Khách vãng lai · Tự do khám phá sách" else "Xin chào, $tenKhachHang!",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                    if (isGuest) {
                        TextButton(onClick = onLoginClick) {
                            Text("Đăng nhập", color = XanhLa, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // BANNER
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    XanhDam,
                                    Color(0xFF319776)
                                )
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            text = "KHÁM PHÁ CÙNG LÁ SÁCH",
                            color = XanhNhat,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Một cuốn sách hay,\nmột hành trình mới.",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            lineHeight = 29.sp
                        )

                        Spacer(Modifier.height(14.dp))

                        Button(
                            onClick = onSuggestionClick,
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = XanhDam
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = XanhDam
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Khám phá gợi ý", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // KHACH VANG LAI: THONG BAO RO QUYEN XEM SACH.
            if (isGuest) item {
                Card(colors = CardDefaults.cardColors(containerColor = XanhNhat)) {
                    Text(
                        "Bạn có thể xem danh mục, tìm kiếm và đọc chi tiết sách mà không cần tài khoản. Chỉ khi thuê sách hoặc sử dụng chức năng cá nhân mới cần đăng nhập.",
                        modifier = Modifier.fillMaxWidth().padding(13.dp),
                        color = XanhDam,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // TIM KIEM
            item {
                OutlinedTextField(
                    value = tuKhoa,
                    onValueChange = {
                        tuKhoa = it
                    },
                    label = {
                        Text("Tìm kiếm sách")
                    },
                    placeholder = {
                        Text("Tên sách, tác giả, thể loại...")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Tìm kiếm",
                            tint = XanhLa
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // DANH MUC
            item {
                Text(
                    text = "Danh mục sách",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = XanhDam
                )
            }

            item {
                LazyRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    items(danhMuc) { loai ->
                        FilterChip(
                            selected = theLoaiChon == loai,
                            onClick = {
                                theLoaiChon = loai
                            },
                            label = {
                                Text(loai)
                            }
                        )
                    }
                }
            }

            // TIEU DE DANH SACH
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Sách tại thư viện",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = XanhDam
                        )

                        if (!dangTai && thongBaoLoi.isEmpty()) {
                            Text(
                                text = "${sachHienThi.size} cuốn sách",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            lanTai++
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = XanhLa
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Tải lại", color = XanhLa)
                    }
                }
            }

            // LOADING
            if (dangTai) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = XanhLa
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "Đang tải sách từ SQL Server...",
                            color = Color.Gray
                        )
                    }
                }
            }

            // LOI API
            if (thongBaoLoi.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBE8)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            Modifier.padding(16.dp)
                        ) {
                            Text(
                                "Không tải được dữ liệu",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFAA3028)
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                thongBaoLoi,
                                color = Color(0xFFAA3028),
                                fontSize = 12.sp
                            )

                            Spacer(Modifier.height(8.dp))

                            Button(
                                onClick = { lanTai++ }
                            ) {
                                Text("Thử lại")
                            }
                        }
                    }
                }
            }

            // DANH SACH SACH TU DATABASE
            if (!dangTai && thongBaoLoi.isEmpty()) {

                if (sachHienThi.isEmpty()) {
                    item {
                        Text(
                            text = "Không tìm thấy sách phù hợp.",
                            color = Color.Gray,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                items(
                    items = sachHienThi,
                    key = { it.bookId }
                ) { sach ->
                    SachCard(
                        sach = sach,
                        onClick = {
                            onBookClick(sach.bookId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SachCard(
    sach: Sach,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            BookCover(
                path = sach.anhBia,
                modifier = Modifier.size(width = 85.dp, height = 112.dp)
            )

            Spacer(Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = sach.tenSach,
                    color = XanhDam,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = sach.tacGia,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 1
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = sach.theLoai,
                    fontSize = 12.sp,
                    color = XanhLa
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "${dinhDangTien(sach.giaThue)}/ngày",
                    fontSize = 13.sp,
                    color = XanhLa,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = if (sach.soLuongCon > 0)
                        "Còn ${sach.soLuongCon} cuốn"
                    else
                        "Tạm hết sách",
                    fontSize = 11.sp,
                    color = if (sach.soLuongCon > 0)
                        Color.Gray
                    else
                        Color.Red
                )

                Spacer(Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Xem chi tiết",
                        color = XanhLa,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = XanhLa
                    )
                }
            }
        }
    }
}
