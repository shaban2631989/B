package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Interactive Card with clear D-pad/Android TV focus highlight (gold ring + subtle scale lift)
 * while maintaining standard Material 3 touch ripple on phones and tablets.
 */
@Composable
fun FocusAwareCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    colors: CardColors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ),
    elevation: CardElevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    defaultBorder: BorderStroke? = BorderStroke(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    ),
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "tv_focus_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) MaterialTheme.colorScheme.secondary
        else defaultBorder?.let { MaterialTheme.colorScheme.outlineVariant }
            ?: MaterialTheme.colorScheme.outlineVariant,
        label = "tv_focus_border"
    )
    val effectiveBorder = if (isFocused) {
        BorderStroke(2.5.dp, MaterialTheme.colorScheme.secondary)
    } else {
        defaultBorder?.let { BorderStroke(it.width, borderColor) }
    }

    Card(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics(mergeDescendants = true) {},
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = effectiveBorder,
        interactionSource = interactionSource,
        content = content
    )
}
