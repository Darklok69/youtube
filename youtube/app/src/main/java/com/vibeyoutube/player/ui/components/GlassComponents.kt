package com.vibeyoutube.player.ui.components

import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ComposedModifier
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Rect
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.RenderEffect.Companion.createBlurEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibeyoutube.player.R

// ==================== GLASS SURFACE ====================

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    elevation: GlassElevation = GlassElevation.Level1,
    shape: RoundedCornerShape = MaterialTheme.shapes.medium,
    contentColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    borderEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val glassSurface = colors.glassSurface
    val glassBorder = colors.glassBorder
    val glassHighlight = colors.glassHighlight
    val glassShadow = colors.glassShadow

    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by androidx.compose.foundation.interaction.collectIsPressedAsState(interactionSource)
    val hover by androidx.compose.foundation.interaction.collectIsHoveredAsState(interactionSource)

    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )

    val hoverElevation by animateFloatAsState(
        targetValue = if (hover) elevation.hoverFactor else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Background blur layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glassSurface.copy(alpha = 0.9f))
                .clip(shape)
        ) {}

        // Highlight overlay (top edge catch light)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            glassHighlight.copy(alpha = 0.15f * hoverElevation),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = 60f
                    )
                )
                .clip(shape)
        ) {}

        // Border
        if (borderEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(1.dp, glassBorder.copy(alpha = 0.3f * hoverElevation), shape)
                    .clip(shape)
            ) {}
        }

        // Inner glow (top inner edge)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            glassHighlight.copy(alpha = 0.08f * hoverElevation),
                            Color.Transparent
                        ),
                        startY = 1f,
                        endY = 30f
                    )
                )
                .clip(shape)
        ) {}

        // Content
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.ContentColorLocal provides contentColor
            ) {
                content()
            }
        }

        // Shadow (behind everything)
        if (elevation != GlassElevation.None) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.radialGradient(
                            center = androidx.compose.ui.geometry.Offset(
                                modifier.measure { it.width / 2f }.toFloat(),
                                modifier.measure { it.height }.toFloat()
                            ),
                            radius = modifier.measure { max(it.width, it.height) / 2f }.toFloat(),
                            colors = listOf(
                                glassShadow.copy(alpha = (0.15f * elevation.factor * hoverElevation)),
                                Color.Transparent
                            )
                        )
                    )
                    .clip(shape)
                    .graphicsLayer {
                        this.translationZ = elevation.shadowOffset * hoverElevation
                    }
            ) {}
        }
    }
}

// Glass elevation levels
sealed class GlassElevation(val factor: Float, val shadowOffset: Float, val hoverFactor: Float) {
    object None : GlassElevation(0f, 0f, 1f)
    object Level1 : GlassElevation(1f, 4f, 1.2f)
    object Level2 : GlassElevation(1.5f, 8f, 1.3f)
    object Level3 : GlassElevation(2f, 16f, 1.5f)
    object Level4 : GlassElevation(3f, 24f, 1.8f)
}

// ==================== GLASS CARD ====================

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevation: GlassElevation = GlassElevation.Level1,
    shape: RoundedCornerShape = MaterialTheme.shapes.medium,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by androidx.compose.foundation.interaction.collectIsPressedAsState(interactionSource)
    val hover by androidx.compose.foundation.interaction.collectIsHoveredAsState(interactionSource)
    val focus by androidx.compose.foundation.interaction.collectIsFocusedAsState(interactionSource)

    val colors = MaterialTheme.colorScheme

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = null,
                interactionSource = interactionSource,
                enabled = enabled
            )
            .graphicsLayer {
                this.alpha = if (enabled) 1f else 0.5f
            },
        elevation = elevation,
        shape = shape,
        borderEnabled = true
    ) {
        content()
    }
}

// ==================== GLASS BUTTON ====================

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    elevation: GlassElevation = GlassElevation.Level1,
    shape: RoundedCornerShape = MaterialTheme.shapes.medium,
    colors: ButtonColors = ButtonColors(),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by androidx.compose.foundation.interaction.collectIsPressedAsState(interactionSource)
    val hover by androidx.compose.foundation.interaction.collectIsHoveredAsState(interactionSource)

    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )

    GlassSurface(
        modifier = modifier
            .combinedClickable(
                onClick = { if (enabled) onClick() },
                onLongClick = null,
                interactionSource = interactionSource,
                enabled = enabled
            )
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled) 1f else 0.5f
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        elevation = elevation,
        shape = shape,
        borderEnabled = true,
        contentColor = colors.contentColor(enabled)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
        }
    }
}

@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    elevation: GlassElevation = GlassElevation.Level1,
    shape: RoundedCornerShape = MaterialTheme.shapes.medium,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by androidx.compose.foundation.interaction.collectIsPressedAsState(interactionSource)

    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )

    GlassSurface(
        modifier = modifier
            .combinedClickable(
                onClick = { if (enabled) onClick() },
                onLongClick = null,
                interactionSource = interactionSource,
                enabled = enabled
            )
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled) 1f else 0.5f
            }
            .size(40.dp)
            .padding(8.dp),
        elevation = elevation,
        shape = shape,
        borderEnabled = true
    ) {
        content()
    }
}

data class ButtonColors(
    val containerColor: (Boolean) -> Color = { enabled ->
        if (enabled) MaterialTheme.colorScheme.glassSurface else MaterialTheme.colorScheme.glassSurface.copy(alpha = 0.3f)
    },
    val contentColor: (Boolean) -> Color = { enabled ->
        if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    },
    val borderColor: (Boolean) -> Color = { enabled ->
        if (enabled) MaterialTheme.colorScheme.glassBorder else MaterialTheme.colorScheme.glassBorder.copy(alpha = 0.3f)
    }
)

// ==================== GLASS TEXT FIELD ====================

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: androidx.compose.ui.text.input.KeyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default,
    keyboardActions: androidx.compose.ui.text.input.KeyboardActions = androidx.compose.ui.text.input.KeyboardActions.Default,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val focus by androidx.compose.foundation.interaction.collectIsFocusedAsState(interactionSource)
    val hover by androidx.compose.foundation.interaction.collectIsHoveredAsState(interactionSource)

    val colors = MaterialTheme.colorScheme
    val containerColor = if (isError) colors.errorContainer.copy(alpha = 0.5f)
    else if (focus) colors.glassSurfaceVariant.copy(alpha = 0.9f)
    else colors.glassSurface.copy(alpha = 0.7f)

    val borderColor = if (isError) colors.error.copy(alpha = 0.8f)
    else if (focus) colors.primary.copy(alpha = 0.8f)
    else if (hover) colors.glassBorder.copy(alpha = 0.6f)
    else colors.glassBorder.copy(alpha = 0.3f)

    androidx.compose.material3.TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = label?.let { { androidx.compose.material3.Text(it, style = MaterialTheme.typography.bodySmall) } },
        placeholder = placeholder?.let { { androidx.compose.material3.Text(it, style = MaterialTheme.typography.bodyMedium) } },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        isError = isError,
        enabled = enabled,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        colors = androidx.compose.material3.TextFieldDefaults.colors(
            containerColor = containerColor,
            focusedContainerColor = containerColor,
            disabledContainerColor = colors.glassSurface.copy(alpha = 0.3f),
            borderColor = borderColor,
            focusedBorderColor = borderColor,
            disabledBorderColor = colors.glassBorder.copy(alpha = 0.2f),
            cursorColor = colors.primary,
            labelColor = colors.onSurfaceVariant,
            focusedLabelColor = colors.primary,
            placeholderColor = colors.onSurfaceVariant.copy(alpha = 0.6f),
            disabledPlaceholderColor = colors.onSurfaceVariant.copy(alpha = 0.38f),
            textColor = colors.onSurface,
            disabledTextColor = colors.onSurface.copy(alpha = 0.38f),
            leadingIconColor = colors.onSurfaceVariant,
            trailingIconColor = colors.onSurfaceVariant,
            focusedLeadingIconColor = colors.primary,
            focusedTrailingIconColor = colors.primary,
            errorColor = colors.error,
            errorContainerColor = colors.errorContainer,
            disabledErrorColor = colors.error.copy(alpha = 0.38f)
        )
    )
}

// ==================== GLASS BOTTOM NAV ====================

@Composable
fun GlassBottomNavigation(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.glassSurface.copy(alpha = 0.85f),
    content: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(bottom = 16.dp) // Safe area
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        backgroundColor.copy(alpha = 0f),
                        backgroundColor.copy(alpha = 0.3f),
                        backgroundColor
                    )
                )
            )
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
    ) {
        // Blur background
        androidx.compose.ui.graphics.RenderEffect.createBlurEffect(
            radiusX = 20f,
            radiusY = 20f,
            tileMode = androidx.compose.ui.graphics.TileMode.Decal
        ).also { blur ->
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalRenderEffect provides blur
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    content()
                }
            }
        }
    }
}

// ==================== GLASS APP BAR ====================

@Composable
fun GlassTopAppBar(
    modifier: Modifier = Modifier,
    title: @Composable (() -> Unit)? = null,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    backgroundColor: Color = MaterialTheme.colorScheme.glassSurface.copy(alpha = 0.85f),
    scrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(top = 16.dp) // Status bar
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        backgroundColor.copy(alpha = 0f),
                        backgroundColor.copy(alpha = 0.3f),
                        backgroundColor
                    )
                )
            )
            .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
    ) {
        androidx.compose.ui.graphics.RenderEffect.createBlurEffect(
            radiusX = 20f,
            radiusY = 20f,
            tileMode = androidx.compose.ui.graphics.TileMode.Decal
        ).also { blur ->
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalRenderEffect provides blur
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navigationIcon?.invoke()

                    title?.let { t ->
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.weight(1f).padding(start = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            t()
                        }
                    }

                    Row(
                        modifier = Modifier.padding(end = 8.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                    ) {
                        actions()
                    }
                }
            }
        }
    }
}

// ==================== GLASS MODAL BOTTOM SHEET ====================

@Composable
fun GlassModalBottomSheet(
    sheetState: androidx.compose.material3.ModalBottomSheetState,
    sheetShape: RoundedCornerShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    sheetContent: @Composable () -> Unit
) {
    androidx.compose.material3.ModalBottomSheetLayout(
        sheetState = sheetState,
        sheetShape = sheetShape,
        sheetContent = {
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(sheetShape),
                elevation = GlassElevation.Level3,
                shape = sheetShape
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Drag handle
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }
                    sheetContent()
                }
            }
        },
        sheetDragHandle = { }
    ) { padding ->
        androidx.compose.foundation.layout.Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Content goes here
        }
    }
}

// ==================== GLASS PROGRESS INDICATOR ====================

@Composable
fun GlassCircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float, // 0f to 1f
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.glassBorder.copy(alpha = 0.3f),
    strokeWidth: androidx.compose.ui.unit.Dp = 3.dp,
    size: androidx.compose.ui.unit.Dp = 24.dp
) {
    androidx.compose.foundation.Canvas(
        modifier = modifier.size(size),
        onDraw = {
            val strokeWidthPx = strokeWidth.toPx()
            val radius = (size.toPx() - strokeWidthPx) / 2
            val center = androidx.compose.ui.geometry.Offset(size.toPx() / 2f, size.toPx() / 2f)

            // Track
            drawCircle(
                color = trackColor,
                center = center,
                radius = radius,
                style = androidx.compose.ui.graphics.Stroke(width = strokeWidthPx, cap = androidx.compose.ui.graphics.Cap.Round)
            )

            // Progress
            if (progress > 0) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = androidx.compose.ui.graphics.Stroke(width = strokeWidthPx, cap = androidx.compose.ui.graphics.Cap.Round)
                )
            }
        }
    )
}

// ==================== GLASS SLIDER ====================

@Composable
fun GlassSlider(
    modifier: Modifier = Modifier,
    value: Float,
    onValueChange: (Float) -> Unit,
    enabled: Boolean = true,
    colors: SliderColors = SliderColors(),
    valueRange: androidx.compose.ui.unit.FloatRange = 0f..1f
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by androidx.compose.foundation.interaction.collectIsPressedAsState(interactionSource)
    val hover by androidx.compose.foundation.interaction.collectIsHoveredAsState(interactionSource)

    val trackColor = if (enabled) colors.trackColor else colors.trackColor.copy(alpha = 0.3f)
    val activeTrackColor = if (enabled) colors.activeTrackColor else colors.activeTrackColor.copy(alpha = 0.3f)
    val thumbColor = if (enabled) colors.thumbColor else colors.thumbColor.copy(alpha = 0.3f)

    androidx.compose.material3.Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .combinedClickable(
                onClick = { /* handled by slider */ },
                onLongClick = null,
                interactionSource = interactionSource,
                enabled = enabled
            ),
        enabled = enabled,
        valueRange = valueRange,
        interactionSource = interactionSource,
        colors = androidx.compose.material3.SliderDefaults.colors(
            thumbColor = thumbColor,
            activeTrackColor = activeTrackColor,
            inactiveTrackColor = trackColor,
            disabledThumbColor = thumbColor.copy(alpha = 0.38f),
            disabledActiveTrackColor = activeTrackColor.copy(alpha = 0.38f),
            disabledInactiveTrackColor = trackColor.copy(alpha = 0.38f),
            tickColor = Color.Transparent,
            tickColorDisabled = Color.Transparent
        ),
        thumb = { _, _, enabled, pressed, hovered, _ ->
            val thumbSize = if (pressed || hovered) 20.dp else 16.dp
            Box(
                modifier = Modifier
                    .size(thumbSize)
                    .background(thumbColor, androidx.compose.foundation.shape.CircleShape)
                    .shadow(2.dp, shape = androidx.compose.foundation.shape.CircleShape, color = thumbColor.copy(alpha = 0.3f))
            )
        }
    )
}

data class SliderColors(
    val trackColor: Color = MaterialTheme.colorScheme.glassBorder.copy(alpha = 0.3f),
    val activeTrackColor: Color = MaterialTheme.colorScheme.primary,
    val thumbColor: Color = MaterialTheme.colorScheme.primary
)

// ==================== SHIMMER LOADING ====================

@Composable
fun GlassShimmer(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = MaterialTheme.shapes.medium
) {
    val colors = MaterialTheme.colorScheme
    val baseColor = colors.glassSurfaceVariant.copy(alpha = 0.5f)
    val highlightColor = colors.glassHighlight.copy(alpha = 0.3f)

    val animatedAlpha = rememberInfiniteTransition(label = "shimmer")
        .animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(1500, delayMillis = 500, easing = androidx.compose.animation.core.LinearEasing),
                repeatMode = androidx.compose.animation.core.RepeatMode.Restart
            ),
            label = "shimmerAlpha"
        )

    val gradient = androidx.compose.ui.graphics.Brush.horizontalGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        startX = -1f + animatedAlpha.value * 2f,
        endX = 1f + animatedAlpha.value * 2f
    )

    Box(
        modifier = modifier
            .background(gradient)
            .clip(shape)
    )
}

// ==================== EXTENSION FUNCTIONS ====================

@Composable
fun Modifier.glassSurface(
    elevation: GlassElevation = GlassElevation.Level1,
    shape: RoundedCornerShape = MaterialTheme.shapes.medium,
    borderEnabled: Boolean = true
): Modifier = this.then(GlassSurfaceModifier(elevation, shape, borderEnabled))

private class GlassSurfaceModifier(
    private val elevation: GlassElevation,
    private val shape: RoundedCornerShape,
    private val borderEnabled: Boolean
) : ComposedModifier {
    override fun composed(modifier: Modifier) = modifier
        .background(MaterialTheme.colorScheme.glassSurface.copy(alpha = 0.9f), shape)
        .border(if (borderEnabled) 1.dp else 0.dp, MaterialTheme.colorScheme.glassBorder.copy(alpha = 0.3f), shape)
        .clip(shape)
}

fun Modifier.glassBorder(
    color: Color = MaterialTheme.colorScheme.glassBorder,
    width: androidx.compose.ui.unit.Dp = 1.dp,
    shape: RoundedCornerShape = MaterialTheme.shapes.medium
) = this.then(GlassBorderModifier(color, width, shape))

private class GlassBorderModifier(
    private val color: Color,
    private val width: androidx.compose.ui.unit.Dp,
    private val shape: RoundedCornerShape
) : ComposedModifier {
    override fun composed(modifier: Modifier) = modifier
        .border(width, color, shape)
}

@Composable
fun GlassDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.divider,
    thickness: androidx.compose.ui.unit.Dp = 1.dp
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .background(color)
    )
}