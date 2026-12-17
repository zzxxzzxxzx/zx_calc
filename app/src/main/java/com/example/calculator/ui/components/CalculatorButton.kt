package com.example.calculator.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalHapticEnabled
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion

@Composable
fun CalculatorButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "btn_$text",
    contentDesc: String = text,
    fontSize: TextUnit = 24.sp,
    fontWeight: FontWeight = FontWeight.Medium,
    shape: Shape? = null,
    isCompact: Boolean = false,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    // Expressive M3 tactile spring scale
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.91f else 1.0f,
        animationSpec = ZxMotion.keyPressSpring(),
        label = "m3_key_scale"
    )

    // Expressive M3 corner shape morphing on press (pill -> rounded squircle)
    val cornerPercent by animateIntAsState(
        targetValue = if (isPressed && enabled) 26 else 50,
        animationSpec = ZxMotion.fastSpatialSpring(),
        label = "m3_key_corner_morph"
    )

    // Subtle tonal elevation lift when released / settle on press
    val tonalElevation by animateDpAsState(
        targetValue = if (isPressed && enabled) 6.dp else 0.dp,
        animationSpec = ZxMotion.fastSpatialSpring(),
        label = "m3_key_elevation"
    )

    val effectiveShape = shape ?: RoundedCornerShape(cornerPercent)
    val effectiveAlpha = if (enabled) 1f else 0.35f

    Surface(
        onClick = {
            if (hapticEnabled) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
            onClick()
        },
        enabled = enabled,
        modifier = modifier
            .scale(scale)
            .sizeIn(minWidth = 48.dp, minHeight = if (isCompact) 44.dp else 56.dp)
            .semantics { contentDescription = contentDesc }
            .testTag(testTag),
        shape = effectiveShape,
        color = backgroundColor.copy(alpha = backgroundColor.alpha * effectiveAlpha),
        contentColor = textColor.copy(alpha = textColor.alpha * effectiveAlpha),
        tonalElevation = tonalElevation,
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = textColor.copy(alpha = textColor.alpha * effectiveAlpha),
                fontFamily = Outfit,
                fontSize = fontSize,
                fontWeight = fontWeight,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}
