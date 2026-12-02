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
    primary = DominiumColors.primary700,
    onPrimary = DominiumColors.neutral0,
    primaryContainer = DominiumColors.neutral200,
    onPrimaryContainer = DominiumColors.neutral900,
    secondary = DominiumColors.neutral600,
    onSecondary = DominiumColors.neutral0,
    secondaryContainer = DominiumColors.neutral100,
    onSecondaryContainer = DominiumColors.neutral900,
    tertiary = DominiumColors.neutral600,
    onTertiary = DominiumColors.neutral0,
    error = DominiumColors.danger,
    onError = DominiumColors.neutral0,
    errorContainer = DominiumColors.dangerLight,
    onErrorContainer = DominiumColors.dangerDark,
    background = DominiumColors.neutral50,
    onBackground = DominiumColors.neutral900,
    surface = DominiumColors.neutral50,
    onSurface = DominiumColors.neutral900,
    surfaceVariant = DominiumColors.neutral100,
    onSurfaceVariant = DominiumColors.neutral500,
    surfaceTint = DominiumColors.primary700,
    outline = DominiumColors.neutral300,
    outlineVariant = DominiumColors.neutral200,
    surfaceContainerLowest = DominiumColors.neutral0,
    surfaceContainerLow = DominiumColors.neutral50,
    surfaceContainer = DominiumColors.neutral0,
    surfaceContainerHigh = DominiumColors.neutral100,
    surfaceContainerHighest = DominiumColors.neutral200,
)

private val DarkColors = darkColorScheme(
    primary = DominiumColors.darkFg,
    onPrimary = DominiumColors.darkBg,
    primaryContainer = DominiumColors.neutral700,
    onPrimaryContainer = DominiumColors.darkFg,
    secondary = DominiumColors.neutral400,
    onSecondary = DominiumColors.darkBg,
    secondaryContainer = DominiumColors.neutral800,
    onSecondaryContainer = DominiumColors.darkFg,
    tertiary = DominiumColors.neutral400,
    onTertiary = DominiumColors.darkBg,
    error = DominiumColors.danger,
    onError = DominiumColors.neutral0,
    errorContainer = DominiumColors.dangerDark,
    onErrorContainer = DominiumColors.dangerLight,
    background = DominiumColors.darkBg,
    onBackground = DominiumColors.darkFg,
    surface = DominiumColors.darkBg,
    onSurface = DominiumColors.darkFg,
    surfaceVariant = DominiumColors.darkCard,
    onSurfaceVariant = DominiumColors.neutral400,
    surfaceTint = DominiumColors.darkFg,
    outline = DominiumColors.darkInputBorder,
    outlineVariant = DominiumColors.neutral700,
    surfaceContainerLowest = DominiumColors.darkBg,
    surfaceContainerLow = DominiumColors.darkBg,
    surfaceContainer = DominiumColors.darkCard,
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

/** UnifrakturCook Bold, the Dominium brand/display face (`--d-font-display`). */
val BrandFamily = FontFamily(Font(R.font.unifrakturcook_bold, FontWeight.Bold))

/** Type scale on the Fibonacci numbers: 13 → 21 → 34 sp (×φ each step), 16 sp for running text. */
private val FossTypography = Typography(
    displaySmall = TextStyle(fontFamily = InterFamily, fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.ExtraBold),
    titleLarge = TextStyle(fontFamily = InterFamily, fontSize = 21.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = InterFamily, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = InterFamily, fontSize = 13.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
    bodyLarge = TextStyle(fontFamily = InterFamily, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = InterFamily, fontSize = 13.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = InterFamily, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = InterFamily, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontFamily = InterFamily, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontFamily = InterFamily, fontSize = 11.sp, lineHeight = 16.sp),
)

/** Dominium radii: 5 / 13 (buttons, fields) / 21 (cards) / 34 (large blocks). */
private val FossShapes = Shapes(
    extraSmall = RoundedCornerShape(Dimens.s2),
    small = RoundedCornerShape(Dimens.s4),
    medium = RoundedCornerShape(Dimens.s5),
    large = RoundedCornerShape(Dimens.s6),
)

@Composable
fun FossRecTheme(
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
