package com.example.calculator.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.CalculatorEngine
import com.example.calculator.model.AngleMode
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.LocalHapticEnabled
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion
import kotlin.math.roundToInt

private val FUNCTION_TOKENS = listOf("asin", "acos", "atan", "sin", "cos", "tan", "log", "ln")
private val OPERATOR_CHARS = setOf('+', '-', '×', '÷', '^', '%')
private val FUNCTION_CHARS = setOf('(', ')', '√', 'π', 'e', '!')

private fun buildHighlightedExpression(
    text: String,
    operatorColor: Color,
    functionColor: Color,
    defaultColor: Color
): AnnotatedString {
    return buildAnnotatedString {
        append(text)
        addStyle(SpanStyle(color = defaultColor), 0, text.length)
        var i = 0
        while (i < text.length) {
            val matchedFn = FUNCTION_TOKENS.firstOrNull { text.startsWith(it, startIndex = i) }
            if (matchedFn != null) {
                addStyle(
                    SpanStyle(color = functionColor, fontWeight = FontWeight.Medium),
                    i,
                    i + matchedFn.length
                )
                i += matchedFn.length
                continue
            }
            val ch = text[i]
            when {
                ch in OPERATOR_CHARS -> addStyle(
                    SpanStyle(color = operatorColor, fontWeight = FontWeight.Medium),
                    i,
                    i + 1
                )
                ch in FUNCTION_CHARS -> addStyle(
                    SpanStyle(color = functionColor, fontWeight = FontWeight.Medium),
                    i,
                    i + 1
                )
            }
            i++
        }
    }
}

@Composable
fun CalculatorDisplay(
    expression: String,
    previewResult: String?,
    evaluatedResult: String?,
    isError: Boolean,
    errorMessage: String?,
    angleMode: AngleMode,
    showAngleBadge: Boolean,
    memoryValue: Double?,
    cursorPosition: Int = expression.length,
    onCursorChange: (Int) -> Unit = {},
    onPaste: (String) -> Unit = {},
    onToggleAngleMode: () -> Unit = {},
    onMemoryRecall: () -> Unit = {},
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    // Celebratory radial wave trigger when '=' produces an evaluated result
    var evalPulseCount by remember { mutableIntStateOf(0) }
    val resultPopScale = remember { Animatable(1f) }
    LaunchedEffect(evaluatedResult) {
        if (evaluatedResult != null) {
            evalPulseCount++
            resultPopScale.snapTo(1.06f)
            resultPopScale.animateTo(1f, ZxMotion.bouncySpring())
        }
    }

    // Horizontal shake animation on math error
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(isError, errorMessage) {
        if (isError) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    -18f at 60
                    18f at 120
                    -12f at 180
                    12f at 240
                    -6f at 300
                    0f at 360
                }
            )
        }
    }

    LaunchedEffect(expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val copyToClipboard = { textToCopy: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Calculator Result", textToCopy)
        clipboard.setPrimaryClip(clip)
        if (hapticEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    val pasteFromClipboard = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipText = clipboard.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
        if (!clipText.isNullOrBlank()) {
            onPaste(clipText)
        } else {
            Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "display_idle")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )
    val memDotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mem_dot_alpha"
    )

    val borderColor = when {
        isError -> scheme.error.copy(alpha = 0.85f)
        evaluatedResult != null -> scheme.primary.copy(alpha = 0.55f)
        else -> scheme.outlineVariant.copy(alpha = 0.35f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = if (isCompact) 4.dp else 6.dp)
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
    ) {
        AmbientM3HeroCard(
            pulseTrigger = evalPulseCount,
            borderColor = borderColor,
            shape = RoundedCornerShape(28.dp),
            containerColor = scheme.surfaceContainerLow,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("calculator_display")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = if (isCompact) 8.dp else 12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                // Status pills & Paste / Animated Copy row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedVisibility(
                            visible = showAngleBadge || angleMode == AngleMode.RAD,
                            enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                            exit = scaleOut(ZxMotion.fastSpatialSpring()) + fadeOut()
                        ) {
                            Surface(
                                onClick = onToggleAngleMode,
                                shape = CircleShape,
                                color = scheme.primaryContainer,
                                contentColor = scheme.onPrimaryContainer
                            ) {
                                AnimatedContent(
                                    targetState = angleMode.name,
                                    transitionSpec = { ZxMotion.flipTransition() },
                                    label = "angle_badge_text"
                                ) { mode ->
                                    Text(
                                        text = mode,
                                        color = scheme.onPrimaryContainer,
                                        fontFamily = Outfit,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = memoryValue != null,
                            enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                            exit = scaleOut(ZxMotion.fastSpatialSpring()) + fadeOut()
                        ) {
                            Surface(
                                onClick = onMemoryRecall,
                                shape = CircleShape,
                                color = scheme.tertiaryContainer,
                                contentColor = scheme.onTertiaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .alpha(memDotAlpha)
                                            .background(scheme.tertiary, CircleShape)
                                    )
                                    Text(
                                        text = memoryValue?.let { "M ${CalculatorEngine.formatNumber(it)}" } ?: "",
                                        color = scheme.onTertiaryContainer,
                                        fontFamily = Outfit,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BouncyIconButton(
                            onClick = pasteFromClipboard,
                            size = 34.dp,
                            containerColor = scheme.surfaceContainerHigh.copy(alpha = 0.85f),
                            contentColor = scheme.onSurfaceVariant,
                            testTag = "btn_paste_display"
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentPaste,
                                contentDescription = "Paste expression",
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        AnimatedVisibility(
                            visible = evaluatedResult != null || previewResult != null || expression.isNotEmpty(),
                            enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                            exit = scaleOut(ZxMotion.fastSpatialSpring()) + fadeOut()
                        ) {
                            AnimatedCopyButton(
                                onCopy = {
                                    val text = evaluatedResult ?: previewResult ?: expression
                                    if (text.isNotEmpty()) copyToClipboard(text)
                                },
                                contentDescription = "Copy result",
                                size = 34.dp,
                                iconSize = 17.dp,
                                containerColor = scheme.surfaceContainerHigh.copy(alpha = 0.85f),
                                contentColor = scheme.onSurfaceVariant,
                                testTag = "btn_copy_display"
                            )
                        }
                    }
                }

                // Right-aligned syntax-highlighted expression + clickable cursor editing
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    val targetExprSize = when {
                        isCompact && expression.length > 14 -> 22f
                        isCompact -> 28f
                        expression.length > 18 -> 24f
                        expression.length > 12 -> 30f
                        else -> 36f
                    }
                    val animExprSize by animateFloatAsState(
                        targetValue = targetExprSize,
                        animationSpec = ZxMotion.fastSpatialSpring(),
                        label = "expr_font_size"
                    )
                    val exprSize = animExprSize.sp
                    val safeCursor = cursorPosition.coerceIn(0, expression.length)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (expression.isEmpty()) {
                            Text(
                                text = "0",
                                color = colors.displaySecondaryText.copy(alpha = 0.7f),
                                fontFamily = Outfit,
                                fontSize = exprSize,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = exprSize,
                                    fontFeatureSettings = "tnum"
                                ),
                                modifier = Modifier.testTag("expression_text")
                            )
                        } else {
                            val before = expression.substring(0, safeCursor)
                            val after = expression.substring(safeCursor)
                            val styledBefore = remember(before, scheme.primary, scheme.tertiary, colors.displayText) {
                                buildHighlightedExpression(before, scheme.primary, scheme.tertiary, colors.displayText)
                            }
                            val styledAfter = remember(after, scheme.primary, scheme.tertiary, colors.displayText) {
                                buildHighlightedExpression(after, scheme.primary, scheme.tertiary, colors.displayText)
                            }
                            // Keep testTag("expression_text") on the combined semantics node for UI tests
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.testTag("expression_text")
                            ) {
                                if (before.isNotEmpty()) {
                                    Text(
                                        text = styledBefore,
                                        fontFamily = Outfit,
                                        fontSize = exprSize,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontSize = exprSize,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        modifier = Modifier.clickable {
                                            onCursorChange((safeCursor - 1).coerceAtLeast(0))
                                        }
                                    )
                                }
                                if (evaluatedResult == null) {
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 1.5.dp)
                                            .width(2.5.dp)
                                            .height((exprSize.value * 0.9f).dp)
                                            .alpha(cursorAlpha)
                                            .background(scheme.primary, RoundedCornerShape(2.dp))
                                    )
                                }
                                if (after.isNotEmpty()) {
                                    Text(
                                        text = styledAfter,
                                        fontFamily = Outfit,
                                        fontSize = exprSize,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontSize = exprSize,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        modifier = Modifier.clickable {
                                            onCursorChange((safeCursor + 1).coerceAtMost(expression.length))
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(if (isCompact) 2.dp else 6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isCompact) 38.dp else 54.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isError,
                            enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                            exit = scaleOut(ZxMotion.fastSpatialSpring()) + fadeOut()
                        ) {
                            Surface(
                                color = scheme.errorContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("error_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = scheme.onErrorContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = errorMessage ?: "Error",
                                        color = scheme.onErrorContainer,
                                        fontFamily = Outfit,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.testTag("error_text")
                                    )
                                }
                            }
                        }

                        val displayText = evaluatedResult ?: previewResult ?: ""
                        androidx.compose.animation.AnimatedVisibility(
                            visible = !isError && displayText.isNotEmpty(),
                            enter = fadeIn(tween(150)) + scaleIn(
                                initialScale = 0.90f,
                                animationSpec = ZxMotion.bouncySpring()
                            ),
                            exit = fadeOut(tween(120))
                        ) {
                            val isFinal = evaluatedResult != null
                            val targetResultSize = when {
                                isCompact && displayText.length > 14 -> 22f
                                isCompact -> 26f
                                isFinal && displayText.length > 12 -> 30f
                                isFinal -> 40f
                                else -> 26f
                            }
                            val animResultSize by animateFloatAsState(
                                targetValue = targetResultSize,
                                animationSpec = ZxMotion.fastSpatialSpring(),
                                label = "result_font_size"
                            )
                            val resultColor = if (isFinal) {
                                colors.displayResult
                            } else {
                                colors.displayResult.copy(alpha = 0.78f)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = resultPopScale.value
                                        scaleY = resultPopScale.value
                                    }
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (displayText.isNotEmpty()) copyToClipboard(displayText)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "= ",
                                    color = resultColor.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = (animResultSize * 0.85f).sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                RollingDigitsText(
                                    text = displayText,
                                    color = resultColor,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = animResultSize.sp,
                                        fontWeight = if (isFinal) FontWeight.Bold else FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.testTag("preview_result_text")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
