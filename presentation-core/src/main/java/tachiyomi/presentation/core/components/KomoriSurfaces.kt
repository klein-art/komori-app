package tachiyomi.presentation.core.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.KomoriMotion
import tachiyomi.presentation.core.theme.KomoriSpacing
import tachiyomi.presentation.core.theme.LocalKomoriColors

/** Tier-1 content surface: tonal step, no border, no glass. Structure comes from hairlines. */
@Composable
fun KomoriPanel(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    contentPadding: PaddingValues = PaddingValues(KomoriSpacing.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color, shape)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun KomoriHairline(
    modifier: Modifier = Modifier,
    color: Color = LocalKomoriColors.current.hairline,
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = color,
    )
}

/**
 * Editorial section header: uppercase eyebrow, title, optional count and action.
 * Replaces the coloured bar + bold title pattern.
 */
@Composable
fun KomoriSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    count: String? = null,
    showHairline: Boolean = false,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = LocalKomoriColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        if (eyebrow != null) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.live,
                modifier = Modifier.padding(bottom = KomoriSpacing.xs),
            )
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(KomoriSpacing.sm),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (count != null) {
                Text(
                    text = count,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            action?.invoke()
        }
        if (showHairline) {
            Spacer(Modifier.height(KomoriSpacing.md))
            KomoriHairline()
        }
    }
}

/** Subtle press feedback for covers and media: scale only, no ripple over artwork. */
@Composable
fun Modifier.komoriPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = KomoriMotion.press,
        label = "komoriPressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Hairline chip used for filters and metadata. Filled only when selected. */
@Composable
fun KomoriChip(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val colors = LocalKomoriColors.current
    val shape = RoundedCornerShape(KomoriSpacing.sm + 2.dp)
    val background = if (selected) colors.accentWash else Color.Transparent
    val border = if (selected) colors.hairlineStrong else colors.hairline
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val interaction = remember { MutableInteractionSource() }
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        modifier = modifier
            .clip(shape)
            .background(background, shape)
            .border(BorderStroke(1.dp, border), shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = ripple(),
                        role = Role.Button,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = KomoriSpacing.md, vertical = 6.dp),
    )
}
