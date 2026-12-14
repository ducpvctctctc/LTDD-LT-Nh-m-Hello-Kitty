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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LichSuGiaoDichScreen(
    transactions: List<TransactionRecord>,
    onBack: () -> Unit
) {
    var filterIdx by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }

    val list = remember(transactions, filterIdx, query) {
        transactions.filter { tx ->
            val matchFilter = when (filterIdx) {
                1 -> tx.status == TxStatus.DANG_THUE || tx.status == TxStatus.CHO_GIAO
                2 -> tx.status == TxStatus.HOAN_TAT
                else -> true
            }
            val q = query.trim().removeAccents()
            val matchQuery = query.isBlank() ||
                    tx.code.removeAccents().contains(q, ignoreCase = true) ||
                    tx.customerName.removeAccents().contains(q, ignoreCase = true)
            matchFilter && matchQuery
        }
    }

    val activeCount = transactions.count { it.status == TxStatus.DANG_THUE || it.status == TxStatus.CHO_GIAO }
    val completedCount = transactions.count { it.status == TxStatus.HOAN_TAT }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sticky Header & Search Bar & Chips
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
                    Text("Lịch Sử Giao Dịch", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Tìm theo mã đơn hoặc tên khách...", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = SoftBorder
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Tất cả (${transactions.size})",
                        "Đang thuê ($activeCount)",
                        "Đã hoàn tất ($completedCount)"
                    ).forEachIndexed { i, label ->
                        val active = filterIdx == i
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) ForestGreen else CardWhite,
                            border = BorderStroke(1.dp, if (active) ForestGreen else SoftBorder),
                            modifier = Modifier.clickable { filterIdx = i }
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (list.isEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Không có giao dịch nào phù hợp",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
            items(list.size) { idx ->
                val tx = list[idx]
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tx.code, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        when (tx.status) {
                                            TxStatus.CHO_GIAO -> AmberBg
                                            TxStatus.DANG_THUE -> SageTint
                                            TxStatus.HOAN_TAT -> Color(0xFFECEFF1)
                                            TxStatus.QUA_HAN, TxStatus.DA_HUY -> DangerBg
                                        }
                                    )
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = tx.status.label,
                                    color = when (tx.status) {
                                        TxStatus.CHO_GIAO -> AmberText
                                        TxStatus.DANG_THUE -> ForestGreen
                                        TxStatus.HOAN_TAT -> TextSecondary
                                        TxStatus.QUA_HAN, TxStatus.DA_HUY -> DangerText
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(tx.timeText, fontSize = 11.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Khách: ${tx.customerName} (${tx.bookCount} cuốn)", fontSize = 13.sp)
                            Text(
                                text = tx.amountText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (tx.isPenalty) DangerText else ForestGreen
                            )
                        }
                    }
                }
            }
        }
    }
}
}
