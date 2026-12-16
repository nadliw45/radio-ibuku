package id.web.ibuku.radio

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** 8 palet aksen Material You (terang, gelap, wadah terang, wadah gelap). */
data class Palet(val nama: String, val terang: Color, val gelap: Color, val wadahTerang: Color, val wadahGelap: Color)

val PALET = listOf(
    Palet("Mint", Color(0xFF0F766E), Color(0xFF7FD1C0), Color(0xFFD9F2EC), Color(0xFF173B36)),
    Palet("Kuning", Color(0xFF8A6D00), Color(0xFFF2C94C), Color(0xFFFFF0C2), Color(0xFF3D3200)),
    Palet("Peach", Color(0xFF9A4A1F), Color(0xFFFFB59A), Color(0xFFFFE3D6), Color(0xFF40241A)),
    Palet("Ungu", Color(0xFF5B4CAD), Color(0xFFC4B5FD), Color(0xFFE6E0FF), Color(0xFF2E2752)),
    Palet("Biru", Color(0xFF1565C0), Color(0xFF90CAF9), Color(0xFFDCEEFF), Color(0xFF17334D)),
    Palet("Hijau", Color(0xFF2E7D32), Color(0xFFA5D6A7), Color(0xFFDFF2E0), Color(0xFF1E3A22)),
    Palet("Pink", Color(0xFFAD1457), Color(0xFFF8BBD0), Color(0xFFFFE0EC), Color(0xFF40202E)),
    Palet("Cokelat", Color(0xFF7A4A12), Color(0xFFFFCC99), Color(0xFFFFEBD6), Color(0xFF3D2A17)),
)

@Composable
fun RadioTheme(tema: String, paletIdx: Int, content: @Composable () -> Unit) {
    val gelap = when (tema) {
        "gelap" -> true
        "terang" -> false
        else -> isSystemInDarkTheme()
    }
    val p = PALET[paletIdx.coerceIn(0, PALET.lastIndex)]
    val scheme = if (gelap) darkColorScheme(
        primary = p.gelap,
        onPrimary = Color(0xFF0B1F1C),
        primaryContainer = p.wadahGelap,
        onPrimaryContainer = p.gelap,
        secondary = p.gelap,
        background = Color(0xFF101014),
        onBackground = Color(0xFFF2EFE9),
        surface = Color(0xFF17171C),
        onSurface = Color(0xFFF2EFE9),
        surfaceVariant = Color(0xFF232329),
        onSurfaceVariant = Color(0xFFB9B4AA),
        outline = Color(0xFF3A3A42),
    ) else lightColorScheme(
        primary = p.terang,
        onPrimary = Color.White,
        primaryContainer = p.wadahTerang,
        onPrimaryContainer = p.terang,
        secondary = p.terang,
        background = Color(0xFFF6F1E7),
        onBackground = Color(0xFF1D1A14),
        surface = Color(0xFFFFFCF4),
        onSurface = Color(0xFF1D1A14),
        surfaceVariant = Color(0xFFEFE7D8),
        onSurfaceVariant = Color(0xFF6B6355),
        outline = Color(0xFFD8CDB8),
    )
    // Ikon/jam status bar ikut tema aplikasi, bukan tema sistem:
    // tema terang + ikon putih bikin jam kiri hilang di latar krem.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !gelap
                isAppearanceLightNavigationBars = !gelap
            }
        }
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(
            headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
            titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
            titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
            bodyMedium = TextStyle(fontSize = 14.sp),
            bodySmall = TextStyle(fontSize = 12.5.sp),
            labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
        ),
        content = content,
    )
}
