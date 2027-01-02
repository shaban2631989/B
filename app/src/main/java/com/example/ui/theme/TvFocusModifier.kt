package com.example.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/**
 * TV Remote focus effect modifier:
 * Scales up item (1.08x - 1.15x), adds glowing elevation shadow and luminous border
 * when navigated by Android TV remote D-Pad.
 */
@Composable
fun Modifier.tvFocusable(
    shape: Shape = RoundedCornerShape(16.dp),
    focusedScale: Float = 1.09f,
    focusedElevation: Dp = 14.dp,
    glowColor: Color = Color(0xFF10B981), // Emerald luminous glow
    borderColor: Color = Color(0xFFF59E0B), // Radiant gold highlight
    borderWidth: Dp = 2.dp,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null
): Modifier {
    if (!enabled) return this
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1.0f,
        animationSpec = tween(durationMillis = 180),
        label = "tv_focus_scale"
    )
    val elevation by animateDpAsState(
        targetValue = if (isFocused) focusedElevation else 0.dp,
        animationSpec = tween(durationMillis = 180),
        label = "tv_focus_elevation"
    )

    val currentBorder = if (isFocused) BorderStroke(borderWidth, borderColor) else null

    return this
        .onFocusChanged { isFocused = it.isFocused }
        .zIndex(if (isFocused) 10f else 0f)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.shape = shape
            clip = false
        }
        .shadow(
            elevation = elevation,
            shape = shape,
            spotColor = glowColor,
            ambientColor = glowColor
        )
        .then(
            if (currentBorder != null) Modifier.border(currentBorder, shape) else Modifier
        )
        .focusable()
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = glowColor),
                    onClick = onClick
                )
            } else Modifier
        )
}

/**
 * TV Remote focus container for cards and buttons.
 */
@Composable
fun TvFocusBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    focusedScale: Float = 1.09f,
    focusedElevation: Dp = 14.dp,
    glowColor: Color = Color(0xFF10B981),
    borderColor: Color = Color(0xFFF59E0B),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1.0f,
        animationSpec = tween(durationMillis = 180),
        label = "tv_box_scale"
    )
    val elevation by animateDpAsState(
        targetValue = if (isFocused) focusedElevation else 0.dp,
        animationSpec = tween(durationMillis = 180),
        label = "tv_box_elevation"
    )

    val currentBorder = if (isFocused) BorderStroke(2.dp, borderColor) else null

    Box(
        modifier = modifier
            .onFocusChanged { isFocused = it.isFocused }
            .zIndex(if (isFocused) 10f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.shape = shape
                clip = false
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                spotColor = glowColor,
                ambientColor = glowColor
            )
            .then(
                if (currentBorder != null) Modifier.border(currentBorder, shape) else Modifier
            )
            .focusable()
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = glowColor),
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        content(isFocused)
    }
}
