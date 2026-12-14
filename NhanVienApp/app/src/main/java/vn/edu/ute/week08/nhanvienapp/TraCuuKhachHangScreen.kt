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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.util.Locale

@Composable
fun TraCuuKhachHangScreen(
    customersList: List<CustomerProfile> = SampleNhanVienData.customers,
    ordersList: List<OnlineOrder> = SampleNhanVienData.initialOnlineOrders,
    loansList: List<ReturnLoanItem> = SampleNhanVienData.initialReturnLoans,
    onBack: () -> Unit,
    onOpenOrderDetail: (String) -> Unit = {},
    onCreateOrderForCustomer: (CustomerProfile) -> Unit = {}
) {
    var keyword by remember { mutableStateOf("") }
    var selectedCustomerForOrders by remember { mutableStateOf<CustomerProfile?>(null) }

    val matched = remember(customersList, keyword) {
        if (keyword.isBlank()) customersList
        else {
            val q = keyword.trim().removeAccents()
            customersList.filter {
                it.name.removeAccents().contains(q, ignoreCase = true) ||
                        it.phone.contains(q, ignoreCase = true) ||
                        it.id.removeAccents().contains(q, ignoreCase = true) ||
                        it.email.removeAccents().contains(q, ignoreCase = true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sticky Fixed Header & Search Bar
        Surface(
            color = CreamBackground,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CardWhite,
                        border = BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { onBack() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Tra Cứu Khách Hàng", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Tìm kiếm theo Tên, SĐT hoặc Mã KH:", fontSize = 12.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = keyword,
                    onValueChange = { keyword = it },
                    placeholder = { Text("Nhập tên, SĐT hoặc mã KH...", fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        if (keyword.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa",
                                modifier = Modifier.clickable { keyword = "" }
                            )
                        }
                    },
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

        if (matched.isEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Không tìm thấy khách hàng nào khớp với '$keyword'",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            items(matched.size) { idx ->
                val customer = matched[idx]
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(ForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = customer.name.firstOrNull()?.toString() ?: "K",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Mã: ${customer.id} · ${customer.badge}", fontSize = 12.sp, color = TextSecondary)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(SageTint)
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(customer.reputation, color = ForestGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CreamBackground,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("SĐT: ${customer.phone}", fontSize = 12.sp)
                                Text("Email: ${customer.email}", fontSize = 12.sp, color = TextSecondary)
                                Text("Đang thuê: ${String.format(Locale.US, "%02d", customer.activeBooks)} cuốn (Tổng lịch sử: ${customer.totalHistory} lần)", fontSize = 12.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { selectedCustomerForOrders = customer },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                            ) {
                                Text("Xem Tất Cả Đơn", color = Color.White, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { onCreateOrderForCustomer(customer) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("+ Tạo Đơn Mới", color = ForestGreen, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog displaying ALL orders belonging to selected customer
    if (selectedCustomerForOrders != null) {
        val cust = selectedCustomerForOrders!!
        val customerOnlineOrders = ordersList.filter {
            it.customerPhone == cust.phone || it.customerName.contains(cust.name, ignoreCase = true)
        }
        val customerLoans = loansList.filter {
            it.customerPhone == cust.phone || it.customerName.contains(cust.name, ignoreCase = true)
        }

        Dialog(onDismissRequest = { selectedCustomerForOrders = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Lịch sử đơn của khách", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${cust.name} · SĐT: ${cust.phone}", fontSize = 12.sp, color = TextSecondary)
                        }
                        Surface(
                            shape = CircleShape,
                            color = CreamBackground,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { selectedCustomerForOrders = null }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Close, contentDescription = "Đóng", tint = TextPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (customerOnlineOrders.isEmpty() && customerLoans.isEmpty()) {
                            item {
                                Text("Chưa có đơn hàng nào được ghi nhận cho khách hàng này.", fontSize = 12.sp, color = TextSecondary)
                            }
                        } else {
                            if (customerOnlineOrders.isNotEmpty()) {
                                item {
                                    Text("Đơn đặt hàng online (${customerOnlineOrders.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ForestGreen)
                                }
                                items(customerOnlineOrders.size) { idx ->
                                    val order = customerOnlineOrders[idx]
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CreamBackground,
                                        border = BorderStroke(1.dp, SoftBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedCustomerForOrders = null
                                                onOpenOrderDetail(order.id)
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(order.id, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(if (order.status == OrderStatus.SAN_SANG) SageTint else if (order.status == OrderStatus.DA_TU_CHOI) DangerBg else AmberBg)
                                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text(order.status.label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                            Text("${order.books.size} cuốn · Ngày: ${order.createdAt}", fontSize = 11.sp, color = TextSecondary)
                                            Text("Tổng tiền: ${formatVnd(order.paidAmount)}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ForestGreen)
                                        }
                                    }
                                }
                            }

                            if (customerLoans.isNotEmpty()) {
                                item {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Phiếu mượn / Trả sách (${customerLoans.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ForestGreen)
                                }
                                items(customerLoans.size) { idx ->
                                    val loan = customerLoans[idx]
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CreamBackground,
                                        border = BorderStroke(1.dp, SoftBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(loan.loanCode, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(if (loan.isReturned) SageTint else if (loan.overdueDays > 0) AmberBg else SageTint)
                                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text(if (loan.isReturned) "Đã trả" else if (loan.overdueDays > 0) "Trễ ${loan.overdueDays} ngày" else "Đang mượn", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                            Text("Sách: ${loan.bookTitle} (${loan.bookCode})", fontSize = 11.sp, color = TextPrimary)
                                            Text("Hẹn trả: ${loan.dueDate} · Cọc: ${formatVnd(loan.depositCollected)}", fontSize = 11.sp, color = TextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { selectedCustomerForOrders = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                    ) {
                        Text("Đóng Lịch Sử", color = Color.White)
                    }
                }
            }
        }
    }
}
}
