package com.app.kiteworks.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.kiteworks.R

private val CrimsonPro = FontFamily(
    Font(R.font.crimson_pro_600, FontWeight.SemiBold),
    Font(R.font.crimson_pro_700, FontWeight.Bold),
)

private val Commissioner = FontFamily(
    Font(R.font.commissioner_400, FontWeight.Normal),
    Font(R.font.commissioner_500, FontWeight.Medium),
    Font(R.font.commissioner_600, FontWeight.SemiBold),
)

private val SourceCodePro = FontFamily(
    Font(R.font.source_code_pro_400, FontWeight.Normal),
    Font(R.font.source_code_pro_500, FontWeight.Medium),
)

object KiteworksType {
    val monoMd = TextStyle(
        fontFamily = SourceCodePro,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
    val monoSm = TextStyle(
        fontFamily = SourceCodePro,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 14.sp,
    )
}

private val KiteworksTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = CrimsonPro,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = CrimsonPro,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = CrimsonPro,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = CrimsonPro,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = Commissioner,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = CrimsonPro,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = Commissioner,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = Commissioner,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = Commissioner,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = Commissioner,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = Commissioner,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = Commissioner,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = Commissioner,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
    ),
)

private val KiteworksShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Immutable
data class KiteworksColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF972B16),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB8432B),
    onPrimaryContainer = Color(0xFFFFE6E1),
    secondary = Color(0xFF515F74),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E3FD),
    onSecondaryContainer = Color(0xFF3A485C),
    tertiary = Color(0xFF005971),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF007391),
    onTertiaryContainer = Color(0xFFD0F0FF),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFFCF9F4),
    onBackground = Color(0xFF1C1C19),
    surface = Color(0xFFFCF9F4),
    onSurface = Color(0xFF1C1C19),
    surfaceVariant = Color(0xFFFCDBD4),
    onSurfaceVariant = Color(0xFF58413D),
    surfaceTint = Color(0xFF972B16),
    inverseSurface = Color(0xFF31302D),
    inverseOnSurface = Color(0xFFF3F0EB),
    inversePrimary = Color(0xFFFFB4A4),
    outline = Color(0xFF8B716B),
    outlineVariant = Color(0xFFDFBFB9),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFCF9F4),
    surfaceDim = Color(0xFFDCDAD5),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F3EE),
    surfaceContainer = Color(0xFFF0EDE9),
    surfaceContainerHigh = Color(0xFFEBE8E3),
    surfaceContainerHighest = Color(0xFFE5E2DD),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB4A4),
    onPrimary = Color(0xFF640D00),
    primaryContainer = Color(0xFFB8432B),
    onPrimaryContainer = Color(0xFFFFE6E1),
    secondary = Color(0xFFB9C7E0),
    onSecondary = Color(0xFF233144),
    secondaryContainer = Color(0xFF3C4A5E),
    onSecondaryContainer = Color(0xFFD5E3FD),
    tertiary = Color(0xFF7FD1F3),
    onTertiary = Color(0xFF003545),
    tertiaryContainer = Color(0xFF007391),
    onTertiaryContainer = Color(0xFFD0F0FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF131411),
    onBackground = Color(0xFFE5E2DD),
    surface = Color(0xFF131411),
    onSurface = Color(0xFFE5E2DD),
    surfaceVariant = Color(0xFF58413D),
    onSurfaceVariant = Color(0xFFDFBFB9),
    surfaceTint = Color(0xFFFFB4A4),
    inverseSurface = Color(0xFFE5E2DD),
    inverseOnSurface = Color(0xFF31302D),
    inversePrimary = Color(0xFFA83821),
    outline = Color(0xFFA78A84),
    outlineVariant = Color(0xFF58413D),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF3A3936),
    surfaceDim = Color(0xFF131411),
    surfaceContainerLowest = Color(0xFF0E0E0C),
    surfaceContainerLow = Color(0xFF1C1C19),
    surfaceContainer = Color(0xFF20201D),
    surfaceContainerHigh = Color(0xFF2A2A27),
    surfaceContainerHighest = Color(0xFF353532),
)

private val LightExtras = KiteworksColors(
    success = Color(0xFF1B6E47),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFD3F3E2),
    onSuccessContainer = Color(0xFF0B462B),
    warning = Color(0xFF9A5B00),
    onWarning = Color(0xFFFFFFFF),
    warningContainer = Color(0xFFFFE8C7),
    onWarningContainer = Color(0xFF5C3400),
)

// Success and warning containers stay light in both themes so release badges keep
// the same readable treatment shown in the Stitch dark screens.
private val DarkExtras = LightExtras

val LocalKiteworksColors = staticCompositionLocalOf { LightExtras }

@Composable
fun KiteworksTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val extras = if (darkTheme) DarkExtras else LightExtras
    CompositionLocalProvider(LocalKiteworksColors provides extras) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = KiteworksTypography,
            shapes = KiteworksShapes,
            content = content,
        )
    }
}
