package ch.nthnbch.fossrec.ui.theme

import androidx.compose.ui.graphics.Color

// Dominium design tokens v2.0.0. GENERATED from tokens/dominium.tokens.json by scripts/build-tokens.mjs: do not edit by hand.

/** Primitive palette: greys with zero hue, one red. Prefer [DominiumLight] / [DominiumDark]. */
object DominiumColors {
    val neutral0 = Color(0xFFFFFFFF)
    val neutral50 = Color(0xFFFAFAFA)
    val neutral100 = Color(0xFFF4F4F4)
    val neutral200 = Color(0xFFE5E5E5)
    val neutral300 = Color(0xFFD4D4D4)
    val neutral400 = Color(0xFFA3A3A3)
    val neutral500 = Color(0xFF737373)
    val neutral600 = Color(0xFF525252)
    val neutral650 = Color(0xFF404040)
    val neutral700 = Color(0xFF2E2E2E)
    val neutral800 = Color(0xFF1A1A1A)
    val neutral850 = Color(0xFF141414)
    val neutral900 = Color(0xFF0D0D0D)
    val neutral950 = Color(0xFF0A0A0A)
    val neutral1000 = Color(0xFF000000)
    val red100 = Color(0xFFFEE2E2)
    val red400 = Color(0xFFF87171)
    val red500 = Color(0xFFEF4444)
    val red600 = Color(0xFFDC2626)
    val red700 = Color(0xFFB91C1C)
    val red900 = Color(0xFF7F1D1D)

    // v1 names, kept for existing apps
    val primary700 = neutral950
    val darkBg = neutral950
    val darkFg = Color(0xFFF5F5F5)
    val darkCard = neutral850
    val darkInputBorder = Color(0xFF757575)
    val danger = red600
    val dangerLight = red100
    val dangerDark = red900
    val darkBorder = neutral700
    val darkMuted = neutral400
}

/** Semantic colours, light theme. */
object DominiumLight {
    val bg = Color(0xFFFAFAFA)
    val surface = Color(0xFFFFFFFF)
    val surfaceSubtle = Color(0xFFF4F4F4)
    val fg = Color(0xFF0D0D0D)
    val fgMuted = Color(0xFF6B6B6B)
    val border = Color(0xFFE5E5E5)
    val borderStrong = Color(0xFF858585)
    val primary = Color(0xFF0A0A0A)
    val onPrimary = Color(0xFFFFFFFF)
    val danger = Color(0xFFB91C1C)
    val dangerFill = Color(0xFFDC2626)
    val onDanger = Color(0xFFFFFFFF)
    val dangerSubtle = Color(0xFFFEE2E2)
    val signal = Color(0xFFEF4444)
    val focus = Color(0xFF0A0A0A)
    val scrim = Color(0x8C000000)
}

/** Semantic colours, dark theme. */
object DominiumDark {
    val bg = Color(0xFF0A0A0A)
    val surface = Color(0xFF141414)
    val surfaceSubtle = Color(0xFF1A1A1A)
    val fg = Color(0xFFF5F5F5)
    val fgMuted = Color(0xFFA3A3A3)
    val border = Color(0xFF2E2E2E)
    val borderStrong = Color(0xFF757575)
    val primary = Color(0xFFF5F5F5)
    val onPrimary = Color(0xFF0A0A0A)
    val danger = Color(0xFFF87171)
    val dangerFill = Color(0xFFEF4444)
    val onDanger = Color(0xFF0A0A0A)
    val dangerSubtle = Color(0xFF2A1212)
    val signal = Color(0xFFEF4444)
    val focus = Color(0xFFF5F5F5)
    val scrim = Color(0xB8000000)
}
