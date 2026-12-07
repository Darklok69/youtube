package com.vibeyoutube.player.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vibeyoutube.player.ui.theme.glassBorder
import com.vibeyoutube.player.ui.theme.glassHighlight
import com.vibeyoutube.player.ui.theme.glassShadow
import com.vibeyoutube.player.ui.theme.glassSurface
import com.vibeyoutube.player.ui.theme.glassSurfaceVariant

sealed class GlassElevation(val shadowElevation: Dp) {
    object None : GlassElevation(0.dp)
    object Level1 : GlassElevation(2.dp)
    object Level2 : GlassElevation(4.dp)
    object Level3 : GlassElevation(8.dp)
    object Level4 : GlassElevation(12.dp)
}

data class ButtonColors(
    val containerColor: Color = Color(0xFF7C4DFF),
    val contentColor: Color = Color.White,
    val disabledContainerColor: Color = Color.Gray.copy(alpha = 0.3f),
    val disabledContentColor: Color = Color.Gray
)

data class SliderColors(
    val trackColor: Color = Color.LightGray,
    val activeTrackColor: Color = Color(0xFF7C4DFF),
    val thumbColor: Color = Color(0xFF7C4DFF)
)

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    elevation: GlassElevation = GlassElevation.Level1,
    shape: Shape = MaterialTheme.shapes.medium,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderEnabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    val glassBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xC52D3654),
                Color(0xA62E2854),
                Color(0x9B1C4650)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xDFFFFFFF),
                Color(0xBFEFF3FF),
                Color(0xA9E9F7F5)
            )
        )
    }
    val edgeBrush = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.72f else 0.95f),
            scheme.primary.copy(alpha = 0.38f),
            scheme.secondary.copy(alpha = 0.24f),
            Color.White.copy(alpha = 0.20f)
        )
    )

    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent,
        contentColor = contentColor,
        shadowElevation = elevation.shadowElevation,
        border = null
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(glassBrush, shape)
                .then(if (borderEnabled) Modifier.border(BorderStroke(1.dp, edgeBrush), shape) else Modifier),
            content = content
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevation: GlassElevation = GlassElevation.Level1,
    shape: Shape = MaterialTheme.shapes.medium,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    GlassSurface(
        modifier = if (onClick != null) modifier.clickable(enabled = enabled, onClick = onClick) else modifier,
        elevation = elevation,
        shape = shape,
        content = content
    )
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    elevation: GlassElevation = GlassElevation.Level1,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: ButtonColors = ButtonColors(),
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = elevation.shadowElevation),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.containerColor.copy(alpha = 0.86f),
            contentColor = colors.contentColor,
            disabledContainerColor = colors.disabledContainerColor,
            disabledContentColor = colors.disabledContentColor
        ),
        content = content
    )
}

@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    elevation: GlassElevation = GlassElevation.Level1,
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable BoxScope.() -> Unit
) {
    GlassSurface(
        modifier = modifier.size(40.dp).clickable(enabled = enabled, onClick = onClick),
        elevation = elevation,
        shape = shape
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = true,
        placeholder = { if (placeholder.isNotEmpty()) Text(placeholder) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = MaterialTheme.shapes.large
    )
}

@Composable
fun GlassBottomNavigation(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val borderBrush = Brush.linearGradient(
        listOf(Color.White.copy(alpha = 0.62f), MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), Color.White.copy(alpha = 0.2f))
    )
    Surface(
        modifier = modifier,
        color = Color.Transparent,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(MaterialTheme.colorScheme.glassSurfaceVariant, MaterialTheme.colorScheme.glassSurface)
                    )
                )
                .border(BorderStroke(1.dp, borderBrush), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun GlassCircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    progress: Float? = null,
    strokeWidth: Dp = 4.dp,
    size: Dp? = null
) {
    val finalModifier = if (size != null) modifier.size(size) else modifier
    if (progress == null) {
        CircularProgressIndicator(modifier = finalModifier, color = color, strokeWidth = strokeWidth)
    } else {
        CircularProgressIndicator(
            progress = progress.coerceIn(0f, 1f),
            modifier = finalModifier,
            color = color,
            strokeWidth = strokeWidth
        )
    }
}

@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    colors: SliderColors = SliderColors(),
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true
) {
    Slider(
        value = value.coerceIn(valueRange.start, valueRange.endInclusive),
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        colors = SliderDefaults.colors(
            thumbColor = colors.thumbColor,
            activeTrackColor = colors.activeTrackColor,
            inactiveTrackColor = colors.trackColor
        )
    )
}

@Composable
fun GlassShimmer(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            MaterialTheme.colorScheme.glassHighlight.copy(alpha = 0.35f),
            RoundedCornerShape(12.dp)
        )
    )
}

@Composable
fun GlassDivider(modifier: Modifier = Modifier) {
    Divider(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.glassBorder
    )
}
