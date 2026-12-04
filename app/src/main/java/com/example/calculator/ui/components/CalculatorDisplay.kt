package com.example.calculator.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.CalculatorEngine
import com.example.calculator.model.AngleMode
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.LocalHapticEnabled
import com.example.ui.theme.Outfit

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
    isCompact: Boolean = false,
    lastAnswer: String? = null,
    onInsertAns: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = if (isCompact) 6.dp else 12.dp)
            .testTag("calculator_display"),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
    ) {
        // Subtle status badges & copy icon row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showAngleBadge || angleMode == AngleMode.RAD) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.surfaceContainerHigh
                    ) {
                        Text(
                            text = angleMode.name,
                            color = colors.accent,
                            fontFamily = Outfit,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                if (memoryValue != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.surfaceContainerHigh
                    ) {
                        Text(
                            text = "M ${CalculatorEngine.formatNumber(memoryValue)}",
                            color = colors.accent,
                            fontFamily = Outfit,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                val unclosedParens = (expression.count { it == '(' } - expression.count { it == ')' }).coerceAtLeast(0)
                if (unclosedParens > 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.surfaceContainerHigh
                    ) {
                        Text(
                            text = "+$unclosedParens )",
                            color = colors.accent,
                            fontFamily = Outfit,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .testTag("badge_unclosed_parens")
                        )
                    }
                }

                if (lastAnswer != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.surfaceContainerHigh,
                        modifier = Modifier
                            .clickable { onInsertAns() }
                            .semantics { contentDescription = "Insert last answer $lastAnswer" }
                            .testTag("btn_insert_ans")
                    ) {
                        Text(
                            text = "Ans",
                            color = colors.accent,
                            fontFamily = Outfit,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (evaluatedResult != null || previewResult != null || expression.isNotEmpty()) {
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

        // Right-aligned expression and result
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val exprSize = when {
                    isCompact && expression.length > 14 -> 24.sp
                    isCompact -> 30.sp
                    expression.length > 18 -> 26.sp
                    expression.length > 12 -> 32.sp
                    else -> 38.sp
                }

                Text(
                    text = if (expression.isEmpty()) "0" else expression,
                    color = if (expression.isEmpty()) {
                        colors.displaySecondaryText
                    } else {
                        colors.displayText
                    },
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
            }

            Spacer(modifier = Modifier.height(if (isCompact) 4.dp else 8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (isCompact) 38.dp else 52.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (isError) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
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
                } else {
                    val displayText = evaluatedResult ?: previewResult ?: ""
                    androidx.compose.animation.AnimatedVisibility(
                        visible = displayText.isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        val resultSize = when {
                            isCompact -> 28.sp
                            evaluatedResult != null && displayText.length > 12 -> 32.sp
                            evaluatedResult != null -> 40.sp
                            else -> 28.sp
                        }
                        Text(
                            text = "= $displayText",
                            color = if (evaluatedResult != null) {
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
                                    if (displayText.isNotEmpty()) copyToClipboard(displayText)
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
