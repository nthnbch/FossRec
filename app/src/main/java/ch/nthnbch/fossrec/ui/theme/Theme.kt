package ch.nthnbch.fossrec.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import ch.nthnbch.fossrec.R
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = DominiumLight.primary,
    onPrimary = DominiumLight.onPrimary,
    primaryContainer = DominiumColors.neutral200,
    onPrimaryContainer = DominiumLight.fg,
    secondary = DominiumColors.neutral600,
    onSecondary = DominiumColors.neutral0,
    secondaryContainer = DominiumLight.surfaceSubtle,
    onSecondaryContainer = DominiumLight.fg,
    tertiary = DominiumColors.neutral600,
    onTertiary = DominiumColors.neutral0,
    error = DominiumLight.dangerFill,
    onError = DominiumLight.onDanger,
    errorContainer = DominiumLight.dangerSubtle,
    onErrorContainer = DominiumLight.danger,
    background = DominiumLight.bg,
    onBackground = DominiumLight.fg,
    surface = DominiumLight.bg,
    onSurface = DominiumLight.fg,
    surfaceVariant = DominiumLight.surfaceSubtle,
    onSurfaceVariant = DominiumLight.fgMuted,
    surfaceTint = DominiumLight.primary,
    outline = DominiumLight.borderStrong,
    outlineVariant = DominiumLight.border,
    scrim = DominiumColors.neutral1000,
    surfaceContainerLowest = DominiumColors.neutral0,
    surfaceContainerLow = DominiumLight.bg,
    surfaceContainer = DominiumLight.surface,
    surfaceContainerHigh = DominiumColors.neutral100,
    surfaceContainerHighest = DominiumColors.neutral200,
)

private val DarkColors = darkColorScheme(
    primary = DominiumDark.primary,
    onPrimary = DominiumDark.onPrimary,
    primaryContainer = DominiumColors.neutral700,
    onPrimaryContainer = DominiumDark.fg,
    secondary = DominiumColors.neutral400,
    onSecondary = DominiumDark.bg,
    secondaryContainer = DominiumDark.surfaceSubtle,
    onSecondaryContainer = DominiumDark.fg,
    tertiary = DominiumColors.neutral400,
    onTertiary = DominiumDark.bg,
    error = DominiumDark.dangerFill,
    onError = DominiumDark.onDanger,
    errorContainer = DominiumDark.dangerSubtle,
    onErrorContainer = DominiumDark.danger,
    background = DominiumDark.bg,
    onBackground = DominiumDark.fg,
    surface = DominiumDark.bg,
    onSurface = DominiumDark.fg,
    surfaceVariant = DominiumDark.surface,
    onSurfaceVariant = DominiumDark.fgMuted,
    surfaceTint = DominiumDark.fg,
    outline = DominiumDark.borderStrong,
    outlineVariant = DominiumDark.border,
    scrim = DominiumColors.neutral1000,
    surfaceContainerLowest = DominiumDark.bg,
    surfaceContainerLow = DominiumDark.bg,
    surfaceContainer = DominiumDark.surface,
    surfaceContainerHigh = DominiumColors.neutral800,
    surfaceContainerHighest = DominiumColors.neutral700,
)

/** Inter (variable) for text, like the Dominium `--d-font-sans`. */
@OptIn(ExperimentalTextApi::class)
val InterFamily = FontFamily(
    listOf(400, 500, 600, 700, 800).map { w ->
        Font(
            R.font.inter_variable,
            weight = FontWeight(w),
            variationSettings = FontVariation.Settings(FontVariation.weight(w))
        )
    }
)

/** DominiumFraktur Bold, the Dominium brand/display face (`--d-font-display`). */
val BrandFamily = FontFamily(Font(R.font.dominiumfraktur_bold, FontWeight.Bold))

/** Brand title (app name). The only place DominiumFraktur is used. */
val BrandTitle = TextStyle(fontFamily = BrandFamily, fontSize = 34.sp, lineHeight = 36.sp)

/** Type scale on the Fibonacci numbers: 13 → 21 → 34 sp (×φ each step), 16 sp for running text. */
private val FossTypography = Typography(
    displaySmall = TextStyle(fontFamily = InterFamily, fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.ExtraBold),
    titleLarge = TextStyle(fontFamily = InterFamily, fontSize = 21.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = InterFamily, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = InterFamily, fontSize = 13.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
    bodyLarge = TextStyle(fontFamily = InterFamily, fontSize = 16.sp, lineHeight = 26.sp), // 16 × φ
    bodyMedium = TextStyle(fontFamily = InterFamily, fontSize = 13.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = InterFamily, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = InterFamily, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontFamily = InterFamily, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontFamily = InterFamily, fontSize = 11.sp, lineHeight = 16.sp),
)

/** Dominium radii: 5 / 13 (buttons, fields) / 21 (cards) / 34 (large blocks). */
private val FossShapes = Shapes(
    extraSmall = RoundedCornerShape(Dimens.radiusTag),
    small = RoundedCornerShape(Dimens.radiusControl),
    medium = RoundedCornerShape(Dimens.radiusCard),
    large = RoundedCornerShape(Dimens.radiusSheet),
    extraLarge = RoundedCornerShape(Dimens.radiusSheet),
)

@Composable
fun RecordiumTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Off by default: the Dominium palette replaces the wallpaper-derived colours.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FossTypography,
        shapes = FossShapes,
        content = content
    )
}
