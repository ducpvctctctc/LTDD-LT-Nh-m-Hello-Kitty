package vn.edu.ute.week08.nhanvienapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun XacThucOTPScreen(
    targetEmail: String,
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    val currentOtp = remember { NhanVienRepository.currentOtp.ifEmpty { "123456" } }
    val digits = remember {
        val initialDigits = currentOtp.padStart(6, '0').take(6).map { it.toString() }
        mutableStateListOf(*initialDigits.toTypedArray())
    }
    var secondsLeft by remember { mutableIntStateOf(114) }
    var errorText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val timerText = String.format(Locale.US, "%02d:%02ds", mins, secs)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = CardWhite,
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier
                    .size(38.dp)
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
            Spacer(modifier = Modifier.width(12.dp))
            Text("Xác Thực Mã OTP", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SageTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Sms,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("Nhập Mã Xác Nhận", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Mã gồm 6 chữ số đã gửi đến:\n$targetEmail",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                for (i in 0 until 6) {
                    OutlinedTextField(
                        value = digits[i],
                        onValueChange = { raw ->
                            val cleaned = raw.filter { it.isDigit() }.takeLast(1)
                            digits[i] = cleaned
                        },
                        modifier = Modifier
                            .width(46.dp)
                            .height(56.dp),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CardWhite,
                            unfocusedContainerColor = CardWhite,
                            focusedBorderColor = ForestGreen,
                            unfocusedBorderColor = ForestGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Text("Mã có hiệu lực trong: ", fontSize = 13.sp, color = TextSecondary)
                Text(timerText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text("Không nhận được mã? ", fontSize = 13.sp, color = TextSecondary)
                Text(
                    text = "Gửi lại mã mới",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen,
                    modifier = Modifier.clickable { secondsLeft = 114 }
                )
            }

            if (errorText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorText!!, color = DangerText, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = {
                    val entered = digits.joinToString("")
                    if (entered == NhanVienRepository.currentOtp) {
                        onVerified()
                    } else {
                        errorText = "Mã OTP nhập vào không chính xác!"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Text("Xác Nhận & Tiếp Tục", fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
    }
}
