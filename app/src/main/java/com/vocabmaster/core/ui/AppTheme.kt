package com.vocabmaster.core.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Bang mau kieu dashboard toi (theo mau thiet ke tren Google AI Studio):
// nen navy dam, the xanh navy nhat, diem nhan indigo
val MauNen = Color(0xFF0A0F24)
val MauNenToi = Color(0xFF060919)
val MauThe = Color(0xFF151B33)
val MauThePhu = Color(0xFF1E2749)
val MauTheGradCuoi = Color(0xFF1A2342)
val MauTheGradIndigo = Color(0xFF1E1B4B)
val MauTheGradFlashcard = Color(0xFF192244)
val MauChinh = Color(0xFF6366F1)
val MauTimDam = Color(0xFF4F46E5)
val MauTimViolet = Color(0xFF7C3AED)
val MauTimNhat = Color(0xFF818CF8)
val MauChinhNhat = Color(0xFFA5B4FC)
val MauXanhLa = Color(0xFF34D399)
val MauXanhDuong = Color(0xFF38BDF8)
val MauVang = Color(0xFFFBBF24)
val MauDo = Color(0xFFEF4444)
val MauHongDo = Color(0xFFF43F5E)
val MauHongNhat = Color(0xFFFDA4AF)
val MauChuPhu = Color(0xFF94A3B8)
val MauVien = Color(0xFF2E3A5F)

private val AppColorScheme = darkColorScheme(
    primary = MauChinh,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2A2A5E),
    onPrimaryContainer = Color.White,
    secondary = MauXanhDuong,
    onSecondary = MauNen,
    tertiary = MauXanhLa,
    onTertiary = MauNen,
    background = MauNen,
    onBackground = Color.White,
    surface = MauThe,
    onSurface = Color.White,
    surfaceVariant = MauThePhu,
    onSurfaceVariant = Color.White,
    outline = MauVien,
    error = MauDo
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun VocabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        shapes = AppShapes,
        content = content
    )
}
