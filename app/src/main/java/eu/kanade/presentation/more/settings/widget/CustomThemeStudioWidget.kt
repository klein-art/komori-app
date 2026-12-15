package eu.kanade.presentation.more.settings.widget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.domain.ui.model.CustomPaletteStyle
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Palette
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KomoriGlassStyle
import tachiyomi.presentation.core.theme.KomoriGlassSurface
import kotlin.math.roundToInt
import android.graphics.Color as AndroidColor

private val CuratedSwatches = listOf(
    0xFF7B6EF6.toInt(), // Periwinkle Indigo
    0xFFE86A92.toInt(), // Sakura Rose
    0xFF26A69A.toInt(), // Ocean Teal
    0xFF5D9C76.toInt(), // Matcha Sage
    0xFFE89B4F.toInt(), // Sunset Amber
    0xFF3B82F6.toInt(), // Cobalt Sky
    0xFFA78BFA.toInt(), // Lavender Mist
    0xFFF97362.toInt(), // Coral Peach
    0xFFDC3545.toInt(), // Crimson Ruby
    0xFF34D399.toInt(), // Mint Jade
    0xFFA47148.toInt(), // Warm Espresso
    0xFF64748B.toInt(), // Slate Mist
)

@Composable
internal fun CustomThemeStudioWidget(
    isCustomSelected: Boolean,
    selectedColorArgb: Int,
    paletteStyle: CustomPaletteStyle,
    onSelectColor: (Int) -> Unit,
    onSelectPaletteStyle: (CustomPaletteStyle) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var showFullPicker by remember(isCustomSelected) { mutableStateOf(isCustomSelected) }

    val initialHsv = remember(selectedColorArgb) {
        FloatArray(3).apply { AndroidColor.colorToHSV(selectedColorArgb, this) }
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }
    var hexInput by remember(selectedColorArgb) {
        mutableStateOf(String.format("#%06X", 0xFFFFFF and selectedColorArgb))
    }

    LaunchedEffect(selectedColorArgb) {
        val hsv = FloatArray(3).apply { AndroidColor.colorToHSV(selectedColorArgb, this) }
        hue = hsv[0]
        sat = hsv[1]
        value = hsv[2]
    }

    val currentColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
    val animatedPreviewColor by animateColorAsState(targetValue = currentColor, label = "previewColor")

    KomoriGlassSurface(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PrefsHorizontalPadding, vertical = 8.dp),
        baseColor = MaterialTheme.colorScheme.surfaceContainerLow,
        tintColor = animatedPreviewColor,
        shadowElevation = 4.dp,
        elevated = true,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showFullPicker = !showFullPicker }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(animatedPreviewColor)
                        .border(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Palette,
                        contentDescription = null,
                        tint = if (currentColor.luminanceApprox() > 0.5f) Color.Black else Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(MR.strings.pref_custom_theme_studio),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = String.format("#%06X", 0xFFFFFF and selectedColorArgb),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalButton(
                    onClick = { showFullPicker = !showFullPicker },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                    ),
                ) {
                    Text(
                        text = if (showFullPicker) "−" else "+",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            // Quick swatches always accessible in 1 tap
            Text(
                text = stringResource(MR.strings.pref_custom_color_presets),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(CuratedSwatches) { swatchArgb ->
                    val isSelected = isCustomSelected && (swatchArgb == selectedColorArgb)
                    val swatchColor = Color(swatchArgb)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    Color.White.copy(alpha = 0.35f)
                                },
                                shape = CircleShape,
                            )
                            .clickable { onSelectColor(swatchArgb) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.Check,
                                contentDescription = null,
                                tint = if (swatchColor.luminanceApprox() > 0.5f) Color.Black else Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showFullPicker,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 2D Saturation & Brightness pad
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                RoundedCornerShape(18.dp),
                            )
                            .pointerInput(hue) {
                                detectTapGestures { offset ->
                                    sat = (offset.x / size.width).coerceIn(0f, 1f)
                                    value = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                                    val argb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))
                                    hexInput = String.format("#%06X", 0xFFFFFF and argb)
                                    onSelectColor(argb)
                                }
                            }
                            .pointerInput(hue) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    sat = (change.position.x / size.width).coerceIn(0f, 1f)
                                    value = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                                    val argb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))
                                    hexInput = String.format("#%06X", 0xFFFFFF and argb)
                                    onSelectColor(argb)
                                }
                            },
                    ) {
                        val pureHueColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.White, pureHueColor),
                                ),
                            )
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black),
                                ),
                            )
                            val cx = sat * size.width
                            val cy = (1f - value) * size.height
                            drawCircle(
                                color = Color.White,
                                radius = 10.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.5.dp.toPx()),
                            )
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.45f),
                                radius = 11.5.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.dp.toPx()),
                            )
                        }
                    }

                    // Hue Spectrum Bar
                    val hueColors = remember {
                        listOf(
                            Color.Red,
                            Color.Yellow,
                            Color.Green,
                            Color.Cyan,
                            Color.Blue,
                            Color.Magenta,
                            Color.Red,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .clip(CircleShape)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                CircleShape,
                            )
                            .pointerInput(sat, value) {
                                detectTapGestures { offset ->
                                    hue = ((offset.x / size.width).coerceIn(0f, 1f) * 360f)
                                    val argb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))
                                    hexInput = String.format("#%06X", 0xFFFFFF and argb)
                                    onSelectColor(argb)
                                }
                            }
                            .pointerInput(sat, value) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    hue = ((change.position.x / size.width).coerceIn(0f, 1f) * 360f)
                                    val argb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))
                                    hexInput = String.format("#%06X", 0xFFFFFF and argb)
                                    onSelectColor(argb)
                                }
                            },
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(brush = Brush.horizontalGradient(hueColors))
                            val thumbX = (hue / 360f) * size.width
                            drawCircle(
                                color = Color.White,
                                radius = size.height * 0.42f,
                                center = Offset(
                                    thumbX.coerceIn(size.height * 0.42f, size.width - size.height * 0.42f),
                                    size.height / 2f,
                                ),
                                style = Stroke(width = 2.5.dp.toPx()),
                            )
                        }
                    }

                    // Hex Color input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = hexInput,
                            onValueChange = { raw ->
                                val cleaned = raw.uppercase().take(7)
                                hexInput = cleaned
                                parseHexColor(cleaned)?.let { parsed ->
                                    onSelectColor(parsed.toArgb())
                                }
                            },
                            label = { Text(stringResource(MR.strings.pref_custom_color_hex)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    parseHexColor(hexInput)?.let { onSelectColor(it.toArgb()) }
                                    focusManager.clearFocus()
                                },
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        FilledTonalButton(
                            onClick = {
                                parseHexColor(hexInput)?.let { onSelectColor(it.toArgb()) }
                                focusManager.clearFocus()
                            },
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text(stringResource(MR.strings.action_apply_color))
                        }
                    }

                    // Palette harmony selector
                    Text(
                        text = stringResource(MR.strings.pref_custom_palette_style),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(CustomPaletteStyle.entries) { style ->
                            val selected = paletteStyle == style
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectPaletteStyle(style) },
                                label = {
                                    Text(
                                        text = stringResource(style.titleRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LiquidGlassStylePreferenceWidget(
    value: KomoriGlassStyle,
    onItemClick: (KomoriGlassStyle) -> Unit,
) {
    val options = remember {
        listOf(
            KomoriGlassStyle.OFF to MR.strings.liquid_glass_off,
            KomoriGlassStyle.SUBTLE to MR.strings.liquid_glass_subtle,
            KomoriGlassStyle.LIQUID to MR.strings.liquid_glass_liquid,
            KomoriGlassStyle.CRYSTAL to MR.strings.liquid_glass_crystal,
        )
    }

    BasePreferenceWidget(
        title = stringResource(MR.strings.pref_liquid_glass_style),
        subcomponent = {
            Spacer(modifier = Modifier.height(10.dp))
            MultiChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PrefsHorizontalPadding),
            ) {
                options.forEachIndexed { index, (style, labelRes) ->
                    SegmentedButton(
                        checked = style == value,
                        onCheckedChange = { onItemClick(style) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = options.size,
                        ),
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
    )
}

private fun parseHexColor(input: String): Color? {
    val normalized = input.trim().removePrefix("#")
    if (normalized.length != 6 && normalized.length != 8) return null
    return try {
        val colorInt = AndroidColor.parseColor("#$normalized")
        Color(colorInt)
    } catch (_: IllegalArgumentException) {
        null
    }
}

private fun Color.luminanceApprox(): Float {
    return (0.299f * red + 0.587f * green + 0.114f * blue)
}
