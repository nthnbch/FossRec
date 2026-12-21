package ch.nthnbch.fossrec.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Dominium design tokens v2.0.0. GENERATED from tokens/dominium.tokens.json by scripts/build-tokens.mjs: do not edit by hand.

/** Fibonacci spacing and sizes: each step is ~φ times the previous one. */
object Dimens {
    val f3 = 3.dp
    val f5 = 5.dp
    val f8 = 8.dp
    val f13 = 13.dp
    val f21 = 21.dp
    val f34 = 34.dp
    val f55 = 55.dp
    val f89 = 89.dp
    val f144 = 144.dp
    val f233 = 233.dp
    val f377 = 377.dp

    // Radii
    val radiusTag = 5.dp
    val radiusControl = 13.dp
    val radiusCard = 21.dp
    val radiusSheet = 34.dp

    // Sizes
    val iconInline = 21.dp
    val icon = 34.dp
    val controlSm = 34.dp
    val control = 55.dp
    val controlXl = 89.dp
    val sidebar = 233.dp
    val measure = 610.dp
    val container = 1597.dp

    // v1 names
    val s1 = f3; val s2 = f5; val s3 = f8; val s4 = f13; val s5 = f21; val s6 = f34; val s7 = f55; val s8 = f89
    val s9 = f144; val s10 = f233
    val radiusSm = radiusTag; val radiusMd = radiusControl; val radiusLg = radiusCard; val radiusXl = radiusSheet
    val iconTarget = control; val fabMain = controlXl; val fabMainIcon = f55
}

/** Text sizes (sp) of each typography role. */
object TypeScale {
    val display = 55.sp
    val hero = 34.sp
    val title = 26.sp
    val heading = 21.sp
    val lead = 18.sp
    val body = 16.sp
    val bodySm = 14.sp
    val label = 14.sp
    val caption = 13.sp
    val overline = 13.sp
    val brand = 34.sp
}

/** Motion durations (ms), Fibonacci. */
object Motion {
    const val instant = 0
    const val quick = 89
    const val fast = 144
    const val normal = 233
    const val slow = 377
}
