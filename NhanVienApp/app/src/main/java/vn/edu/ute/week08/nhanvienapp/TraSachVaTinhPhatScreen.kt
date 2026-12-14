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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
fun TraSachVaTinhPhatScreen(
    loans: List<ReturnLoanItem>,
    onConfirmReturn: (String, Long, Long) -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    var search by remember { mutableStateOf("") }
    var selectedFilterIdx by remember { mutableIntStateOf(0) }
    var expandedLoanCode by remember { mutableStateOf(loans.firstOrNull()?.loanCode ?: "") }

    val filteredLoans = remember(loans, search, selectedFilterIdx) {
        loans.filter { loan ->
            val matchFilter = when (selectedFilterIdx) {
                1 -> !loan.isReturned && loan.overdueDays == 0
                2 -> !loan.isReturned && loan.overdueDays > 0
                3 -> loan.isReturned
                else -> true
            }
            val q = search.trim().removeAccents()
            val matchSearch = search.isBlank() ||
                    loan.loanCode.removeAccents().contains(q, ignoreCase = true) ||
                    loan.customerPhone.contains(q, ignoreCase = true) ||
                    loan.customerName.removeAccents().contains(q, ignoreCase = true) ||
                    loan.bookTitle.removeAccents().contains(q, ignoreCase = true)
            matchFilter && matchSearch
        }
    }

    val dueTodayCount = loans.count { !it.isReturned && it.overdueDays == 0 }
    val overdueCount = loans.count { !it.isReturned && it.overdueDays > 0 }
    val completedCount = loans.count { it.isReturned }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sticky Header & Search & Category Filter Bar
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
                Text("Trả sách & tính phạt", style = MaterialTheme.typography.headlineMedium)
                Text("Nhận sách, kiểm tra và hoàn cọc cho khách.", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Mã đơn mượn / SĐT / Tên khách...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa",
                                modifier = Modifier.clickable { search = "" }
                            )
                        } else {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = TextSecondary)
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

                // Filter Tabs Bar
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "Tất cả (${loans.size})",
                        "Đến hạn ($dueTodayCount)",
                        "Quá hạn ($overdueCount)",
                        "Đã xong ($completedCount)"
                    ).forEachIndexed { i, label ->
                        val active = selectedFilterIdx == i
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) ForestGreen else CardWhite,
                            border = BorderStroke(1.dp, if (active) ForestGreen else SoftBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedFilterIdx = i }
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

        // Scrollable Loans List Below Header
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredLoans.isEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Không tìm thấy phiếu mượn nào phù hợp.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(filteredLoans.size) { index ->
                    val loan = filteredLoans[index]
                    val isExpanded = loan.loanCode == expandedLoanCode

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Loan Card Summary
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(
                                width = if (isExpanded) 1.5.dp else 1.dp,
                                color = if (isExpanded) ForestGreen else SoftBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedLoanCode = loan.loanCode }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(loan.loanCode, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (loan.isReturned) SageTint else if (loan.overdueDays > 0) AmberBg else SageTint)
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (loan.isReturned) "Đã hoàn tất" else if (loan.overdueDays > 0) "Trễ ${loan.overdueDays} ngày" else "Đúng hạn",
                                            color = if (loan.isReturned) ForestGreen else if (loan.overdueDays > 0) AmberText else ForestGreen,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Text("${loan.customerName} · ${loan.customerPhone}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("Ngày mượn", fontSize = 11.sp, color = TextSecondary)
                                        Text(loan.borrowDate, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    }
                                    Column {
                                        Text("Hẹn trả", fontSize = 11.sp, color = TextSecondary)
                                        Text(loan.dueDate, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    }
                                    Column {
                                        Text("Ngày trả", fontSize = 11.sp, color = TextSecondary)
                                        Text(loan.returnDate, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CreamBackground)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SageTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(loan.bookTitle, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text("${loan.bookAuthor} · Mã bản: ${loan.bookCode}", fontSize = 11.sp, color = TextSecondary)
                                        Text("1 cuốn · Tiền cọc: ${formatVnd(loan.depositCollected)}", fontSize = 11.sp, color = TextSecondary)
                                    }
                                }
                            }
                        }

                        // Expanded Interactive Return Inspector Form for THIS loan
                        if (isExpanded) {
                            LoanInspectorForm(
                                loan = loan,
                                onConfirmReturn = onConfirmReturn
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoanInspectorForm(
    loan: ReturnLoanItem,
    onConfirmReturn: (String, Long, Long) -> Unit
) {
    var isLate by remember(loan.loanCode) { mutableStateOf(loan.overdueDays > 0) }
    var lateDays by remember(loan.loanCode) { mutableIntStateOf(loan.overdueDays.coerceAtLeast(1)) }
    var conditionIndex by remember(loan.loanCode) { mutableIntStateOf(if (loan.overdueDays > 0) 2 else 0) }
    var note by remember(loan.loanCode) { mutableStateOf(if (loan.overdueDays > 0) "Thiếu trang 45-46, đã xác nhận với khách." else "Sách nguyên vẹn") }

    val (totalFine, refundAmount, lateFee) = calculateFineAndRefund(
        depositCollected = loan.depositCollected,
        isLate = isLate,
        lateDays = lateDays,
        conditionIndex = conditionIndex
    )
    val conditionFee = when (conditionIndex) {
        1 -> 15_000L
        2 -> 20_000L
        else -> 0L
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Tình trạng khi nhận
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, SoftBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Tình trạng khi nhận", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ReturnOptionTile(
                        label = "Đúng hạn",
                        selected = !isLate,
                        modifier = Modifier.weight(1f),
                        onClick = { isLate = false }
                    )
                    ReturnOptionTile(
                        label = "Trễ hạn - $lateDays ngày",
                        selected = isLate,
                        modifier = Modifier.weight(1f),
                        onClick = { isLate = true }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Kiểm tra sách thực tế", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ReturnOptionTile(
                        label = "Nguyên vẹn",
                        selected = conditionIndex == 0,
                        modifier = Modifier.weight(1f),
                        onClick = { conditionIndex = 0 }
                    )
                    ReturnOptionTile(
                        label = "Hỏng hóc · 15.000đ",
                        selected = conditionIndex == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { conditionIndex = 1 }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                ReturnOptionTile(
                    label = "Mất trang · 20.000 đ",
                    selected = conditionIndex == 2,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { conditionIndex = 2 }
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("Ghi chú tình trạng sách...", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // Phạt & Hoàn cọc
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
                    Text("Phạt & hoàn cọc", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(SageTint)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text("Tự động tính", color = ForestGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Cọc đã thu", fontSize = 12.sp, color = TextSecondary)
                    Text(formatVnd(loan.depositCollected), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
                if (isLate) {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Trễ hạn · $lateDays × 5.000 đ", fontSize = 12.sp, color = TextSecondary)
                        Text("-${formatVnd(lateFee)}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = DangerText)
                    }
                }
                if (conditionFee > 0) {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (conditionIndex == 1) "Sách hỏng hóc" else "Mất trang", fontSize = 12.sp, color = TextSecondary)
                        Text("-${formatVnd(conditionFee)}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = DangerText)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tổng tiền phạt", fontSize = 12.sp, color = TextSecondary)
                    Text(formatVnd(totalFine), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (totalFine > 0) DangerText else ForestGreen)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SoftBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Hoàn lại cho khách", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        text = formatVnd(refundAmount),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ForestGreen
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onConfirmReturn(loan.loanCode, totalFine, refundAmount) },
                    enabled = !loan.isReturned,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (loan.isReturned) "Đã hoàn tất trả sách" else "Xác nhận trả & hoàn ${formatVnd(refundAmount)}",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hoàn tiền mặt tại quầy · Sách chuyển sang kiểm tra.",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ReturnOptionTile(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) AmberBg.copy(alpha = 0.55f) else CardWhite,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AmberText else SoftBorder
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = AmberText),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
    }
}
