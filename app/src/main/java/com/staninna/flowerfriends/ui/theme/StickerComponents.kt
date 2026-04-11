package com.staninna.flowerfriends.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun StickerSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color = Cream,
    borderColor: Color = BlossomPalette.outline,
    shadowColor: Color = BlossomPalette.shadow,
    shadowOffsetY: androidx.compose.ui.unit.Dp = 3.dp,
    content: @Composable () -> Unit,
) {
    val tokens = BlossomTheme.tokens
    Box(modifier = modifier) {
        StickerShadow(shape = shape, shadowColor = shadowColor, shadowOffsetY = shadowOffsetY)
        Surface(
            shape = shape,
            color = containerColor,
            border = BorderStroke(tokens.borders.thick, borderColor),
        ) {
            content()
        }
    }
}

@Composable
private fun BoxScope.StickerShadow(
    shape: Shape,
    shadowColor: Color,
    shadowOffsetY: androidx.compose.ui.unit.Dp,
) {
    Box(
        modifier = Modifier
            .matchParentSize()
            .offset(y = shadowOffsetY)
            .background(color = shadowColor, shape = shape),
    )
}

@Composable
fun StickerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = Bubblegum,
    contentColor: Color = Ink,
    shadowColor: Color = BlossomPalette.shadow,
) {
    val tokens = BlossomTheme.tokens
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.collectIsPressedAsState().value
    val scale = animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.55f),
        label = "stickerButtonScale",
    )

    StickerSurface(
        modifier = modifier.scale(scale.value),
        shape = RoundedCornerShape(tokens.radii.field),
        containerColor = if (enabled) containerColor else containerColor.copy(alpha = 0.45f),
        borderColor = BlossomPalette.outline,
        shadowColor = if (enabled) shadowColor else shadowColor.copy(alpha = 0.14f),
        shadowOffsetY = if (pressed) 2.dp else tokens.motion.stickerOffset,
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .offset(y = if (pressed) 1.dp else 0.dp),
            shape = RoundedCornerShape(tokens.radii.field),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = contentColor,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = contentColor.copy(alpha = 0.6f),
            ),
        ) {
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun StickerChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = Color(0xFFFFE7A3),
    unselectedColor: Color = Cloud,
) {
    val tokens = BlossomTheme.tokens
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        border = BorderStroke(tokens.borders.thin, BlossomPalette.outline),
        shape = RoundedCornerShape(tokens.radii.chip),
        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
            containerColor = unselectedColor,
            labelColor = Ink,
            selectedContainerColor = selectedColor,
            selectedLabelColor = Ink,
        ),
        label = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
            )
        },
    )
}

@Composable
fun StickerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    minLines: Int = 1,
    readOnly: Boolean = false,
    placeholder: (@Composable () -> Unit)? = null,
) {
    val tokens = BlossomTheme.tokens
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        readOnly = readOnly,
        singleLine = singleLine,
        minLines = minLines,
        placeholder = placeholder,
        shape = RoundedCornerShape(tokens.radii.field),
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Cream,
            unfocusedContainerColor = Cream,
            disabledContainerColor = Cream,
            focusedBorderColor = BlossomPalette.outline,
            unfocusedBorderColor = BlossomPalette.outline,
            focusedLabelColor = Ink,
            unfocusedLabelColor = BlossomPalette.mutedText,
            cursorColor = Ink,
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
            focusedPlaceholderColor = BlossomPalette.mutedText,
            unfocusedPlaceholderColor = BlossomPalette.mutedText,
        ),
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
            )
        },
    )
}

@Composable
fun StickerSectionTitle(
    eyebrow: String,
    title: String,
    body: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = BlossomPalette.mutedText,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = Ink,
        )
        if (body != null) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = BlossomPalette.mutedText,
            )
        }
    }
}

@Composable
fun StickerBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LemonPop,
) {
    val tokens = BlossomTheme.tokens
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(tokens.radii.bubble),
        color = color,
        border = BorderStroke(tokens.borders.thin, BlossomPalette.outline),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Ink,
        )
    }
}

@Composable
fun StickerPanelBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            brush = Brush.verticalGradient(BlossomPalette.backgroundGradient),
        ),
    )
}

@Composable
fun StickerListItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val tokens = BlossomTheme.tokens
    Surface(
        modifier = if (onClick == null) {
            modifier
        } else {
            modifier.then(Modifier.clickable(onClick = onClick))
        },
        shape = RoundedCornerShape(tokens.radii.field),
        color = Cloud,
        border = BorderStroke(tokens.borders.thin, BlossomPalette.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = Bubblegum,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Ink,
                )
            }
        }
    }
}
