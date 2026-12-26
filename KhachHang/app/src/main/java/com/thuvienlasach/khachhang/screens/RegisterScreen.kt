package com.thuvienlasach.khachhang.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val XanhLa = Color(0xFF176854)
private val XanhDam = Color(0xFF124D3D)
private val NenKem = Color(0xFFF6F8F4)

@Composable
fun RegisterScreen(
    onRegister: (String, String, String, String) -> Unit,
    onBackToLogin: () -> Unit,
    onBrowse: () -> Unit
) {
    var hoTen by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var soDienThoai by rememberSaveable {
        mutableStateOf("")
    }

    var matKhau by rememberSaveable {
        mutableStateOf("")
    }

    var xacNhanMatKhau by rememberSaveable {
        mutableStateOf("")
    }

    var hienMatKhau by rememberSaveable {
        mutableStateOf(false)
    }

    var thongBaoLoi by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NenKem)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            shape = CircleShape,
            color = XanhLa.copy(alpha = 0.1f),
            modifier = Modifier.size(76.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = "Thư viện Lá Sách",
                    tint = XanhLa,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "THƯ VIỆN LÁ SÁCH",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = XanhDam,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Bắt đầu hành trình đọc sách của bạn",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Tạo tài khoản mới",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = XanhDam,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Điền thông tin để trở thành độc giả Lá Sách",
            color = Color.Gray,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = hoTen,
            onValueChange = { hoTen = it },
            label = { Text("Họ và tên") },
            placeholder = { Text("Nhập họ và tên") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = XanhLa
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            placeholder = { Text("example@gmail.com") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = XanhLa
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = soDienThoai,
            onValueChange = { soDienThoai = it },
            label = { Text("Số điện thoại (không bắt buộc)") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = XanhLa
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = matKhau,
            onValueChange = { matKhau = it },
            label = { Text("Mật khẩu") },
            placeholder = { Text("Tối thiểu 8 ký tự") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = XanhLa
                )
            },
            singleLine = true,
            visualTransformation = if (hienMatKhau)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(
                    onClick = {
                        hienMatKhau = !hienMatKhau
                    }
                ) {
                    Icon(
                        imageVector = if (hienMatKhau) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (hienMatKhau) "Ẩn mật khẩu" else "Hiện mật khẩu",
                        tint = Color.Gray
                    )
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = xacNhanMatKhau,
            onValueChange = { xacNhanMatKhau = it },
            label = { Text("Xác nhận mật khẩu") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = XanhLa
                )
            },
            singleLine = true,
            visualTransformation = if (hienMatKhau)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (thongBaoLoi.isNotEmpty()) {
            Text(
                text = thongBaoLoi,
                color = Color(0xFFC62828),
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                thongBaoLoi = ""

                val emailHopLe =
                    android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.trim())
                        .matches()

                when {
                    hoTen.trim().length < 2 -> {
                        thongBaoLoi = "Họ tên phải có ít nhất 2 ký tự"
                    }

                    !emailHopLe -> {
                        thongBaoLoi = "Email không đúng định dạng"
                    }

                    soDienThoai.isNotBlank() &&
                            !soDienThoai.matches(
                                Regex("^[0-9]{10,11}$")
                            ) -> {
                        thongBaoLoi = "Số điện thoại phải có 10–11 chữ số"
                    }

                    matKhau.length < 8 -> {
                        thongBaoLoi = "Mật khẩu phải có ít nhất 8 ký tự"
                    }

                    matKhau != xacNhanMatKhau -> {
                        thongBaoLoi = "Mật khẩu xác nhận không khớp"
                    }

                    else -> {
                        onRegister(
                            hoTen.trim(),
                            email.trim(),
                            soDienThoai.trim(),
                            matKhau
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = XanhLa
            )
        ) {
            Icon(
                imageVector = Icons.Default.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Đăng ký tài khoản",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Đã có tài khoản?",
                color = Color.Gray,
                fontSize = 13.sp
            )

            TextButton(
                onClick = onBackToLogin
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Login,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = XanhLa
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Đăng nhập",
                    color = XanhLa,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedButton(
            onClick = onBrowse,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = XanhLa,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Tiếp tục xem sách không cần đăng nhập", color = XanhLa)
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Lá Sách – Nơi mỗi cuốn sách là một hành trình",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}