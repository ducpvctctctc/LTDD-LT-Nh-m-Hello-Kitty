package vn.edu.ute.week08.nhanvienapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChoThueTaiQuayScreen(
    books: List<BookItem>,
    selectedBookIds: List<String>,
    onToggleBook: (BookItem) -> Unit,
    selectedCustomer: CustomerProfile? = null,
    initialRenter: CounterRenter? = null,
    initialDays: Int = 7,
    onCheckout: (CounterRenter, Int, Long, Long, Long) -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var guest by remember(selectedCustomer, initialRenter) { mutableStateOf(initialRenter?.isGuest ?: (selectedCustomer == null)) }
    var memberId by remember(selectedCustomer, initialRenter) { mutableStateOf(initialRenter?.customerId ?: selectedCustomer?.id.orEmpty()) }
    var customerName by remember(initialRenter) { mutableStateOf(initialRenter?.guestName.orEmpty()) }
    var customerPhone by remember(initialRenter) { mutableStateOf(initialRenter?.guestPhone.orEmpty()) }
    var days by remember { mutableIntStateOf(initialDays) }

    val filteredBooks = remember(books, query) {
        if (query.isBlank()) books
        else books.filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.author.contains(query, ignoreCase = true) ||
                    it.code.contains(query, ignoreCase = true)
        }
    }

    val selectedBooks = books.filter { it.id in selectedBookIds }
    val rentalFee = selectedBooks.sumOf { it.pricePerDay } * days
    val depositFee = selectedBooks.sumOf { it.depositAmount }
    val totalNow = rentalFee + depositFee

    Column(modifier = Modifier.fillMaxSize()) {
        // Sticky Header & Search Bar
        Surface(
            color = CreamBackground,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MỘT SÁCH · QUẦY 01",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 0.5.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SageTint)
                            .clickable { onOpenProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("LA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Cho thuê tại quầy", style = MaterialTheme.typography.headlineMedium)
                Text("Nhân viên tạo đơn: ${NhanVienRepository.staffAccounts.firstOrNull()?.let { "${it.staffId} · ${it.fullName}" }.orEmpty()}", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Tìm tên sách, tác giả, mã vạch...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = TextSecondary) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = SoftBorder
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sách gợi ý tại quầy", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("Quét Barcode / QR", fontSize = 12.sp, color = ForestGreen, fontWeight = FontWeight.SemiBold)
                }
            }

            items(filteredBooks.size) { index ->
            val book = filteredBooks[index]
            val isSelected = book.id in selectedBookIds
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardWhite,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) ForestGreen else SoftBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleBook(book) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SageTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = ForestGreen)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(book.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            "${book.author} · ${formatVnd(book.pricePerDay).replace(" ", "")}/ngày",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(SageTint)
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text("Còn ${book.stockCount} bản", color = ForestGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(book.shelfLocation, fontSize = 11.sp, color = TextSecondary)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) ForestGreen else SageTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else ForestGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cho thuê trực tiếp", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(SageTint)
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text("${selectedBooks.size} sách đã chọn", color = ForestGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    selectedBooks.forEach { selectedBook ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SageTint)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${selectedBook.title} · 1 bản",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ForestGreen
                                )
                            }
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Xóa",
                                tint = ForestGreen,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onToggleBook(selectedBook) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Loại khách thuê", fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { guest = true }) {
                        RadioButton(selected = guest, onClick = { guest = true })
                        Text("Khách vãng lai (không cần tài khoản)")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { guest = false }) {
                        RadioButton(selected = !guest, onClick = { guest = false })
                        Text("Khách có tài khoản")
                    }
                    if (guest) {
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Họ tên khách thuê *", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it },
                            label = { Text("Số điện thoại *", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        OutlinedTextField(value = memberId, onValueChange = { memberId = it }, label = { Text("Mã khách hàng KH... *") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = { days-- }, enabled = days > 1) { Text("−") }
                        Text("$days ngày thuê", modifier = Modifier.padding(horizontal = 12.dp))
                        Button(onClick = { days++ }, enabled = days < 30) { Text("+") }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date()),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Ngày mượn", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date(System.currentTimeMillis() + days * 86400000L)),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Hẹn trả - $days ngày", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SoftBorder)
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Phí thuê · $days ngày", fontSize = 12.sp, color = TextSecondary)
                        Text(formatVnd(rentalFee), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tiền cọc hoàn lại khi trả", fontSize = 12.sp, color = TextSecondary)
                        Text(formatVnd(depositFee), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Thu tại quầy", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            text = formatVnd(totalNow),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = ForestGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            onCheckout(if(guest) CounterRenter(guestName = customerName.trim(), guestPhone = customerPhone.trim()) else CounterRenter(customerId = memberId.trim()), days, totalNow, rentalFee, depositFee)
                        },
                        enabled = selectedBooks.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Thanh toán · 114.000 đ", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Xác nhận đã thu tiền và giao sách cho khách.",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
}
