package com.example.calculator.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.CalculatorEngine
import com.example.calculator.model.AngleMode
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit

@Composable
fun CalculatorDisplay(
    expression: String,
    previewResult: String?,
    evaluatedResult: String?,
    isError: Boolean,
    errorMessage: String?,
    angleMode: AngleMode,
    memoryValue: Double?,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val view = LocalView.current

    // Auto scroll expression to rightmost character
    LaunchedEffect(expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val copyToClipboard = { textToCopy: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Calculator Result", textToCopy)
        clipboard.setPrimaryClip(clip)
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.displayBg)
            .padding(16.dp)
            .testTag("calculator_display")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            // Top Status Row: Deg/Rad badge, Memory Badge, Backspace button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Angle Mode Pill
                    Surface(
                        shape = CircleShape,
                        color = colors.accent.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = angleMode.name,
                            color = colors.accent,
                            fontFamily = Outfit,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    // Memory Pill if active
                    if (memoryValue != null) {
                        Surface(
                            shape = CircleShape,
                            color = colors.accent.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "M: ${CalculatorEngine.formatNumber(memoryValue)}",
                                color = colors.accent,
                                fontFamily = Outfit,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Copy & Backspace actions
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (evaluatedResult != null || expression.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                val text = evaluatedResult ?: previewResult ?: expression
                                if (text.isNotEmpty()) copyToClipboard(text)
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("btn_copy_display")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy result",
                                tint = colors.displayText.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (expression.isNotEmpty()) {
                        IconButton(
                            onClick = onBackspace,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("btn_backspace")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Delete",
                                tint = colors.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Expression View with Horizontal Scroll
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (expression.isEmpty()) "0" else expression,
                    color = if (expression.isEmpty()) colors.displayText.copy(alpha = 0.35f) else colors.displayText,
                    fontFamily = JetBrainsMono,
                    fontSize = if (expression.length > 14) 28.sp else 38.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.testTag("expression_text")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Evaluated Result or Live Preview or Error
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (isError) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("error_badge")
                    ) {
                        Text(
                            text = errorMessage ?: "Error",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontFamily = Outfit,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("error_text")
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedVisibility(
                            visible = evaluatedResult != null || previewResult != null,
                            enter = fadeIn() + slideInVertically { it / 2 },
                            exit = fadeOut() + slideOutVertically { it / 2 }
                        ) {
                            val displayText = evaluatedResult ?: previewResult ?: ""
                            Text(
                                text = if (displayText.isNotEmpty()) "= $displayText" else "",
                                color = colors.displayPreview,
                                fontFamily = JetBrainsMono,
                                fontSize = if (evaluatedResult != null) 30.sp else 22.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                modifier = Modifier
                                    .clickable {
                                        if (displayText.isNotEmpty()) copyToClipboard(displayText)
                                    }
                                    .testTag("preview_result_text")
                            )
                        }
                    }
                }
            }
        }
    }
}
