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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DuyetDonOnlineScreen(
    orders: List<OnlineOrder>,
    onApprove: (String) -> Unit,
    onReject: (String, String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf(OrderStatus.CHO_DUYET) }
    var searchQuery by remember { mutableStateOf("") }
    var rejectReason by remember { mutableStateOf("") }

    val filtered = remember(orders, selectedFilter, searchQuery) {
        orders.filter { order ->
            val matchStatus = order.status == selectedFilter
            val q = searchQuery.trim().removeAccents()
            val matchSearch = searchQuery.isBlank() ||
                    order.id.removeAccents().contains(q, ignoreCase = true) ||
                    order.customerName.removeAccents().contains(q, ignoreCase = true) ||
                    order.customerPhone.contains(q, ignoreCase = true) ||
                    order.books.any { it.title.removeAccents().contains(q, ignoreCase = true) }
            matchStatus && matchSearch
        }
    }

    val pendingCount = orders.count { it.status == OrderStatus.CHO_DUYET }
    val readyCount = orders.count { it.status == OrderStatus.SAN_SANG }
    val activeCount = orders.count { it.status == OrderStatus.DA_GIAO }
    val rejectedCount = orders.count { it.status == OrderStatus.DA_TU_CHOI }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sticky Header & Search Bar & Filter Chips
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
                Text("Duyệt đơn online", style = MaterialTheme.typography.headlineMedium)
                Text("Kiểm tra tồn kho trước khi xác nhận đơn.", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Tìm theo mã đơn #ON..., tên khách, SĐT...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa",
                                modifier = Modifier.clickable { searchQuery = "" }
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

                // Status Filter Chips
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        OrderStatus.CHO_DUYET to "Chờ duyệt ($pendingCount)",
                        OrderStatus.SAN_SANG to "Sẵn sàng ($readyCount)",
                        OrderStatus.DA_GIAO to "Đang thuê ($activeCount)",
                        OrderStatus.DA_TU_CHOI to "Từ chối ($rejectedCount)"
                    ).forEach { (status, label) ->
                        val active = selectedFilter == status
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) ForestGreen else CardWhite,
                            border = BorderStroke(1.dp, if (active) ForestGreen else SoftBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedFilter = status }
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Scrollable List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

        if (filtered.isEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Hiện không có đơn nào ở trạng thái '${selectedFilter.label}'",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            items(filtered.size) { index ->
                val order = filtered[index]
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
                            Text(
                                text = order.id,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier.clickable { onOpenDetail(order.id) }
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        when (order.status) {
                                            OrderStatus.CHO_DUYET -> AmberBg
                                            OrderStatus.SAN_SANG -> SageTint
                                            OrderStatus.DA_GIAO -> SageTint
                                            OrderStatus.DA_TU_CHOI, OrderStatus.DA_HUY -> DangerBg
                                OrderStatus.DA_TRA -> SageTint
                                        }
                                    )
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = order.status.label,
                                    color = when (order.status) {
                                        OrderStatus.CHO_DUYET -> AmberText
                                        OrderStatus.SAN_SANG -> ForestGreen
                                        OrderStatus.DA_GIAO -> ForestGreen
                                        OrderStatus.DA_TU_CHOI, OrderStatus.DA_HUY -> DangerText
                            OrderStatus.DA_TRA -> ForestGreen
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text("Đặt lúc ${order.createdAt}", fontSize = 12.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SageTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = order.customerName.firstOrNull()?.toString() ?: "K",
                                    color = ForestGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(order.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(order.customerPhone, fontSize = 12.sp, color = TextSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Giao đến: ${order.address}", fontSize = 12.sp, color = TextSecondary)
                        Text("Thời gian thuê - ${order.days} ngày   ${order.rentalPeriod}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SoftBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sách trong đơn", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("${order.books.size} cuốn", fontSize = 12.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        order.books.forEach { book ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SageTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(book.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("${book.author} · SL: 1", fontSize = 11.sp, color = TextSecondary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SoftBorder)
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Phí thuê (${order.days} ngày)", fontSize = 12.sp, color = TextSecondary)
                            Text(formatVnd(order.rentalFee), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tiền cọc hoàn trả", fontSize = 12.sp, color = TextSecondary)
                            Text(formatVnd(order.depositCollected), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tổng phải trả", fontSize = 12.sp, color = TextSecondary)
                            Text(formatVnd(order.payable), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ForestGreen)
                        }

                        if (order.status == OrderStatus.CHO_DUYET) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Đủ sách trên kệ · Có thể chuẩn bị giao.",
                                    fontSize = 12.sp,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onApprove(order.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Duyệt - Sẵn sàng giao", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Lý do từ chối - bắt buộc nếu từ chối", fontSize = 11.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = rejectReason,
                                onValueChange = { rejectReason = it },
                                placeholder = { Text("Nhập lý do để hệ thống báo cho khách...", fontSize = 12.sp) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    onReject(order.id, rejectReason)
                                    rejectReason = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Từ chối đơn", color = TextPrimary, fontWeight = FontWeight.Medium)
                            }
                        } else if (order.status == OrderStatus.DA_TU_CHOI && order.rejectReason.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Lý do từ chối: ${order.rejectReason}", fontSize = 12.sp, color = DangerText)
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onOpenDetail(order.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Xem chi tiết & giao sách", color = ForestGreen, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
}
