package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TvFocusableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    shape: Shape = RoundedCornerShape(14.dp),
    defaultContainerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    focusedContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    defaultBorderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
    focusedBorderColor: Color = MaterialTheme.colorScheme.primary,
    minWidth: Dp = 48.dp,
    minHeight: Dp = 48.dp,
    scaleOnFocus: Float = 1.045f,
    content: @Composable (isFocused: Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val highlighted = isFocused || isHovered

    val scale by animateFloatAsState(
        targetValue = if (highlighted && enabled) scaleOnFocus else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tv_focus_scale"
    )
    val containerColor by animateColorAsState(
        targetValue = when {
            !enabled -> defaultContainerColor.copy(alpha = 0.45f)
            highlighted -> focusedContainerColor
            selected -> selectedContainerColor
            else -> defaultContainerColor
        },
        label = "tv_focus_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            highlighted && enabled -> focusedBorderColor
            selected -> focusedBorderColor.copy(alpha = 0.7f)
            else -> defaultBorderColor
        },
        label = "tv_focus_border"
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        border = BorderStroke(
            width = if (highlighted && enabled) 2.5.dp else 1.dp,
            color = borderColor
        ),
        tonalElevation = if (highlighted) 8.dp else 1.dp,
        modifier = modifier
            .defaultMinSize(minWidth = minWidth, minHeight = minHeight)
            .scale(scale)
            .then(
                if (highlighted && enabled) {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = shape,
                        ambientColor = focusedBorderColor.copy(alpha = 0.45f),
                        spotColor = focusedBorderColor.copy(alpha = 0.55f)
                    )
                } else {
                    Modifier
                }
            )
    ) {
        content(highlighted)
    }
}

fun Modifier.tvFocusScale(
    isFocused: Boolean,
    scaleAmount: Float = 1.04f
): Modifier = composed {
    val animated by animateFloatAsState(
        targetValue = if (isFocused) scaleAmount else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tv_scale_mod"
    )
    scale(animated)
}

val TvBarButtonPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
