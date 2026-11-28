package com.hazards.xunan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = BrandBlueDark,
    onPrimary = OnBrandBlueDark,
    primaryContainer = BlueContainerDark,
    onPrimaryContainer = OnBlueContainerDark,
    secondary = BrandTealDark,
    onSecondary = Color(0xFF004D40),
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = OnTealContainerDark,
    tertiary = BrandOrangeDark,
    onTertiary = Color(0xFFE65100),
    tertiaryContainer = OrangeContainerDark,
    onTertiaryContainer = OnOrangeContainerDark,
    error = ErrorRedDark,
    onError = Color(0xFF690000),
    errorContainer = Color(0xFF8E0000),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF121212),
    onBackground = Color(0xFFE1E1E1),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFE1E1E1),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F99)
)

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = OnBrandBlue,
    primaryContainer = BlueContainer,
    onPrimaryContainer = OnBlueContainer,
    secondary = BrandTeal,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = TealContainer,
    onSecondaryContainer = OnTealContainer,
    tertiary = BrandOrange,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = OrangeContainer,
    onTertiaryContainer = OnOrangeContainer,
    error = ErrorRed,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF690000),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFEEEEF2),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E)
)

// 按钮胶囊半径=20dp（M3按钮高度40dp的一半），卡片/芯片等控件圆角统一取此值
private val UnifiedRadius = 20.dp

private val XunanShapes = Shapes(
    extraSmall = CircleShape,
    small = RoundedCornerShape(UnifiedRadius),
    medium = RoundedCornerShape(UnifiedRadius),
    large = RoundedCornerShape(UnifiedRadius),
    extraLarge = RoundedCornerShape(UnifiedRadius)
)

@Composable
fun XunanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = XunanShapes,
        content = content
    )
}
