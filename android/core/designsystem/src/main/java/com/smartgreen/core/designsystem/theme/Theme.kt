package com.smartgreen.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Brand tokens. Change here to re-skin every screen. */
object SgColors {
    val Terracotta = Color(0xFFC4785A)
    val TerracottaDeep = Color(0xFFA35C42)
    val TerracottaSoft = Color(0xFFFBEDE6)
    val Cream = Color(0xFFF8F9FA)
    val Ink = Color(0xFF212529)
    val InkMute = Color(0xFF5F6670)
    val InkFaint = Color(0xFF9AA0A6)
    val Divider = Color(0xFFE7E9EC)
    val Leaf = Color(0xFF1B8A4B)
    val LeafSoft = Color(0xFFE6F4EC)
    val Forest = Color(0xFF123A2C)
    val ForestLight = Color(0xFF1F5A44)
    val Amber = Color(0xFFF5B83D)
    val AmberSoft = Color(0xFFFFF4D6)
    val Mint = Color(0xFFE9F6F0)
    val Sky = Color(0xFFEAF2FF)
    val Link = Color(0xFF1F56C7)
    val PromoTile = Color(0xFFB4532F)
    val Star = Color(0xFFF5A623)

    val HeroGradient = Brush.verticalGradient(listOf(Forest, ForestLight))
    val AccountGradient = Brush.linearGradient(listOf(TerracottaDeep, Terracotta, Color(0xFFD9967A)))
    val MartGradient = Brush.verticalGradient(listOf(Mint, Color.White))
}

private val SgColorScheme = lightColorScheme(
    primary = SgColors.Terracotta,
    onPrimary = Color.White,
    secondary = SgColors.Leaf,
    onSecondary = Color.White,
    background = SgColors.Cream,
    onBackground = SgColors.Ink,
    surface = Color.White,
    onSurface = SgColors.Ink,
    surfaceVariant = Color(0xFFF1F3F5),
    onSurfaceVariant = SgColors.InkMute,
    outline = SgColors.Divider,
)

private val SgTypography = Typography(
    headlineLarge = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold),
    bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold),
    labelSmall = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp),
)

@Composable
fun SmartGreenTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SgColorScheme, typography = SgTypography, content = content)
}
