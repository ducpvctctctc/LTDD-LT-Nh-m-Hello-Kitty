package vn.edu.ute.week08.nhanvienapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ForestGreen = Color(0xFF1F4E2B)
val ForestGreenDark = Color(0xFF163A1F)
val SageTint = Color(0xFFE5F1E7)
val CreamBackground = Color(0xFFF9F8F2)
val CardWhite = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFE4E7E2)
val TextPrimary = Color(0xFF18221A)
val TextSecondary = Color(0xFF637066)
val AmberBg = Color(0xFFFFF4D8)
val AmberText = Color(0xFF9A6700)
val DangerBg = Color(0xFFFDECEC)
val DangerText = Color(0xFFC62828)
val InfoBg = Color(0xFFEAF2FF)
val InfoText = Color(0xFF1E56A0)

private val LaSachLightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = SageTint,
    onPrimaryContainer = ForestGreenDark,
    secondary = ForestGreenDark,
    onSecondary = Color.White,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = CreamBackground,
    onSurfaceVariant = TextSecondary,
    outline = SoftBorder,
    error = DangerText,
    onError = Color.White
)

val LaSachTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        color = TextSecondary
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun LaSachTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LaSachLightColors,
        typography = LaSachTypography,
        content = content
    )
}
