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
                var route by remember { mutableStateOf(NhanVienRoute.LOGIN) }
                var staffId by remember { mutableStateOf("NV-HCM-012") }
                val branch by remember { mutableStateOf(SampleNhanVienData.branches.first()) }
                var resetEmail by remember { mutableStateOf("nguyenvanan@gmail.com") }

                when (route) {
                    NhanVienRoute.LOGIN -> NhanVienLoginScreen(
                        staffId = staffId,
                        onStaffIdChange = { staffId = it },
                        onEnterShift = { id ->
                            staffId = id
                            route = NhanVienRoute.MAIN
                        },
                        onOpenForgotPassword = { route = NhanVienRoute.FORGOT_PASSWORD }
                    )

                    NhanVienRoute.FORGOT_PASSWORD -> ForgotPasswordScreen(
                        onBack = { route = NhanVienRoute.LOGIN },
                        onSendOtp = { email ->
                            resetEmail = email
                            route = NhanVienRoute.OTP_VERIFY
                        }
                    )

                    NhanVienRoute.OTP_VERIFY -> OtpVerifyScreen(
                        targetEmail = resetEmail,
                        onBack = { route = NhanVienRoute.FORGOT_PASSWORD },
                        onVerified = { route = NhanVienRoute.RESET_PASSWORD }
                    )

                    NhanVienRoute.RESET_PASSWORD -> ResetPasswordScreen(
                        onBack = { route = NhanVienRoute.OTP_VERIFY },
                        onPasswordUpdated = { route = NhanVienRoute.LOGIN }
                    )

                    NhanVienRoute.MAIN -> NhanVienMainScreen(
                        staffId = staffId,
                        branch = branch,
                        onLogout = { route = NhanVienRoute.LOGIN }
                    )
                }
            }
        }
    }
}
