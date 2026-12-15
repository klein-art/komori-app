package tachiyomi.presentation.core.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class KomoriGlassStyle {
    OFF,
    SUBTLE,
    LIQUID,
    CRYSTAL,
}

@Immutable
data class KomoriVisualConfig(
    val glassStyle: KomoriGlassStyle = KomoriGlassStyle.LIQUID,
    val eyeComfortEnabled: Boolean = false,
    val eyeComfortWarmth: Float = 0.45f,
    val ambientBackdropEnabled: Boolean = true,
    val isDark: Boolean = false,
    val isAmoled: Boolean = false,
) {
    val isGlassEnabled: Boolean
        get() = glassStyle != KomoriGlassStyle.OFF
}

val LocalKomoriVisualConfig = staticCompositionLocalOf { KomoriVisualConfig() }

@Composable
fun komoriGlassFillBrush(
    baseColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    tintColor: Color = MaterialTheme.colorScheme.primary,
    config: KomoriVisualConfig = LocalKomoriVisualConfig.current,
    elevated: Boolean = false,
): Brush {
    return remember(baseColor, tintColor, config.glassStyle, config.isDark, elevated) {
        val (topAlpha, bottomAlpha, tintMix) = when (config.glassStyle) {
            KomoriGlassStyle.OFF -> Triple(1f, 1f, 0f)
            KomoriGlassStyle.SUBTLE -> Triple(
                if (config.isDark) 0.94f else 0.96f,
                if (config.isDark) 0.90f else 0.93f,
                if (elevated) 0.06f else 0.03f,
            )
            KomoriGlassStyle.LIQUID -> Triple(
                if (config.isDark) 0.86f else 0.90f,
                if (config.isDark) 0.78f else 0.84f,
                if (elevated) 0.11f else 0.06f,
            )
            KomoriGlassStyle.CRYSTAL -> Triple(
                if (config.isDark) 0.76f else 0.82f,
                if (config.isDark) 0.66f else 0.72f,
                if (elevated) 0.15f else 0.09f,
            )
        }

        val highlightBase = if (config.isDark) {
            lerp(baseColor, Color.White, 0.05f)
        } else {
            lerp(baseColor, Color.White, 0.35f)
        }
        val topColor = lerp(highlightBase, tintColor, tintMix).copy(alpha = topAlpha)
        val bottomColor = lerp(baseColor, tintColor, tintMix * 0.45f).copy(alpha = bottomAlpha)

        Brush.verticalGradient(colors = listOf(topColor, bottomColor))
    }
}

@Composable
fun komoriGlassBorderBrush(
    tintColor: Color = MaterialTheme.colorScheme.primary,
    config: KomoriVisualConfig = LocalKomoriVisualConfig.current,
    emphasized: Boolean = false,
): Brush {
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    return remember(tintColor, outlineVariant, config.glassStyle, config.isDark, emphasized) {
        val factor = when (config.glassStyle) {
            KomoriGlassStyle.OFF -> 0f
            KomoriGlassStyle.SUBTLE -> 0.55f
            KomoriGlassStyle.LIQUID -> 0.9f
            KomoriGlassStyle.CRYSTAL -> 1.15f
        } * if (emphasized) 1.2f else 1f

        if (factor == 0f) {
            val stroke = outlineVariant.copy(alpha = 0.4f)
            Brush.verticalGradient(listOf(stroke, stroke))
        } else {
            val top = if (config.isDark) {
                Color.White.copy(alpha = (0.20f * factor).coerceAtMost(0.45f))
            } else {
                Color.White.copy(alpha = (0.70f * factor).coerceAtMost(0.90f))
            }
            val bottom = if (config.isDark) {
                tintColor.copy(alpha = (0.14f * factor).coerceAtMost(0.30f))
            } else {
                outlineVariant.copy(alpha = (0.45f * factor).coerceAtMost(0.75f))
            }
            Brush.verticalGradient(colors = listOf(top, bottom))
        }
    }
}

@Composable
fun Modifier.komoriLiquidGlass(
    shape: Shape,
    baseColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    tintColor: Color = MaterialTheme.colorScheme.primary,
    borderWidth: Dp = 1.dp,
    shadowElevation: Dp = 0.dp,
    elevated: Boolean = false,
    emphasizedBorder: Boolean = false,
): Modifier {
    val config = LocalKomoriVisualConfig.current
    val shadowed = if (shadowElevation > 0.dp) {
        this.shadow(elevation = shadowElevation, shape = shape, clip = false)
    } else {
        this
    }
    if (config.glassStyle == KomoriGlassStyle.OFF) {
        val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        return shadowed
            .clip(shape)
            .background(color = baseColor, shape = shape)
            .border(BorderStroke(borderWidth, borderColor), shape)
    }

    val fillBrush = komoriGlassFillBrush(
        baseColor = baseColor,
        tintColor = tintColor,
        config = config,
        elevated = elevated,
    )
    val borderBrush = komoriGlassBorderBrush(
        tintColor = tintColor,
        config = config,
        emphasized = emphasizedBorder,
    )

    return shadowed
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        .border(BorderStroke(borderWidth, borderBrush), shape)
}

@Composable
fun KomoriGlassSurface(
    shape: Shape,
    modifier: Modifier = Modifier,
    baseColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    tintColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = contentColorFor(baseColor),
    borderWidth: Dp = 1.dp,
    shadowElevation: Dp = 6.dp,
    elevated: Boolean = false,
    emphasizedBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val glassModifier = modifier.komoriLiquidGlass(
        shape = shape,
        baseColor = baseColor,
        tintColor = tintColor,
        borderWidth = borderWidth,
        shadowElevation = shadowElevation,
        elevated = elevated,
        emphasizedBorder = emphasizedBorder,
    )
    val interactiveModifier = when {
        onClick != null && onLongClick != null -> glassModifier.combinedClickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(),
            role = Role.Button,
            onClick = onClick,
            onLongClick = onLongClick,
        )
        onClick != null -> glassModifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(),
            role = Role.Button,
            onClick = onClick,
        )
        else -> glassModifier
    }

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = interactiveModifier,
            content = content,
        )
    }
}

@Composable
fun KomoriAmbientBackdrop(
    modifier: Modifier = Modifier,
    baseColor: Color = MaterialTheme.colorScheme.background,
    content: @Composable () -> Unit,
) {
    val config = LocalKomoriVisualConfig.current
    val primary = MaterialTheme.colorScheme.primary
    val backdropBrush = remember(
        baseColor,
        primary,
        config.ambientBackdropEnabled,
        config.isAmoled,
        config.isDark,
        config.eyeComfortEnabled,
        config.eyeComfortWarmth,
    ) {
        if (!config.ambientBackdropEnabled || config.isAmoled) {
            null
        } else {
            val topTint = lerp(
                baseColor,
                primary,
                if (config.isDark) 0.08f else 0.06f,
            )
            val bottomTint = if (config.eyeComfortEnabled) {
                lerp(baseColor, Color(0xFFFFB74D), 0.04f + 0.05f * config.eyeComfortWarmth)
            } else {
                baseColor
            }
            Brush.verticalGradient(colors = listOf(topTint, baseColor, bottomTint))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (backdropBrush != null) {
                    Modifier.background(backdropBrush)
                } else {
                    Modifier.background(baseColor)
                },
            ),
    ) {
        content()
    }
}
