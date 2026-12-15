package tachiyomi.presentation.core.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** 4 dp grid. Screens should prefer these over literals. */
object KomoriSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val gutter = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
}

/** Radii as a language: covers are print-like, panels are calm, only chrome is soft. */
object KomoriRadius {
    val cover = 8.dp
    val chip = 10.dp
    val panel = 16.dp
    val glass = 22.dp
    val chrome = 28.dp
}

val KomoriShapes = Shapes(
    extraSmall = RoundedCornerShape(KomoriSpacing.xs),
    small = RoundedCornerShape(KomoriRadius.chip),
    medium = RoundedCornerShape(KomoriRadius.panel),
    large = RoundedCornerShape(KomoriRadius.glass),
    extraLarge = RoundedCornerShape(KomoriRadius.chrome),
)

/**
 * Semantic tokens Material's roles cannot express. Everything derives from the active
 * colour scheme so all themes, AMOLED and eye-comfort keep working.
 */
@Immutable
data class KomoriColors(
    val hairline: Color,
    val hairlineStrong: Color,
    val accentWash: Color,
    val coverScrim: Color,
    val coverShadow: Color,
    val success: Color,
    val warning: Color,
    val live: Color,
)

val LocalKomoriColors = staticCompositionLocalOf {
    KomoriColors(
        hairline = Color.White.copy(alpha = 0.10f),
        hairlineStrong = Color.White.copy(alpha = 0.18f),
        accentWash = Color.White.copy(alpha = 0.06f),
        coverScrim = Color.Black.copy(alpha = 0.86f),
        coverShadow = Color.Black.copy(alpha = 0.45f),
        success = Color(0xFF8FBFA1),
        warning = Color(0xFFD9B36C),
        live = Color(0xFFFF7A55),
    )
}

@Composable
fun rememberKomoriColors(scheme: ColorScheme, isDark: Boolean): KomoriColors {
    return remember(scheme, isDark) {
        KomoriColors(
            hairline = scheme.onSurface.copy(alpha = if (isDark) 0.10f else 0.09f),
            hairlineStrong = scheme.onSurface.copy(alpha = if (isDark) 0.18f else 0.16f),
            accentWash = scheme.primary.copy(alpha = if (isDark) 0.09f else 0.07f),
            coverScrim = Color.Black.copy(alpha = 0.88f),
            coverShadow = Color.Black.copy(alpha = if (isDark) 0.50f else 0.18f),
            success = scheme.secondary,
            warning = scheme.tertiary,
            live = scheme.primary,
        )
    }
}

object KomoriMotion {
    const val QUICK_DURATION = 120
    const val STANDARD_DURATION = 220
    const val EMPHASIZED_DURATION = 360

    val standardEasing: Easing = FastOutSlowInEasing
    val enterEasing: Easing = LinearOutSlowInEasing
    val emphasizedEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    val press: SpringSpec<Float> = spring(dampingRatio = 0.78f, stiffness = 480f)
    val settle: SpringSpec<Float> = spring(dampingRatio = 0.9f, stiffness = 260f)

    fun <T> standard(): FiniteAnimationSpec<T> = tween(STANDARD_DURATION, easing = standardEasing)

    fun <T> emphasized(): FiniteAnimationSpec<T> = tween(EMPHASIZED_DURATION, easing = emphasizedEasing)
}
