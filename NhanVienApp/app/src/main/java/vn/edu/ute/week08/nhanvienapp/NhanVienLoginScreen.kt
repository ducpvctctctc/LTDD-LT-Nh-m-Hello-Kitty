package vn.edu.ute.week08.nhanvienapp

import androidx.compose.runtime.Composable

@Composable
fun NhanVienLoginScreen(
    staffId: String,
    onStaffIdChange: (String) -> Unit,
    onEnterShift: (String) -> Unit,
    onOpenForgotPassword: () -> Unit
) {
    DangNhap_NhanVienScreen(
        staffId = staffId,
        onStaffIdChange = onStaffIdChange,
        onEnterShift = onEnterShift,
        onOpenForgotPassword = onOpenForgotPassword
    )
}

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onSendOtp: (String) -> Unit
) {
    QuenMatKhauScreen(
        onBack = onBack,
        onSendOtp = onSendOtp
    )
}

@Composable
fun OtpVerifyScreen(
    targetEmail: String,
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    XacThucOTPScreen(
        targetEmail = targetEmail,
        onBack = onBack,
        onVerified = onVerified
    )
}

@Composable
fun ResetPasswordScreen(
    onBack: () -> Unit,
    onPasswordUpdated: () -> Unit
) {
    DatLaiMatKhauScreen(
        onBack = onBack,
        onPasswordUpdated = onPasswordUpdated
    )
}
