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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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

@Composable
fun ChiTietDonThueScreen(
    order: OnlineOrder,
    onBack: () -> Unit,
    onApproveOrder: (String) -> Unit = {},
    onRejectOrder: (String, String) -> Unit = { _, _ -> },
    onGoHandover: () -> Unit = {}
) {
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReasonText by remember { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Text("Chi Tiết Đơn Thuê", style = MaterialTheme.typography.titleMedium)
                }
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
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ForestGreen,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("MÃ ĐƠN THUÊ SÁCH", fontSize = 11.sp, color = Color(0xFFD5EAD9))
                    Text(order.id, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ngày thuê: ${order.createdAt}   ·   Thời gian: ${order.rentalPeriod} (${order.days} ngày)",
                        fontSize = 12.sp,
                        color = Color(0xFFE5F1E7)
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ForestGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(order.customerName.firstOrNull()?.toString() ?: "K", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(order.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("SĐT: ${order.customerPhone}", fontSize = 12.sp, color = TextSecondary)
                        Text(order.address, fontSize = 11.sp, color = TextSecondary)
                        if(order.orderSource == "COUNTER") {
                            Text(if(order.customerId.isBlank()) "Khách vãng lai" else "Khách có tài khoản", fontSize = 12.sp, color = TextSecondary)
                            Text("NV tạo đơn: ${order.createdBy} · ${order.createdByName}", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Danh sách sách thuê (${order.books.size} cuốn)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    order.books.forEach { book ->
                        Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(book.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("Mã vạch: ${book.code} · Kệ: ${book.shelfLocation}", fontSize = 11.sp, color = TextSecondary)
                                Text("Thuê: ${formatVnd(book.pricePerDay * order.days)} | Cọc: ${formatVnd(book.depositAmount)}", fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SoftBorder)
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tiền thuê sách (${order.days} ngày):", fontSize = 12.sp, color = TextSecondary)
                        Text(formatVnd(order.rentalFee), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tiền cọc sách (hoàn khi trả):", fontSize = 12.sp, color = TextSecondary)
                        Text(formatVnd(order.depositCollected), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TỔNG PHẢI TRẢ:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(formatVnd(order.payable), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ForestGreen)
                    }
                }
            }
        }

        item {
            when (order.status) {
                OrderStatus.CHO_DUYET -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (showRejectDialog) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CardWhite,
                                border = BorderStroke(1.dp, DangerText.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Lý do từ chối đơn:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DangerText)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = rejectReasonText,
                                        onValueChange = { rejectReasonText = it },
                                        placeholder = { Text("Nhập lý do (VD: Hết sách trong kho...)", fontSize = 12.sp) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { showRejectDialog = false },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Hủy", fontSize = 12.sp)
                                        }
                                        Button(
                                            onClick = {
                                                if (rejectReasonText.isNotBlank()) {
                                                    onRejectOrder(order.id, rejectReasonText.trim())
                                                    showRejectDialog = false
                                                    onBack()
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = DangerText)
                                        ) {
                                            Text("Xác nhận từ chối", color = Color.White, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { showRejectDialog = true },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Từ Chối Đơn", color = DangerText, fontWeight = FontWeight.SemiBold)
                                }
                                Button(
                                    onClick = {
                                        onApproveOrder(order.id)
                                        onBack()
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                                ) {
                                    Text("Duyệt Đơn Online", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                OrderStatus.SAN_SANG -> {
                    Button(
                        onClick = onGoHandover,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                    ) {
                        Text("Tiếp Tục Giao Sách Khách Hàng", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }

                OrderStatus.DA_GIAO -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SageTint,
                        border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Đã hoàn tất giao sách cho khách hàng", fontWeight = FontWeight.Bold, color = ForestGreen, fontSize = 14.sp)
                            Text("Đơn hàng đã được lưu vào Lịch sử giao dịch", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                }

                OrderStatus.DA_TRA -> { Text("Đơn đã trả sách", color = ForestGreen) }
                OrderStatus.DA_HUY -> { Text("Đơn đã hủy", color = DangerText) }
                OrderStatus.DA_TU_CHOI -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DangerBg,
                        border = BorderStroke(1.dp, DangerText.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Đơn này đã bị từ chối", fontWeight = FontWeight.Bold, color = DangerText, fontSize = 14.sp)
                            if (order.rejectReason.isNotBlank()) {
                                Text("Lý do: ${order.rejectReason}", fontSize = 12.sp, color = DangerText)
                            }
                        }
                    }
                }
            }
        }
    }
}
