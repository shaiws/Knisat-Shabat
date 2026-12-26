package com.shaiws.shabbat.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection

/** Colors of the approved design that Material's scheme has no slot for. */
data class Extra(
    val hero: Color, val onHero: Color, val heroVar: Color, val heroBox: Color, val warm: Color,
    val card: Color, val tint: Color, val tableHead: Color, val selected: Color, val heading: Color,
)

private val lightExtra = Extra(
    hero = Color(0xFF1D3A6E), onHero = Color.White, heroVar = Color(0xFFC3D0EC), heroBox = Color(0xFF2C4A82),
    warm = Color(0xFFFFC978), card = Color.White, tint = Color(0xFFE7F3FD), tableHead = Color(0xFF1565C0),
    selected = Color(0xFFFFF4DE), heading = Color(0xFF0D47A1),
)
private val darkExtra = Extra(
    hero = Color(0xFF1C325C), onHero = Color(0xFFF3F5FF), heroVar = Color(0xFFB8C6E4), heroBox = Color(0xFF29426F),
    warm = Color(0xFFFFC978), card = Color(0xFF191E29), tint = Color(0xFF1F2D47), tableHead = Color(0xFFA9CBFF),
    selected = Color(0xFF3A2F17), heading = Color(0xFF9CC2FF),
)

val LocalExtra = staticCompositionLocalOf { lightExtra }

/** Frank Ruhl Libre (SIL Open Font License) for the parasha names and screen titles. */
val Serif = FontFamily(Font(R.font.frank_ruhl_bold, FontWeight.Bold), Font(R.font.frank_ruhl_black, FontWeight.Black))

@Composable
fun ShabbatTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (dark) darkColorScheme(
        primary = Color(0xFFA9C7FA), onPrimary = Color(0xFF0E2A55), background = Color(0xFF0F1218),
        surface = Color(0xFF0F1218), onBackground = Color(0xFFE7E9F0), onSurface = Color(0xFFE7E9F0),
        onSurfaceVariant = Color(0xFFAEB5C6), outlineVariant = Color(0xFF2A3040),
        surfaceContainerHigh = Color(0xFF232836), surfaceContainerHighest = Color(0xFF2A3040),
    ) else lightColorScheme(
        primary = Color(0xFF1251A8), onPrimary = Color.White, background = Color.White,
        surface = Color.White, onBackground = Color(0xFF1B1D22), onSurface = Color(0xFF1B1D22),
        onSurfaceVariant = Color(0xFF5A606C), outlineVariant = Color(0xFFE6E9F0),
        surfaceContainerHigh = Color(0xFFFBFCFF), surfaceContainerHighest = Color(0xFFEDF0F6),
    )
    // The app is Hebrew, so it reads right to left whatever the phone's language is.
    CompositionLocalProvider(LocalExtra provides if (dark) darkExtra else lightExtra, LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = colors) {
            CompositionLocalProvider(LocalContentColor provides colors.onBackground, content = content)
        }
    }
}
