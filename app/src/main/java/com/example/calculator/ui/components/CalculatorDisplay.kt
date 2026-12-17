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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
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
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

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
            if (hapticEnabled) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
            onPaste(clipText)
        } else {
            Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "cursor_blink")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .padding(horizontal = 24.dp, vertical = if (isCompact) 6.dp else 12.dp)
            .testTag("calculator_display"),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
    ) {
        // Status badges & copy / paste row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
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
                        shape = RoundedCornerShape(8.dp),
                        color = colors.surfaceContainerHigh
                    ) {
                        AnimatedContent(
                            targetState = angleMode.name,
                            transitionSpec = { ZxMotion.numberTickerTransition(up = true) },
                            label = "angle_badge_text"
                        ) { mode ->
                            Text(
                                text = mode,
                                color = colors.accent,
                                fontFamily = Outfit,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
                        shape = RoundedCornerShape(8.dp),
                        color = colors.surfaceContainerHigh
                    ) {
                        Text(
                            text = memoryValue?.let { "M ${CalculatorEngine.formatNumber(it)}" } ?: "",
                            color = colors.accent,
                            fontFamily = Outfit,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = pasteFromClipboard,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("btn_paste_display")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentPaste,
                        contentDescription = "Paste expression",
                        tint = colors.displaySecondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(
                    visible = evaluatedResult != null || previewResult != null || expression.isNotEmpty(),
                    enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    IconButton(
                        onClick = {
                            val text = evaluatedResult ?: previewResult ?: expression
                            if (text.isNotEmpty()) copyToClipboard(text)
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("btn_copy_display")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy result",
                            tint = colors.displaySecondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Right-aligned expression (with clickable cursor editing!) and animated result ticker
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom
        ) {
            val exprSize = when {
                isCompact && expression.length > 14 -> 24.sp
                isCompact -> 30.sp
                expression.length > 18 -> 26.sp
                expression.length > 12 -> 32.sp
                else -> 38.sp
            }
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
                        color = colors.displaySecondaryText,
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
                    // Keep testTag("expression_text") on the combined semantics node for UI tests
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("expression_text")
                    ) {
                        if (before.isNotEmpty()) {
                            Text(
                                text = before,
                                color = colors.displayText,
                                fontFamily = Outfit,
                                fontSize = exprSize,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = exprSize,
                                    fontFeatureSettings = "tnum"
                                ),
                                modifier = Modifier.clickable {
                                    // Jump cursor slightly back for quick mid-expression edit
                                    onCursorChange((safeCursor - 1).coerceAtLeast(0))
                                }
                            )
                        }
                        if (evaluatedResult == null) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 1.dp)
                                    .width(2.5.dp)
                                    .height((exprSize.value * 0.9f).dp)
                                    .alpha(cursorAlpha)
                                    .background(colors.accent, RoundedCornerShape(2.dp))
                            )
                        }
                        if (after.isNotEmpty()) {
                            Text(
                                text = after,
                                color = colors.displayText,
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

            Spacer(modifier = Modifier.height(if (isCompact) 4.dp else 8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompact) 40.dp else 54.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                this@Column.AnimatedVisibility(
                    visible = isError,
                    enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("error_badge")
                    ) {
                        Text(
                            text = errorMessage ?: "Error",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontFamily = Outfit,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("error_text")
                        )
                    }
                }

                if (!isError) {
                    val displayText = evaluatedResult ?: previewResult ?: ""
                    this@Column.AnimatedVisibility(
                        visible = displayText.isNotEmpty(),
                        enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.92f, animationSpec = ZxMotion.fastSpatialSpring()),
                        exit = fadeOut(tween(120))
                    ) {
                        val resultSize = when {
                            isCompact -> 28.sp
                            evaluatedResult != null && displayText.length > 12 -> 32.sp
                            evaluatedResult != null -> 40.sp
                            else -> 28.sp
                        }
                        AnimatedContent(
                            targetState = displayText to (evaluatedResult != null),
                            transitionSpec = { ZxMotion.numberTickerTransition(up = targetState.second) },
                            label = "result_ticker"
                        ) { (text, isFinal) ->
                            Text(
                                text = "= $text",
                                color = if (isFinal) {
                                    colors.displayResult
                                } else {
                                    colors.displayResult.copy(alpha = 0.8f)
                                },
                                fontFamily = Outfit,
                                fontSize = resultSize,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = resultSize,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (text.isNotEmpty()) copyToClipboard(text)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .testTag("preview_result_text")
                            )
                        }
                    }
                }
            }
        }
    }
}
