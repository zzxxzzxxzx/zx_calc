package com.example.calculator.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.ProgrammerEngine
import com.example.calculator.model.BitWidth
import com.example.calculator.model.NumberRadix
import com.example.calculator.model.ProgrammerState
import com.example.calculator.ui.components.AnimatedCopyButton
import com.example.calculator.ui.components.CalculatorButton
import com.example.calculator.ui.components.StaggeredEntrance
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgrammerScreen(
    state: ProgrammerState,
    onSelectRadix: (NumberRadix) -> Unit,
    onSelectBitWidth: (BitWidth) -> Unit,
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit,
    onNot: () -> Unit,
    onEquals: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    var showBitGrid by remember { mutableStateOf(false) }

    val copyText = { label: String, text: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Bit width M3 SegmentedButtonRow + Bit-Grid Visualizer FilterChip
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                val widths = BitWidth.entries
                widths.forEachIndexed { index, bw ->
                    val selected = state.bitWidth == bw
                    SegmentedButton(
                        selected = selected,
                        onClick = { onSelectBitWidth(bw) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = widths.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = scheme.primaryContainer,
                            activeContentColor = scheme.onPrimaryContainer,
                            inactiveContainerColor = scheme.surfaceContainerLow,
                            inactiveContentColor = scheme.onSurfaceVariant
                        ),
                        icon = {}
                    ) {
                        Text(
                            text = "${bw.bits}b",
                            fontFamily = Outfit,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            FilterChip(
                selected = showBitGrid,
                onClick = { showBitGrid = !showBitGrid },
                label = {
                    Text(
                        text = "Bits",
                        fontFamily = Outfit,
                        fontSize = 12.sp,
                        fontWeight = if (showBitGrid) FontWeight.Bold else FontWeight.Medium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Memory,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = scheme.tertiaryContainer,
                    selectedLabelColor = scheme.onTertiaryContainer,
                    selectedLeadingIconColor = scheme.onTertiaryContainer,
                    containerColor = scheme.surfaceContainerLow,
                    labelColor = scheme.onSurfaceVariant,
                    iconColor = scheme.onSurfaceVariant
                ),
                border = null,
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Simultaneous radix readouts card (HEX / DEC / OCT / BIN)
        ElevatedCard(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = scheme.surfaceContainerLow),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                NumberRadix.entries.forEach { radix ->
                    val selected = state.radix == radix
                    val rowBg by animateColorAsState(
                        targetValue = if (selected) scheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent,
                        animationSpec = ZxMotion.colorSpring,
                        label = "radix_row_bg_${radix.name}"
                    )
                    val badgeBg by animateColorAsState(
                        targetValue = if (selected) scheme.primary else scheme.surfaceContainerHigh,
                        animationSpec = ZxMotion.colorSpring,
                        label = "radix_badge_bg_${radix.name}"
                    )
                    val badgeFg by animateColorAsState(
                        targetValue = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                        animationSpec = ZxMotion.colorSpring,
                        label = "radix_badge_fg_${radix.name}"
                    )
                    val formatted = ProgrammerEngine.formatValue(state.rawValue, radix, state.bitWidth)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectRadix(radix) }
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = rowBg,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = badgeBg,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = radix.label,
                                        fontFamily = Outfit,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeFg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                AnimatedContent(
                                    targetState = formatted,
                                    transitionSpec = { ZxMotion.numberTickerTransition(up = true) },
                                    label = "radix_value_${radix.name}",
                                    modifier = Modifier.weight(1f)
                                ) { text ->
                                    Text(
                                        text = text,
                                        fontFamily = JetBrainsMono,
                                        fontSize = if (radix == NumberRadix.BIN) 12.sp else 16.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) scheme.onSurface else scheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                AnimatedCopyButton(
                                    onCopy = { copyText(radix.label, formatted.replace(" ", "")) },
                                    contentDescription = "Copy ${radix.label}",
                                    size = 28.dp,
                                    iconSize = 14.dp,
                                    containerColor = if (selected) scheme.surfaceContainerHigh else Color.Transparent,
                                    contentColor = scheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Collapsible Animated Binary Bit-Grid Visualizer
        AnimatedVisibility(
            visible = showBitGrid,
            enter = expandVertically(ZxMotion.defaultSpatialSpring()) + fadeIn(),
            exit = shrinkVertically(ZxMotion.fastSpatialSpring()) + fadeOut()
        ) {
            BitGridVisualizer(
                value = state.rawValue,
                bitWidth = state.bitWidth
            )
        }

        // Bitwise operators row with tertiary active highlight
        StaggeredEntrance(index = 0, delayPerItemMs = 20) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp, max = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("AND", "OR", "XOR", "NOT", "<<", ">>").forEach { op ->
                    val isActive = state.pendingOperator == op
                    CalculatorButton(
                        text = op,
                        backgroundColor = if (isActive) scheme.tertiary else colors.operatorKeyBg,
                        textColor = if (isActive) scheme.onTertiary else colors.operatorKeyText,
                        onClick = { if (op == "NOT") onNot() else onOperator(op) },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        isCompact = true,
                        isActive = isActive,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Hex + Decimal keypad with staggered entrance & smooth enabled state animations
        val isHex = state.radix == NumberRadix.HEX
        val isOctOrAbove = state.radix.base >= 8
        val isDecOrAbove = state.radix.base >= 10
        val spacing = 6.dp
        val rowMod = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .heightIn(min = 40.dp, max = 56.dp)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing, Alignment.Bottom)
        ) {
            StaggeredEntrance(index = 1, delayPerItemMs = 20, modifier = rowMod) {
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    listOf("A", "B", "C", "D", "E", "F").forEach { hex ->
                        CalculatorButton(
                            text = hex,
                            backgroundColor = colors.actionKeyBg,
                            textColor = colors.actionKeyText,
                            enabled = isHex,
                            onClick = { onDigit(hex) },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            isCompact = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            StaggeredEntrance(index = 2, delayPerItemMs = 20, modifier = rowMod) {
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    CalculatorButton("7", colors.numKeyBg, colors.numKeyText, { onDigit("7") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                    CalculatorButton("8", colors.numKeyBg, colors.numKeyText, { onDigit("8") }, enabled = isDecOrAbove, fontSize = 18.sp, isCompact = true, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                    CalculatorButton("9", colors.numKeyBg, colors.numKeyText, { onDigit("9") }, enabled = isDecOrAbove, fontSize = 18.sp, isCompact = true, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                    CalculatorButton("AC", colors.actionKeyBg, colors.actionKeyText, onClear, fontSize = 14.sp, fontWeight = FontWeight.Bold, isCompact = true, modifier = Modifier.weight(1f))
                    CalculatorButton("DEL", colors.actionKeyBg, colors.actionKeyText, onBackspace, fontSize = 14.sp, fontWeight = FontWeight.Bold, isCompact = true, modifier = Modifier.weight(1f))
                }
            }
            StaggeredEntrance(index = 3, delayPerItemMs = 20, modifier = rowMod) {
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    CalculatorButton("4", colors.numKeyBg, colors.numKeyText, { onDigit("4") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                    CalculatorButton("5", colors.numKeyBg, colors.numKeyText, { onDigit("5") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                    CalculatorButton("6", colors.numKeyBg, colors.numKeyText, { onDigit("6") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                    CalculatorButton("×", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("×") }, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, isCompact = true, modifier = Modifier.weight(1f))
                    CalculatorButton("÷", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("÷") }, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, isCompact = true, modifier = Modifier.weight(1f))
                }
            }
            StaggeredEntrance(index = 4, delayPerItemMs = 20, modifier = rowMod) {
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    CalculatorButton("1", colors.numKeyBg, colors.numKeyText, { onDigit("1") }, fontSize = 18.sp, isCompact = true, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                    CalculatorButton("2", colors.numKeyBg, colors.numKeyText, { onDigit("2") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                    CalculatorButton("3", colors.numKeyBg, colors.numKeyText, { onDigit("3") }, enabled = isOctOrAbove, fontSize = 18.sp, isCompact = true, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                    CalculatorButton("+", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("+") }, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, isCompact = true, modifier = Modifier.weight(1f))
                    CalculatorButton("−", colors.operatorKeyBg, colors.operatorKeyText, { onOperator("-") }, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, isCompact = true, modifier = Modifier.weight(1f))
                }
            }
            StaggeredEntrance(index = 5, delayPerItemMs = 20, modifier = rowMod) {
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    CalculatorButton("0", colors.numKeyBg, colors.numKeyText, { onDigit("0") }, fontSize = 18.sp, isCompact = true, tonalElevation = 1.dp, modifier = Modifier.weight(3f))
                    CalculatorButton("=", colors.equalsKeyBg, colors.equalsKeyText, onEquals, fontSize = 22.sp, fontWeight = FontWeight.Bold, isCompact = true, tonalElevation = 3.dp, modifier = Modifier.weight(2f))
                }
            }
        }
    }
}

@Composable
private fun BitGridVisualizer(
    value: Long,
    bitWidth: BitWidth
) {
    val scheme = MaterialTheme.colorScheme
    val displayBits = if (bitWidth == BitWidth.BYTE) 8 else 16
    val masked = ProgrammerEngine.maskValue(value, bitWidth)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (bitWidth == BitWidth.BYTE) "BITS [7..0]" else "LOW BITS [15..0]",
                    fontFamily = Outfit,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = "${bitWidth.label} view",
                    fontFamily = Outfit,
                    fontSize = 10.sp,
                    color = scheme.onSurfaceVariant
                )
            }

            // Display in rows of 8 bits (2 nibbles of 4)
            val rows = displayBits / 8
            for (r in 0 until rows) {
                val startBit = (displayBits - 1) - (r * 8)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Upper nibble
                    NibbleRow(
                        masked = masked,
                        highBit = startBit,
                        modifier = Modifier.weight(1f)
                    )
                    // Lower nibble
                    NibbleRow(
                        masked = masked,
                        highBit = startBit - 4,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NibbleRow(
    masked: Long,
    highBit: Int,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        for (bit in highBit downTo (highBit - 3)) {
            val isSet = ((masked ushr bit) and 1L) == 1L
            val bg by animateColorAsState(
                targetValue = if (isSet) scheme.primary else scheme.surfaceContainerHigh,
                animationSpec = ZxMotion.colorSpring,
                label = "bit_bg_$bit"
            )
            val fg by animateColorAsState(
                targetValue = if (isSet) scheme.onPrimary else scheme.onSurfaceVariant,
                animationSpec = ZxMotion.colorSpring,
                label = "bit_fg_$bit"
            )
            val scale by animateFloatAsState(
                targetValue = if (isSet) 1.05f else 0.96f,
                animationSpec = ZxMotion.bouncySpring(),
                label = "bit_scale_$bit"
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = bg,
                modifier = Modifier
                    .weight(1f)
                    .height(24.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isSet) "1" else "0",
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        fontWeight = if (isSet) FontWeight.Bold else FontWeight.Normal,
                        color = fg
                    )
                }
            }
        }
    }
}
