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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun TrangChuNhanVienScreen(
    staffId: String,
    branch: String,
    pendingOrdersCount: Int,
    dueTodayCount: Int,
    overdueCount: Int,
    onlineOrders: List<OnlineOrder>,
    returnLoans: List<ReturnLoanItem>,
    onQuickAction: (Int) -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onOpenReturnTab: () -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedNoticeTab by remember { mutableIntStateOf(0) }

    val staffAccount = remember(staffId) {
        val cleanId = staffId.trim()
        NhanVienRepository.staffAccounts.firstOrNull {
            it.staffId.equals(cleanId, ignoreCase = true) ||
                    (cleanId.startsWith("NV", ignoreCase = true) && it.staffId.endsWith(cleanId.takeLast(3)))
        } ?: NhanVienRepository.staffAccounts.first()
    }

    val initials = remember(staffAccount) {
        staffAccount.fullName.trim().split(" ").lastOrNull()?.take(2)?.uppercase() ?: "NV"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MỘT SÁCH · ${staffAccount.branch.uppercase()}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SageTint)
                        .clickable { onOpenProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Chào buổi sáng, ${staffAccount.fullName}!",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Nhân viên (${staffAccount.staffId}) · ${java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date())}",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Công việc hôm nay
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
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Công việc hôm nay", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("Tự cập nhật mỗi 15 giây", fontSize = 11.sp, color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(String.format(Locale.US, "%02d", pendingOrdersCount), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
                            Text("Chờ duyệt", fontSize = 12.sp, color = TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(String.format(Locale.US, "%02d", dueTodayCount), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Đến hạn trả", fontSize = 12.sp, color = TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(String.format(Locale.US, "%02d", overdueCount), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AmberText)
                            Text("Quá hạn", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }

        // Thao tác nhanh
        item {
            Text("Thao tác nhanh", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeQuickActionTile(
                        title = "Tra cứu khách hàng",
                        subtitle = "Tìm khách hàng",
                        icon = Icons.Default.Search,
                        highlighted = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickAction(0) }
                    )
                    HomeQuickActionTile(
                        title = "Cho thuê tại quầy",
                        subtitle = "Tạo đơn cho khách lẻ",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        highlighted = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickAction(1) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeQuickActionTile(
                        title = "Duyệt đơn online",
                        subtitle = "$pendingOrdersCount yêu cầu đang chờ",
                        icon = Icons.Default.AssignmentTurnedIn,
                        highlighted = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickAction(2) }
                    )
                    HomeQuickActionTile(
                        title = "Trả sách & hoàn cọc",
                        subtitle = "Nhận sách, tính phí phạt",
                        icon = Icons.Default.Autorenew,
                        highlighted = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickAction(3) }
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onQuickAction(0) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SageTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Tra cứu khách hàng", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("Tìm theo tên hoặc số điện thoại", fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onQuickAction(4) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SageTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Lịch sử giao dịch", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("Xem nhật ký thu cọc, trả sách, phí phạt", fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                    }
                }
            }
        }

        // Đơn online chờ duyệt
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Đơn online chờ duyệt", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(
                    text = "Xem cả $pendingOrdersCount đơn",
                    fontSize = 12.sp,
                    color = ForestGreen,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onQuickAction(2) }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                onlineOrders.filter { it.status == OrderStatus.CHO_DUYET }.take(2).forEach { order ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOrderDetail(order.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${order.id} · ${order.customerName}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${order.books.size} cuốn · Ngày đặt ${order.createdAt}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            HomePill(text = "Chờ duyệt", bg = AmberBg, fg = AmberText)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                        }
                    }
                }
            }
        }

        // Nhắc trả sách
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Nhắc trả sách", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(
                    text = "Xem tất cả",
                    fontSize = 12.sp,
                    color = ForestGreen,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onOpenReturnTab() }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (selectedNoticeTab == 0) SageTint else CardWhite,
                    border = BorderStroke(1.dp, if (selectedNoticeTab == 0) ForestGreen else SoftBorder),
                    modifier = Modifier.clickable { selectedNoticeTab = 0 }
                ) {
                    Text(
                        text = "$dueTodayCount đơn đến hạn hôm nay",
                        color = if (selectedNoticeTab == 0) ForestGreen else TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (selectedNoticeTab == 1) AmberBg else CardWhite,
                    border = BorderStroke(1.dp, if (selectedNoticeTab == 1) AmberText else SoftBorder),
                    modifier = Modifier.clickable { selectedNoticeTab = 1 }
                ) {
                    Text(
                        text = "$overdueCount đơn quá hạn",
                        color = if (selectedNoticeTab == 1) AmberText else TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                returnLoans.filter { if (selectedNoticeTab == 0) it.overdueDays == 0 else it.overdueDays > 0 }.forEach { loan ->
                    val isLate = loan.overdueDays > 0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenReturnTab() }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(loan.customerName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    text = "${loan.loanCode} · Hẹn trả ${loan.dueDate}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            HomePill(
                                text = if (loan.isReturned) "Đã hoàn tất" else if (isLate) "Trễ ${loan.overdueDays} ngày" else "Hôm nay",
                                bg = if (loan.isReturned) Color(0xFFECEFF1) else if (isLate) AmberBg else SageTint,
                                fg = if (loan.isReturned) TextSecondary else if (isLate) AmberText else ForestGreen
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Đăng xuất ca làm việc", color = TextSecondary)
            }
        }
    }
}

@Composable
private fun HomeQuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardWhite,
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) ForestGreen else SoftBorder
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (highlighted) ForestGreen else SageTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (highlighted) Color.White else ForestGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
            Text(subtitle, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun HomePill(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(text = text, color = fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
