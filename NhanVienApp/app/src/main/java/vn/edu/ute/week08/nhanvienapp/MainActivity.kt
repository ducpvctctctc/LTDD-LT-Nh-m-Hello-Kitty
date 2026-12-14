package vn.edu.ute.week08.nhanvienapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LaSachTheme {
                var loggedIn by remember { mutableStateOf(false) }
                var email by remember { mutableStateOf("") }
                var staffId by remember { mutableStateOf("") }
                if (loggedIn) NhanVienMainScreen(staffId, "Thư viện Lá Sách", onLogout = {
                    NhanVienRepository.logout(); loggedIn = false
                }) else NhanVienLoginScreen(email, { email = it }, { id -> staffId = id; loggedIn = true }, {})

            }
        }
    }
}
