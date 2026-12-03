package com.example.ui.components

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAcasTheme

/**
 * Dynamic Architectural Backdrop — adapts smoothly to all 6 curated App Themes
 * (Warm Obsidian, Espresso Walnut, Nordic Slate, Midnight Forest, Burgundy Stone,
 * and Alabaster Light) with gentle overhead studio softbox falloff.
 */
@Composable
fun AmbientObsidianBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val theme = LocalAcasTheme.current
    val bgTop by animateColorAsState(theme.bgTop, label = "bg_top")
    val bgMid by animateColorAsState(theme.bgMid, label = "bg_mid")
    val bgDeep by animateColorAsState(theme.bgDeep, label = "bg_deep")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(bgTop, bgMid, bgDeep)))
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(theme.overheadGlow, Color.Transparent),
                        center = Offset(size.width * 0.50f, size.height * 0.04f),
                        radius = size.width * 1.15f
                    ),
                    radius = size.width * 1.15f,
                    center = Offset(size.width * 0.50f, size.height * 0.04f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(theme.ambientWarmth, Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.78f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.85f, size.height * 0.78f)
                )
            },
        content = content
    )
}

/**
 * Dual-directional soft matte neumorphic shadows rendered with BlurMaskFilter.
 */
fun Modifier.neumorphicOuterShadow(
    cornerRadius: Dp = 18.dp,
    elevation: Dp = 5.dp,
    lightShadowColor: Color,
    darkShadowColor: Color,
    pressed: Boolean = false
): Modifier = this.drawBehind {
    val radiusPx = cornerRadius.toPx()
    val blurPx = (if (pressed) elevation.toPx() * 0.45f else elevation.toPx() * 1.4f).coerceAtLeast(1f)
    val offsetPx = if (pressed) elevation.toPx() * 0.25f else elevation.toPx() * 0.6f

    drawIntoCanvas { canvas ->
        val lightPaint = Paint().apply {
            isAntiAlias = true
            color = lightShadowColor.toArgb()
            maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
        }
        val darkPaint = Paint().apply {
            isAntiAlias = true
            color = darkShadowColor.toArgb()
            maskFilter = BlurMaskFilter(blurPx * 1.25f, BlurMaskFilter.Blur.NORMAL)
        }

        canvas.nativeCanvas.drawRoundRect(
            -offsetPx,
            -offsetPx,
            size.width - offsetPx * 0.35f,
            size.height - offsetPx * 0.35f,
            radiusPx,
            radiusPx,
            lightPaint
        )
        canvas.nativeCanvas.drawRoundRect(
            offsetPx * 0.45f,
            offsetPx * 0.45f,
            size.width + offsetPx * 1.1f,
            size.height + offsetPx * 1.1f,
            radiusPx,
            radiusPx,
            darkPaint
        )
    }
}

/**
 * Theme-Reactive Frosted Glassmorphism Card — clean specular hairline rim and
 * subtle top glass sheen adapting to both Dark Smoked Glass and Alabaster Light Glass.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    accentGlow: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalAcasTheme.current
    val shape = RoundedCornerShape(cornerRadius)
    val rimBrush = remember(accentGlow, theme) {
        Brush.linearGradient(
            colors = listOf(
                accentGlow?.copy(alpha = if (theme.isDark) 0.28f else 0.42f) ?: theme.glassSpecularTop,
                theme.glassSpecularMid,
                theme.glassSpecularBottom
            ),
            start = Offset(0f, 0f),
            end = Offset(800f, 800f)
        )
    }
    val fillBrush = remember(accentGlow, theme) {
        Brush.verticalGradient(
            colors = listOf(
                accentGlow?.let { blendSubtleTint(theme.glassFillTop, it) } ?: theme.glassFillTop,
                theme.glassFillBottom
            )
        )
    }
    val dropShadowArgb = remember(theme) {
        (if (theme.isDark) Color(0x8A030304) else Color(0x285A5348)).toArgb()
    }

    Box(
        modifier = modifier
            .drawBehind {
                val radiusPx = cornerRadius.toPx()
                drawIntoCanvas { canvas ->
                    val shadowPaint = Paint().apply {
                        isAntiAlias = true
                        color = dropShadowArgb
                        maskFilter = BlurMaskFilter(16.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                    }
                    canvas.nativeCanvas.drawRoundRect(
                        2.dp.toPx(),
                        7.dp.toPx(),
                        size.width - 2.dp.toPx(),
                        size.height + 9.dp.toPx(),
                        radiusPx,
                        radiusPx,
                        shadowPaint
                    )
                }
            }
            .clip(shape)
            .background(fillBrush)
            .drawBehind {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(theme.glassInnerSheen, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.22f
                    ),
                    cornerRadius = CornerRadius(cornerRadius.toPx())
                )
            }
            .border(width = 0.9.dp, brush = rimBrush, shape = shape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

private fun blendSubtleTint(base: Color, tint: Color): Color {
    return Color(
        red = (base.red * 0.95f + tint.red * 0.05f).coerceIn(0f, 1f),
        green = (base.green * 0.95f + tint.green * 0.05f).coerceIn(0f, 1f),
        blue = (base.blue * 0.95f + tint.blue * 0.05f).coerceIn(0f, 1f),
        alpha = base.alpha
    )
}

/**
 * Recessed (Concave) Theme-Reactive Stone Well for board frames, inputs, and segmented trays.
 */
@Composable
fun NeumorphicWell(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(10.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val theme = LocalAcasTheme.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(theme.neuWellFill)
            .drawBehind {
                val r = cornerRadius.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(theme.neuWellInnerDark, Color.Transparent),
                        start = Offset(0f, 0f),
                        end = Offset(size.width * 0.45f, size.height * 0.55f)
                    ),
                    cornerRadius = CornerRadius(r)
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, theme.neuWellInnerLight),
                        start = Offset(size.width * 0.6f, size.height * 0.6f),
                        end = Offset(size.width, size.height)
                    ),
                    cornerRadius = CornerRadius(r)
                )
            }
            .border(
                width = 0.85.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        theme.neuWellInnerDark,
                        theme.glassSpecularMid,
                        theme.neuWellInnerLight
                    )
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Tactile Extruded Neumorphic Button with spring press physics & natural matte finish.
 */
@Composable
fun NeumorphicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPrimary: Boolean = false,
    accentColor: Color? = null,
    cornerRadius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable () -> Unit
) {
    val theme = LocalAcasTheme.current
    val resolvedAccent = accentColor ?: theme.accentPrimary
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "neu_btn_scale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = when {
        !enabled -> Brush.verticalGradient(listOf(theme.surfaceContainer, theme.surface))
        isPrimary -> Brush.verticalGradient(listOf(resolvedAccent, resolvedAccent.copy(alpha = 0.86f)))
        else -> Brush.verticalGradient(listOf(theme.neuConvexTop, theme.neuConvexBottom))
    }
    val rimBrush = if (isPrimary && enabled) {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Black.copy(alpha = 0.24f)))
    } else {
        Brush.linearGradient(listOf(theme.glassSpecularTop.copy(alpha = if (theme.isDark) 0.16f else 0.7f), theme.glassSpecularBottom))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .heightIn(min = 48.dp)
            .neumorphicOuterShadow(
                cornerRadius = cornerRadius,
                elevation = if (enabled) 5.dp else 2.dp,
                lightShadowColor = theme.neuLightShadow,
                darkShadowColor = theme.neuDarkShadow,
                pressed = pressed
            )
            .clip(shape)
            .background(bgBrush)
            .border(0.9.dp, rimBrush, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = if (isPrimary) theme.onAccent else theme.textPrimary),
                enabled = enabled,
                onClick = onClick
            )
            .padding(contentPadding)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            content()
        }
    }
}

/**
 * Tactile 48.dp+ Circular/Squircle Neumorphic Icon Button.
 */
@Composable
fun NeumorphicIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    active: Boolean = false,
    activeAccent: Color? = null,
    size: Dp = 48.dp
) {
    val theme = LocalAcasTheme.current
    val resolvedAccent = activeAccent ?: theme.accentPrimary
    val resolvedTint = tint ?: theme.textPrimary
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "neu_icon_scale"
    )
    val shape = RoundedCornerShape(15.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .scale(scale)
            .neumorphicOuterShadow(
                cornerRadius = 15.dp,
                elevation = if (active) 3.dp else 5.dp,
                lightShadowColor = theme.neuLightShadow,
                darkShadowColor = theme.neuDarkShadow,
                pressed = pressed || active
            )
            .clip(shape)
            .background(
                if (active) {
                    Brush.verticalGradient(
                        listOf(resolvedAccent.copy(alpha = 0.24f), resolvedAccent.copy(alpha = 0.14f))
                    )
                } else {
                    Brush.verticalGradient(listOf(theme.neuConvexTop, theme.neuConvexBottom))
                }
            )
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(
                    listOf(
                        if (active) resolvedAccent.copy(alpha = 0.48f) else theme.glassSpecularTop.copy(alpha = if (theme.isDark) 0.16f else 0.7f),
                        theme.glassSpecularBottom
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = resolvedAccent),
                onClick = onClick
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) resolvedAccent else resolvedTint,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Soft Tactile Selectable Pill with neutral matte resting surface and restrained active state.
 */
@Composable
fun NeumorphicPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    accent: Color? = null
) {
    val theme = LocalAcasTheme.current
    val resolvedAccent = accent ?: theme.accentBright
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "neu_pill_scale"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) theme.textPrimary else theme.textSecondary,
        label = "neu_pill_txt"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) resolvedAccent else theme.textSecondary,
        label = "neu_pill_ico"
    )
    val shape = RoundedCornerShape(99.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .heightIn(min = 40.dp)
            .neumorphicOuterShadow(
                cornerRadius = 99.dp,
                elevation = if (selected) 4.dp else 3.dp,
                lightShadowColor = theme.neuLightShadow,
                darkShadowColor = theme.neuDarkShadow,
                pressed = pressed
            )
            .clip(shape)
            .background(
                if (selected) {
                    Brush.verticalGradient(
                        listOf(resolvedAccent.copy(alpha = 0.24f), resolvedAccent.copy(alpha = 0.14f))
                    )
                } else {
                    Brush.verticalGradient(listOf(theme.neuConvexTop, theme.neuBase))
                }
            )
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(
                    listOf(
                        if (selected) resolvedAccent.copy(alpha = 0.48f) else theme.glassSpecularTop.copy(alpha = if (theme.isDark) 0.14f else 0.7f),
                        theme.glassSpecularBottom
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = resolvedAccent),
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Tactile Recessed-Channel + Extruded-Thumb Neumorphic Toggle Switch.
 */
@Composable
fun NeumorphicToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color? = null
) {
    val theme = LocalAcasTheme.current
    val resolvedAccent = accent ?: theme.accentPrimary
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 2.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "neu_toggle_offset"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) resolvedAccent.copy(alpha = 0.30f) else theme.neuWellFill,
        label = "neu_toggle_track"
    )

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(
                width = 0.9.dp,
                color = if (checked) resolvedAccent.copy(alpha = 0.50f) else theme.outline,
                shape = CircleShape
            )
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .neumorphicOuterShadow(
                    cornerRadius = 99.dp,
                    elevation = 3.dp,
                    lightShadowColor = theme.neuLightShadow,
                    darkShadowColor = theme.neuDarkShadow
                )
                .clip(CircleShape)
                .background(
                    if (checked) {
                        Brush.verticalGradient(listOf(theme.accentBright, resolvedAccent))
                    } else {
                        Brush.verticalGradient(listOf(theme.surfaceHighest, theme.surfaceHigh))
                    }
                )
        )
    }
}

/**
 * Recessed Glass/Neumorphic Input Field.
 */
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4
) {
    val theme = LocalAcasTheme.current
    NeumorphicWell(
        cornerRadius = 15.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            maxLines = maxLines,
            cursorBrush = SolidColor(theme.accentBright),
            textStyle = TextStyle(
                color = theme.textPrimary,
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                fontFamily = MaterialTheme.typography.bodyMedium.fontFamily
            ),
            decorationBox = { innerTextField ->
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Recessed Neumorphic Slider Row with crisp value readout.
 */
@Composable
fun NeumorphicSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    accent: Color? = null
) {
    val theme = LocalAcasTheme.current
    val resolvedAccent = accent ?: theme.accentBright
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.neuWellFill)
                    .border(0.75.dp, theme.outlineSubtle, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = theme.textPrimary,
                activeTrackColor = resolvedAccent,
                inactiveTrackColor = theme.neuWellFill
            )
        )
    }
}

data class GlassDockItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

/**
 * Floating Theme-Reactive Frosted Glass Bottom Dock with spring-animated pill indicator.
 */
@Composable
fun FloatingGlassDock(
    items: List<GlassDockItem>,
    currentRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAcasTheme.current
    val dockShape = RoundedCornerShape(28.dp)
    val dockShadowArgb = remember(theme) {
        (if (theme.isDark) Color(0xCC020203) else Color(0x38585247)).toArgb()
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val r = 28.dp.toPx()
                    drawIntoCanvas { canvas ->
                        val shadowPaint = Paint().apply {
                            isAntiAlias = true
                            color = dockShadowArgb
                            maskFilter = BlurMaskFilter(20.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                        }
                        canvas.nativeCanvas.drawRoundRect(
                            4.dp.toPx(),
                            10.dp.toPx(),
                            size.width - 4.dp.toPx(),
                            size.height + 10.dp.toPx(),
                            r,
                            r,
                            shadowPaint
                        )
                    }
                }
                .clip(dockShape)
                .background(Brush.verticalGradient(listOf(theme.glassDockTop, theme.glassDockBottom)))
                .border(
                    width = 0.9.dp,
                    brush = Brush.linearGradient(listOf(theme.glassSpecularTop, theme.glassSpecularMid, theme.glassSpecularBottom)),
                    shape = dockShape
                )
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route
                val activePillBg = if (theme.isDark) Color(0x1EFFFFFF) else theme.accentPrimary.copy(alpha = 0.14f)
                val pillColor by animateColorAsState(
                    targetValue = if (selected) activePillBg else Color.Transparent,
                    label = "dock_pill_color"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) theme.accentBright else theme.textSecondary,
                    label = "dock_icon_tint"
                )
                val labelTint by animateColorAsState(
                    targetValue = if (selected) theme.textPrimary else theme.textSecondary,
                    label = "dock_label_tint"
                )
                val itemScale by animateFloatAsState(
                    targetValue = if (selected) 1.0f else 0.94f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                    label = "dock_item_scale"
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(if (selected) 1.32f else 1f)
                        .height(48.dp)
                        .scale(itemScale)
                        .clip(RoundedCornerShape(22.dp))
                        .background(pillColor)
                        .then(
                            if (selected) {
                                Modifier.border(
                                    width = 0.8.dp,
                                    brush = Brush.linearGradient(
                                        listOf(theme.glassSpecularTop, theme.glassSpecularMid)
                                    ),
                                    shape = RoundedCornerShape(22.dp)
                                )
                            } else Modifier
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = theme.textPrimary),
                            onClick = { onSelect(item.route) }
                        )
                        .padding(horizontal = 10.dp)
                        .testTag(item.testTag)
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = labelTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
