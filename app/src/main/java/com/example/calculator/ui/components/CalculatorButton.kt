package com.example.calculator.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
    enabled: Boolean = true,
    isActive: Boolean = false,
    animateTextChange: Boolean = false,
    leadingIcon: ImageVector? = null,
    tonalElevation: Dp = 0.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    // GPU-accelerated spring scale for press squish and disabled state
    val pressScale by animateFloatAsState(
        targetValue = when {
            !enabled -> 0.94f
            isPressed -> 0.90f
            else -> 1.0f
        },
        animationSpec = ZxMotion.keyPressSpring(),
        label = "m3_key_scale"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.42f,
        animationSpec = ZxMotion.defaultSpatialSpring(),
        label = "m3_key_alpha"
    )

    // Expressive corner morphing: pill (50%) -> squircle (24%) on press, 30% when active
    val cornerPercent by animateIntAsState(
        targetValue = when {
            isPressed && enabled -> 24
            isActive -> 30
            else -> 50
        },
        animationSpec = ZxMotion.morphSpring(),
        label = "m3_key_corner_morph"
    )

    val targetBg = when {
        !enabled -> backgroundColor.copy(alpha = backgroundColor.alpha * 0.35f)
        isPressed -> lerp(backgroundColor, textColor, 0.08f)
        else -> backgroundColor
    }
    val targetFg = if (enabled) textColor else textColor.copy(alpha = textColor.alpha * 0.55f)

    val animBg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = ZxMotion.colorSpring,
        label = "m3_key_bg"
    )
    val animFg by animateColorAsState(
        targetValue = targetFg,
        animationSpec = ZxMotion.colorSpring,
        label = "m3_key_fg"
    )
    val animElevation by animateDpAsState(
        targetValue = if (isPressed && enabled) (tonalElevation + 3.dp) else tonalElevation,
        animationSpec = ZxMotion.fastSpatialSpring(),
        label = "m3_key_elevation"
    )

    val effectiveShape = shape ?: remember(cornerPercent) { RoundedCornerShape(cornerPercent) }

    Surface(
        onClick = {
            if (hapticEnabled) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
            onClick()
        },
        enabled = enabled,
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = contentAlpha
            }
            .sizeIn(minWidth = 48.dp, minHeight = if (isCompact) 44.dp else 56.dp)
            .semantics { contentDescription = contentDesc }
            .testTag(testTag),
        shape = effectiveShape,
        color = animBg,
        contentColor = animFg,
        tonalElevation = animElevation,
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = animFg,
                    modifier = Modifier.size(if (isCompact) 16.dp else 20.dp)
                )
            }
            if (animateTextChange) {
                AnimatedContent(
                    targetState = text,
                    transitionSpec = { ZxMotion.flipTransition() },
                    label = "m3_key_label_flip"
                ) { label ->
                    Text(
                        text = label,
                        color = animFg,
                        fontFamily = Outfit,
                        fontSize = fontSize,
                        fontWeight = fontWeight,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            } else {
                Text(
                    text = text,
                    color = animFg,
                    fontFamily = Outfit,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}
