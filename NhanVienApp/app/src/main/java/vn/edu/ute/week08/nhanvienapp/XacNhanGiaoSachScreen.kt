package vn.edu.ute.week08.nhanvienapp

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun XacNhanGiaoSachScreen(
    order: OnlineOrder,
    onBack: () -> Unit,
    onConfirmHandover: () -> Unit
) {
    var c1 by remember { mutableStateOf(false) }
    var c2 by remember { mutableStateOf(false) }
    var c3 by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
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
                Text("Xác Nhận Giao Sách", style = MaterialTheme.typography.titleMedium)
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SageTint,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Khách nhận: ${order.customerName}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = ForestGreenDark)
                    Text("Đơn ${order.id} • Số lượng: ${order.books.size} cuốn sách", fontSize = 12.sp, color = ForestGreenDark)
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
                    Text("Checklist kiểm tra trước khi bàn giao:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { c1 = !c1 }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = c1, onCheckedChange = { c1 = it }, colors = CheckboxDefaults.colors(checkedColor = ForestGreen))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sách nguyên vẹn, không rách bìa, không ố bẩn.", fontSize = 12.sp, color = TextPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { c2 = !c2 }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = c2, onCheckedChange = { c2 = it }, colors = CheckboxDefaults.colors(checkedColor = ForestGreen))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Đã đối chiếu sách với đơn thuê.", fontSize = 12.sp, color = TextPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { c3 = !c3 }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = c3, onCheckedChange = { c3 = it }, colors = CheckboxDefaults.colors(checkedColor = ForestGreen))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Khách hàng đã kiểm tra và đồng ý nhận sách.", fontSize = 12.sp, color = TextPrimary)
                    }
                }
            }
        }
        item {
            Text("Ghi chú tình trạng sách ban đầu:", fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Số tiền còn cần xác nhận: ${formatVnd((order.payable-order.paidAmount).coerceAtLeast(0L))}", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = order.customerName,
                        fontStyle = FontStyle.Italic,
                        fontSize = 22.sp,
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Chỉ xác nhận sau khi đã nhận tiền và giao sách.", fontSize = 11.sp, color = TextSecondary)
                }
            }
        }
        item {
            Button(
                onClick = onConfirmHandover,
                enabled = c1 && c2 && c3,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Text("Xác Nhận Thu Tiền & Giao Sách", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
