package com.example.calculator.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.LocalHapticEnabled
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * GPU-accelerated staggered entrance animation (alpha, slideY, scale) with zero relayout overhead.
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    delayPerItemMs: Int = 28,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(24f) }
    val scale = remember { Animatable(0.95f) }

    LaunchedEffect(Unit) {
        val staggerDelay = (index.coerceIn(0, 10) * delayPerItemMs).toLong()
        if (staggerDelay > 0L) delay(staggerDelay)
        launch { alpha.animateTo(1f, tween(durationMillis = 220)) }
        launch { offsetY.animateTo(0f, ZxMotion.defaultSpatialSpring()) }
        launch { scale.animateTo(1f, ZxMotion.bouncySpring()) }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = offsetY.value
            this.scaleX = scale.value
            this.scaleY = scale.value
        }
    ) {
        content()
    }
}

/**
 * Expressive M3 FilledTonalIconButton with spring press squish and corner morphing.
 */
@Composable
fun BouncyIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    size: Dp = 40.dp,
    enabled: Boolean = true,
    testTag: String? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.88f else 1f,
        animationSpec = ZxMotion.bouncySpring(),
        label = "bouncy_icon_scale"
    )
    val cornerPercent by animateIntAsState(
        targetValue = if (isPressed && enabled) 30 else 50,
        animationSpec = ZxMotion.morphSpring(),
        label = "bouncy_icon_corner"
    )
    val animContainer by animateColorAsState(containerColor, ZxMotion.colorSpring, label = "bouncy_icon_bg")
    val animContent by animateColorAsState(contentColor, ZxMotion.colorSpring, label = "bouncy_icon_fg")

    FilledTonalIconButton(
        onClick = {
            if (hapticEnabled) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(cornerPercent),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = animContainer,
            contentColor = animContent
        ),
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        content()
    }
}

/**
 * M3 Copy button that morphs into a checkmark pill with bouncy spring feedback for 1.3s.
 */
@Composable
fun AnimatedCopyButton(
    onCopy: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    var copied by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    val effectiveBg = if (copied) MaterialTheme.colorScheme.primaryContainer else containerColor
    val effectiveFg = if (copied) MaterialTheme.colorScheme.onPrimaryContainer else contentColor

    BouncyIconButton(
        onClick = {
            if (hapticEnabled) {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
            onCopy()
            copied = true
            scope.launch {
                delay(1300L)
                copied = false
            }
        },
        containerColor = effectiveBg,
        contentColor = effectiveFg,
        size = size,
        testTag = testTag,
        modifier = modifier
    ) {
        AnimatedContent(
            targetState = copied,
            transitionSpec = { ZxMotion.iconMorphTransition() },
            label = "copy_check_morph"
        ) { isCopied ->
            Icon(
                imageVector = if (isCopied) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                contentDescription = if (isCopied) "Copied" else contentDescription,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Expressive M3 hero surface with breathing aurora radial gradients and a pulse wave trigger.
 */
@Composable
fun AmbientM3HeroCard(
    modifier: Modifier = Modifier,
    pulseTrigger: Int = 0,
    borderColor: Color? = null,
    shape: Shape = RoundedCornerShape(28.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    tonalElevation: Dp = 2.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val calcColors = LocalCalculatorColors.current
    val primaryGlow = MaterialTheme.colorScheme.primaryContainer
    val tertiaryGlow = MaterialTheme.colorScheme.tertiaryContainer
    val pulseColor = MaterialTheme.colorScheme.primary

    val infiniteTransition = rememberInfiniteTransition(label = "aurora_breathe")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_drift"
    )

    val pulseProgress = remember { Animatable(1f) }
    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0) {
            pulseProgress.snapTo(0f)
            pulseProgress.animateTo(1f, tween(durationMillis = 620))
        }
    }

    val ambientAlpha = if (calcColors.isAmoled) 0.14f else if (calcColors.isDark) 0.34f else 0.42f
    val animContainer by animateColorAsState(containerColor, ZxMotion.colorSpring, label = "hero_bg")
    val animBorder = borderColor?.let {
        val c by animateColorAsState(it, ZxMotion.colorSpring, label = "hero_border")
        BorderStroke(1.25.dp, c)
    }

    Surface(
        modifier = modifier,
        shape = shape,
        color = animContainer,
        tonalElevation = tonalElevation,
        border = animBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    // Primary ambient radial glow (top-right drifting)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primaryGlow.copy(alpha = ambientAlpha), Color.Transparent),
                            center = Offset(w * (0.85f - 0.18f * drift), h * (0.18f + 0.18f * drift)),
                            radius = (w * 0.62f).coerceAtLeast(1f)
                        ),
                        center = Offset(w * (0.85f - 0.18f * drift), h * (0.18f + 0.18f * drift)),
                        radius = (w * 0.62f).coerceAtLeast(1f)
                    )
                    // Tertiary ambient radial glow (bottom-left drifting)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(tertiaryGlow.copy(alpha = ambientAlpha * 0.85f), Color.Transparent),
                            center = Offset(w * (0.15f + 0.16f * drift), h * (0.85f - 0.15f * drift)),
                            radius = (w * 0.54f).coerceAtLeast(1f)
                        ),
                        center = Offset(w * (0.15f + 0.16f * drift), h * (0.85f - 0.15f * drift)),
                        radius = (w * 0.54f).coerceAtLeast(1f)
                    )
                    // Expanding radial pulse wave on calculation / highlight trigger
                    val p = pulseProgress.value
                    if (p < 0.999f) {
                        val maxR = (w.coerceAtLeast(h) * 1.1f).coerceAtLeast(1f)
                        val waveRadius = maxR * p
                        val waveAlpha = (1f - p) * 0.36f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    pulseColor.copy(alpha = waveAlpha),
                                    Color.Transparent
                                ),
                                center = Offset(w * 0.9f, h * 0.78f),
                                radius = waveRadius.coerceAtLeast(1f)
                            ),
                            center = Offset(w * 0.9f, h * 0.78f),
                            radius = waveRadius.coerceAtLeast(1f)
                        )
                        drawCircle(
                            color = pulseColor.copy(alpha = waveAlpha * 0.7f),
                            center = Offset(w * 0.9f, h * 0.78f),
                            radius = waveRadius.coerceAtLeast(1f),
                            style = Stroke(width = 3.dp.toPx() * (1f - p * 0.6f))
                        )
                    }
                },
            content = content
        )
    }
}

/**
 * Odometer-style rolling digit counter for short/medium numeric outputs.
 * Falls back gracefully to whole-string AnimatedContent for very long strings (> 24 chars).
 */
@Composable
fun RollingDigitsText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.End
) {
    if (text.length > 24 || text.isEmpty()) {
        AnimatedContent(
            targetState = text,
            transitionSpec = { ZxMotion.numberTickerTransition(up = true) },
            label = "rolling_text_fallback",
            modifier = modifier
        ) { current ->
            Text(
                text = current,
                style = style.copy(fontFeatureSettings = "tnum"),
                color = color,
                maxLines = maxLines,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = textAlign
            )
        }
        return
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = when (textAlign) {
            TextAlign.Start, TextAlign.Left -> Arrangement.Start
            TextAlign.Center -> Arrangement.Center
            else -> Arrangement.End
        }
    ) {
        val len = text.length
        for (i in 0 until len) {
            // Key from the right so decimal/place-value columns stay anchored when digits shift
            val slotKey = len - 1 - i
            val ch = text[i]
            key(slotKey) {
                AnimatedContent(
                    targetState = ch,
                    transitionSpec = { ZxMotion.numberTickerTransition(up = true) },
                    label = "digit_slot_$slotKey"
                ) { digit ->
                    Text(
                        text = digit.toString(),
                        style = style.copy(fontFeatureSettings = "tnum"),
                        color = color,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Expressive M3 pill-shaped dual-segment animated ratio bar for financial/tool breakdowns.
 */
@Composable
fun AnimatedBreakdownBar(
    primaryFraction: Float,
    primaryLabel: String,
    secondaryLabel: String,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.tertiary,
    modifier: Modifier = Modifier
) {
    val clamped = primaryFraction.coerceIn(0f, 1f)
    val animatedPrimary by animateFloatAsState(
        targetValue = clamped,
        animationSpec = ZxMotion.defaultSpatialSpring(),
        label = "breakdown_primary"
    )
    val secondaryFraction = (1f - animatedPrimary).coerceAtLeast(0f)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (animatedPrimary > 0.005f) {
                Box(
                    modifier = Modifier
                        .weight(animatedPrimary.coerceAtLeast(0.005f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(primaryColor)
                )
            }
            if (secondaryFraction > 0.005f) {
                Box(
                    modifier = Modifier
                        .weight(secondaryFraction.coerceAtLeast(0.005f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(secondaryColor)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = primaryLabel,
                    fontFamily = Outfit,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(secondaryColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = secondaryLabel,
                    fontFamily = Outfit,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
