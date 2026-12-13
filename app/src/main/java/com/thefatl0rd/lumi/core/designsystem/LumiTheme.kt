package com.thefatl0rd.lumi.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thefatl0rd.lumi.core.model.ThemeSelection

@Immutable
data class LumiColorTokens(
    val isDark: Boolean,
    val backgroundDeep: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentSeafoam: Color,
    val accentLavender: Color,
    val accentCoral: Color,
    val bulbGold: Color,
    val statusOnContainer: Color,
    val statusOnContent: Color,
    val statusOffContainer: Color,
    val statusOffContent: Color,
    val statusWarningContainer: Color,
    val statusWarningContent: Color,
    val statusErrorContainer: Color,
    val statusErrorContent: Color,
    val borderSubtle: Color,
    val focusRing: Color
)

object LumiPalettes {
    val MidnightMint = LumiColorTokens(
        isDark = true,
        backgroundDeep = Color(0xFF171923),
        surfaceCard = Color(0xFF242333),
        surfaceElevated = Color(0xFF2E2D40),
        textPrimary = Color(0xFFF5F1EA),
        textSecondary = Color(0xFFA8AAB8),
        accentSeafoam = Color(0xFF9BE7D0),
        accentLavender = Color(0xFFBBA7F5),
        accentCoral = Color(0xFFF5A7B5),
        bulbGold = Color(0xFFF5D58A),
        statusOnContainer = Color(0xFF233834),
        statusOnContent = Color(0xFF9BE7D0),
        statusOffContainer = Color(0xFF242333),
        statusOffContent = Color(0xFFD7D9E4),
        statusWarningContainer = Color(0xFF3A3022),
        statusWarningContent = Color(0xFFF5D58A),
        statusErrorContainer = Color(0xFF3D242C),
        statusErrorContent = Color(0xFFF5A7B5),
        borderSubtle = Color(0xFF3B3A4F),
        focusRing = Color(0xFFBBA7F5)
    )

    val LavenderDream = LumiColorTokens(
        isDark = true,
        backgroundDeep = Color(0xFF1B1829),
        surfaceCard = Color(0xFF29243B),
        surfaceElevated = Color(0xFF342E4B),
        textPrimary = Color(0xFFF6F2FA),
        textSecondary = Color(0xFFB5AEC9),
        accentSeafoam = Color(0xFFA7E9D7),
        accentLavender = Color(0xFFCBB8FA),
        accentCoral = Color(0xFFF5B2C2),
        bulbGold = Color(0xFFF7DC99),
        statusOnContainer = Color(0xFF2B2848),
        statusOnContent = Color(0xFFCBB8FA),
        statusOffContainer = Color(0xFF29243B),
        statusOffContent = Color(0xFFE0DAEE),
        statusWarningContainer = Color(0xFF3E3326),
        statusWarningContent = Color(0xFFF7DC99),
        statusErrorContainer = Color(0xFF422632),
        statusErrorContent = Color(0xFFF5B2C2),
        borderSubtle = Color(0xFF453E60),
        focusRing = Color(0xFFA7E9D7)
    )

    val WarmCream = LumiColorTokens(
        isDark = false,
        backgroundDeep = Color(0xFFFAF6EF),
        surfaceCard = Color(0xFFE8EAF2),
        surfaceElevated = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF1D202B),
        textSecondary = Color(0xFF54586A),
        accentSeafoam = Color(0xFF1F7A65),
        accentLavender = Color(0xFF5D46A8),
        accentCoral = Color(0xFFB3445C),
        bulbGold = Color(0xFFE5A93B),
        statusOnContainer = Color(0xFFDDF3EC),
        statusOnContent = Color(0xFF155748),
        statusOffContainer = Color(0xFFE8EAF2),
        statusOffContent = Color(0xFF2C3040),
        statusWarningContainer = Color(0xFFFAECD0),
        statusWarningContent = Color(0xFF6E4B0A),
        statusErrorContainer = Color(0xFFFBE2E7),
        statusErrorContent = Color(0xFF8A233A),
        borderSubtle = Color(0xFFCBD0DF),
        focusRing = Color(0xFF5D46A8)
    )

    val SoftMonochrome = LumiColorTokens(
        isDark = true,
        backgroundDeep = Color(0xFF16181D),
        surfaceCard = Color(0xFF23262E),
        surfaceElevated = Color(0xFF2D313B),
        textPrimary = Color(0xFFF2F3F5),
        textSecondary = Color(0xFFA6AAB4),
        accentSeafoam = Color(0xFFD8DCE3),
        accentLavender = Color(0xFFC2C7D1),
        accentCoral = Color(0xFFE4BAC2),
        bulbGold = Color(0xFFECE2C6),
        statusOnContainer = Color(0xFF2F343E),
        statusOnContent = Color(0xFFF2F3F5),
        statusOffContainer = Color(0xFF23262E),
        statusOffContent = Color(0xFFD2D5DC),
        statusWarningContainer = Color(0xFF38342A),
        statusWarningContent = Color(0xFFECE2C6),
        statusErrorContainer = Color(0xFF3D292E),
        statusErrorContent = Color(0xFFE4BAC2),
        borderSubtle = Color(0xFF3E4350),
        focusRing = Color(0xFFF2F3F5)
    )

    fun forSelection(selection: ThemeSelection): LumiColorTokens = when (selection) {
        ThemeSelection.MIDNIGHT_MINT -> MidnightMint
        ThemeSelection.LAVENDER_DREAM -> LavenderDream
        ThemeSelection.WARM_CREAM -> WarmCream
        ThemeSelection.SOFT_MONOCHROME -> SoftMonochrome
    }
}

val LocalLumiColors = staticCompositionLocalOf { LumiPalettes.MidnightMint }

object LumiDimens {
    val MinTouchTarget = 48.dp
    val ScreenPaddingHorizontal = 20.dp
    val ScreenPaddingVertical = 16.dp
    val CardCornerRadius = 20.dp
    val PillCornerRadius = 24.dp
    val MaxContentWidth = 560.dp
    val IconSize = 24.dp
}

private val LumiTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.5.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

private val LumiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun LumiTheme(
    themeSelection: ThemeSelection = ThemeSelection.MIDNIGHT_MINT,
    content: @Composable () -> Unit
) {
    val tokens = LumiPalettes.forSelection(themeSelection)
    val colorScheme = if (tokens.isDark) {
        darkColorScheme(
            primary = tokens.accentSeafoam,
            onPrimary = tokens.backgroundDeep,
            secondary = tokens.accentLavender,
            onSecondary = tokens.backgroundDeep,
            tertiary = tokens.accentCoral,
            background = tokens.backgroundDeep,
            onBackground = tokens.textPrimary,
            surface = tokens.surfaceCard,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceElevated,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.borderSubtle,
            error = tokens.statusErrorContent,
            onError = tokens.backgroundDeep
        )
    } else {
        lightColorScheme(
            primary = tokens.accentSeafoam,
            onPrimary = Color.White,
            secondary = tokens.accentLavender,
            onSecondary = Color.White,
            tertiary = tokens.accentCoral,
            background = tokens.backgroundDeep,
            onBackground = tokens.textPrimary,
            surface = tokens.surfaceCard,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceElevated,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.borderSubtle,
            error = tokens.statusErrorContent,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalLumiColors provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LumiTypography,
            shapes = LumiShapes,
            content = content
        )
    }
}
