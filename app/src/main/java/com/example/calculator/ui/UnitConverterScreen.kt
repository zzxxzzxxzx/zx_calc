package com.example.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.UnitConverterEngine
import com.example.calculator.model.ConversionCategory
import com.example.calculator.model.ConverterState
import com.example.calculator.model.UnitDefinition
import com.example.calculator.ui.components.AnimatedCopyButton
import com.example.calculator.ui.components.BouncyIconButton
import com.example.calculator.ui.components.CalculatorButton
import com.example.calculator.ui.components.RollingDigitsText
import com.example.calculator.ui.components.StaggeredEntrance
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(
    state: ConverterState,
    hasCalculatorValue: Boolean,
    onSelectCategory: (ConversionCategory) -> Unit,
    onSelectFromUnit: (UnitDefinition) -> Unit,
    onSelectToUnit: (UnitDefinition) -> Unit,
    onSwapUnits: () -> Unit,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onToggleSign: () -> Unit,
    onSendToCalculator: () -> Unit,
    onUseCalculatorValue: () -> Unit,
    onRefreshRates: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val categoryScrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    var swapRotation by remember { mutableFloatStateOf(0f) }
    val swapPulse = remember { Animatable(1f) }
    val animatedRotation by animateFloatAsState(
        targetValue = swapRotation,
        animationSpec = ZxMotion.bouncySpring(),
        label = "swap_rotation"
    )

    // ModalBottomSheet unit picker state: null = closed, true = FROM, false = TO
    var pickingForFrom by remember { mutableStateOf<Boolean?>(null) }

    val copyToClipboard = { textToCopy: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Converted Value", textToCopy)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copied $textToCopy", Toast.LENGTH_SHORT).show()
    }

    // M3 ModalBottomSheet for unit selection
    pickingForFrom?.let { isFrom ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val currentSelected = if (isFrom) state.fromUnit else state.toUnit
        ModalBottomSheet(
            onDismissRequest = { pickingForFrom = null },
            sheetState = sheetState,
            containerColor = scheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = scheme.primaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = state.category.icon,
                                contentDescription = null,
                                tint = scheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Select ${if (isFrom) "source" else "target"} unit",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )
                        Text(
                            text = state.category.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(
                    color = scheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    items(state.category.units, key = { it.id }) { unit ->
                        val isSelected = unit == currentSelected
                        val itemBg by animateColorAsState(
                            targetValue = if (isSelected) scheme.primaryContainer.copy(alpha = 0.55f) else Color.Transparent,
                            animationSpec = ZxMotion.colorSpring,
                            label = "unit_sheet_item_bg"
                        )
                        Surface(
                            color = itemBg,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clickable {
                                    if (isFrom) onSelectFromUnit(unit) else onSelectToUnit(unit)
                                    pickingForFrom = null
                                }
                        ) {
                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                leadingContent = {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) scheme.primary else scheme.surfaceContainerHigh,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = unit.symbol,
                                                fontFamily = Outfit,
                                                fontSize = if (unit.symbol.length > 3) 10.sp else 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                },
                                headlineContent = {
                                    Text(
                                        text = unit.name,
                                        fontFamily = Outfit,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = scheme.onSurface
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = unit.symbol,
                                        fontFamily = Outfit,
                                        color = scheme.onSurfaceVariant
                                    )
                                },
                                trailingContent = {
                                    AnimatedVisibility(
                                        visible = isSelected,
                                        enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                                        exit = scaleOut() + fadeOut()
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = scheme.primary,
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selected",
                                                    tint = scheme.onPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isCompactHeight = maxHeight < 500.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isCompactHeight) Modifier.verticalScroll(rememberScrollState()) else Modifier
                ),
            verticalArrangement = if (isCompactHeight) Arrangement.spacedBy(8.dp) else Arrangement.Top
        ) {
            // 1. Expressive Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(categoryScrollState)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ConversionCategory.entries.forEach { cat ->
                    val isSelected = cat == state.category
                    val chipScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.04f else 1f,
                        animationSpec = ZxMotion.bouncySpring(),
                        label = "cat_chip_scale_${cat.name}"
                    )
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCategory(cat) },
                        label = {
                            Text(
                                text = cat.displayName,
                                fontFamily = Outfit,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            AnimatedContent(
                                targetState = isSelected,
                                transitionSpec = { ZxMotion.iconMorphTransition() },
                                label = "cat_chip_icon_${cat.name}"
                            ) { sel ->
                                Icon(
                                    imageVector = if (sel) Icons.Rounded.Check else cat.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = scheme.primaryContainer,
                            selectedLabelColor = scheme.onPrimaryContainer,
                            selectedLeadingIconColor = scheme.onPrimaryContainer,
                            containerColor = scheme.surfaceContainerLow,
                            labelColor = scheme.onSurfaceVariant,
                            iconColor = scheme.onSurfaceVariant
                        ),
                        border = if (isSelected) null else FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = false,
                            borderColor = scheme.outlineVariant.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = chipScale
                                scaleY = chipScale
                            }
                            .testTag("chip_cat_${cat.name}")
                    )
                }
            }

            // 2. Elevated Conversion Cards + Animated Swap Bridge + Formula Pill
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                StaggeredEntrance(index = 0, delayPerItemMs = 30) {
                    ConversionUnitCard(
                        title = "From",
                        currentUnit = state.fromUnit,
                        value = state.inputValue,
                        isInput = true,
                        onOpenPicker = { pickingForFrom = true },
                        onCopy = { copyToClipboard(state.inputValue) }
                    )
                }

                // Clean divider bridge + bouncy 180° rotating swap button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        color = scheme.outlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f)
                    )
                    BouncyIconButton(
                        onClick = {
                            swapRotation += 180f
                            scope.launch {
                                swapPulse.snapTo(1.18f)
                                swapPulse.animateTo(1f, ZxMotion.playfulSpring())
                            }
                            onSwapUnits()
                        },
                        containerColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer,
                        size = 42.dp,
                        testTag = "btn_swap_units",
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .graphicsLayer {
                                scaleX = swapPulse.value
                                scaleY = swapPulse.value
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Swap units",
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(animatedRotation)
                        )
                    }
                    HorizontalDivider(
                        color = scheme.outlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f)
                    )
                }

                StaggeredEntrance(index = 1, delayPerItemMs = 30) {
                    ConversionUnitCard(
                        title = "To",
                        currentUnit = state.toUnit,
                        value = state.convertedValue,
                        isInput = false,
                        onOpenPicker = { pickingForFrom = false },
                        onCopy = { copyToClipboard(state.convertedValue) }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Formula & Currency Live Status Pill
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = scheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 42.dp)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val formulaText = UnitConverterEngine.getConversionFormula(
                            state.fromUnit,
                            state.toUnit,
                            state.category,
                            state.currencyRates
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = formulaText,
                                transitionSpec = { ZxMotion.numberTickerTransition(up = true) },
                                label = "formula_ticker"
                            ) { text ->
                                Text(
                                    text = text,
                                    color = scheme.onSurfaceVariant,
                                    fontFamily = Outfit,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                            if (state.category == ConversionCategory.CURRENCY && state.currencyLastUpdated != null) {
                                Text(
                                    text = state.currencyLastUpdated,
                                    color = scheme.primary,
                                    fontFamily = Outfit,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (state.category == ConversionCategory.CURRENCY) {
                            Spacer(modifier = Modifier.width(6.dp))
                            val infiniteSpin = rememberInfiniteTransition(label = "refresh_spin")
                            val spinAngle by infiniteSpin.animateFloat(
                                initialValue = 0f,
                                targetValue = 360f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 850, easing = LinearEasing),
                                    repeatMode = RepeatMode.Restart
                                ),
                                label = "refresh_angle"
                            )
                            BouncyIconButton(
                                onClick = onRefreshRates,
                                enabled = !state.isLoadingRates,
                                size = 32.dp,
                                containerColor = scheme.primaryContainer.copy(alpha = 0.7f),
                                contentColor = scheme.onPrimaryContainer
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh currency rates",
                                    modifier = Modifier
                                        .size(18.dp)
                                        .rotate(if (state.isLoadingRates) spinAngle else 0f)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = hasCalculatorValue,
                            enter = scaleIn(ZxMotion.bouncySpring()) + fadeIn(),
                            exit = scaleOut() + fadeOut()
                        ) {
                            Row {
                                Spacer(modifier = Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = onUseCalculatorValue,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .height(32.dp)
                                        .testTag("btn_load_from_calc")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Calculate,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Load calc",
                                        fontFamily = Outfit,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Staggered Expressive Numeric Converter Keypad
            ConverterKeypad(
                onDigit = onDigit,
                onBackspace = onBackspace,
                onClear = onClear,
                onToggleSign = onToggleSign,
                onSendToCalculator = onSendToCalculator,
                isScrollMode = isCompactHeight,
                modifier = if (isCompactHeight) {
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                } else {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                }
            )
        }
    }
}

@Composable
private fun ConversionUnitCard(
    title: String,
    currentUnit: UnitDefinition,
    value: String,
    isInput: Boolean,
    onOpenPicker: () -> Unit,
    onCopy: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val colors = LocalCalculatorColors.current
    val valueScrollState = rememberScrollState()

    LaunchedEffect(value) {
        valueScrollState.scrollTo(valueScrollState.maxValue)
    }

    val cardBg = if (isInput) scheme.surfaceContainerHigh else scheme.surfaceContainerLow
    val border = if (isInput) BorderStroke(1.5.dp, scheme.primary) else BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.3f))

    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = cardBg),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isInput) 2.dp else 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(24.dp),
            border = border,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isInput) scheme.primaryContainer else scheme.tertiaryContainer
                    ) {
                        Text(
                            text = title.uppercase(),
                            color = if (isInput) scheme.onPrimaryContainer else scheme.onTertiaryContainer,
                            fontFamily = Outfit,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        onClick = onOpenPicker,
                        shape = RoundedCornerShape(12.dp),
                        color = if (isInput) scheme.surfaceContainer else scheme.surfaceContainerHigh,
                        modifier = Modifier.testTag("btn_select_unit_${title.uppercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedContent(
                                targetState = "${currentUnit.name} (${currentUnit.symbol})",
                                transitionSpec = { ZxMotion.flipTransition() },
                                label = "unit_pill_label_${title}"
                            ) { label ->
                                Text(
                                    text = label,
                                    color = scheme.onSurface,
                                    fontFamily = Outfit,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Select $title unit",
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(valueScrollState),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val targetSize = when {
                            value.length > 14 -> 22f
                            value.length > 10 -> 26f
                            else -> 30f
                        }
                        val animSize by animateFloatAsState(
                            targetValue = targetSize,
                            animationSpec = ZxMotion.fastSpatialSpring(),
                            label = "conv_font_size_$title"
                        )
                        RollingDigitsText(
                            text = value,
                            color = if (isInput) colors.displayText else colors.displayResult,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = animSize.sp,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            textAlign = TextAlign.Start,
                            modifier = Modifier.testTag("value_${title.uppercase()}")
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    AnimatedCopyButton(
                        onCopy = onCopy,
                        contentDescription = "Copy $title value",
                        size = 34.dp,
                        iconSize = 17.dp,
                        containerColor = if (isInput) scheme.surfaceContainer else scheme.surfaceContainerHigh,
                        contentColor = scheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ConverterKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onToggleSign: () -> Unit,
    onSendToCalculator: () -> Unit,
    isScrollMode: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val spacing = 8.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing, Alignment.Bottom)
    ) {
        val rowModifier = if (isScrollMode) {
            Modifier
                .fillMaxWidth()
                .height(52.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .heightIn(min = 46.dp, max = 72.dp)
        }

        // Row 1: 7, 8, 9, DEL
        StaggeredEntrance(index = 0, delayPerItemMs = 22, modifier = rowModifier) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                CalculatorButton("7", colors.numKeyBg, colors.numKeyText, { onDigit("7") }, fontSize = 24.sp, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("8", colors.numKeyBg, colors.numKeyText, { onDigit("8") }, fontSize = 24.sp, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("9", colors.numKeyBg, colors.numKeyText, { onDigit("9") }, fontSize = 24.sp, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("DEL", colors.actionKeyBg, colors.actionKeyText, onBackspace, fontSize = 16.sp, fontWeight = FontWeight.Bold, contentDesc = "Delete digit", testTag = "btn_conv_backspace", modifier = Modifier.weight(1f))
            }
        }

        // Row 2: 4, 5, 6, AC
        StaggeredEntrance(index = 1, delayPerItemMs = 22, modifier = rowModifier) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                CalculatorButton("4", colors.numKeyBg, colors.numKeyText, { onDigit("4") }, fontSize = 24.sp, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("5", colors.numKeyBg, colors.numKeyText, { onDigit("5") }, fontSize = 24.sp, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("6", colors.numKeyBg, colors.numKeyText, { onDigit("6") }, fontSize = 24.sp, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("AC", colors.actionKeyBg, colors.actionKeyText, onClear, fontSize = 16.sp, fontWeight = FontWeight.Bold, contentDesc = "All Clear", testTag = "btn_conv_clear", modifier = Modifier.weight(1f))
            }
        }

        // Row 3: 1, 2, 3, ±
        StaggeredEntrance(index = 2, delayPerItemMs = 22, modifier = rowModifier) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                CalculatorButton("1", colors.numKeyBg, colors.numKeyText, { onDigit("1") }, fontSize = 24.sp, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("2", colors.numKeyBg, colors.numKeyText, { onDigit("2") }, fontSize = 24.sp, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("3", colors.numKeyBg, colors.numKeyText, { onDigit("3") }, fontSize = 24.sp, tonalElevation = 1.dp, modifier = Modifier.weight(1f))
                CalculatorButton("±", colors.operatorKeyBg, colors.operatorKeyText, onToggleSign, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, contentDesc = "Toggle Sign", testTag = "btn_conv_sign", modifier = Modifier.weight(1f))
            }
        }

        // Row 4: 0 (2x), ., To Calc
        StaggeredEntrance(index = 3, delayPerItemMs = 22, modifier = rowModifier) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                CalculatorButton("0", colors.numKeyBg, colors.numKeyText, { onDigit("0") }, fontSize = 24.sp, tonalElevation = 1.dp, modifier = Modifier.weight(2f))
                CalculatorButton(".", colors.numKeyBg, colors.numKeyText, { onDigit(".") }, fontSize = 26.sp, tonalElevation = 1.dp, contentDesc = "Decimal point", testTag = "btn_conv_dot", modifier = Modifier.weight(1f))
                CalculatorButton("To Calc", colors.equalsKeyBg, colors.equalsKeyText, onSendToCalculator, fontSize = 14.sp, fontWeight = FontWeight.Bold, tonalElevation = 3.dp, contentDesc = "Send result to calculator", testTag = "btn_conv_to_calc", modifier = Modifier.weight(1f))
            }
        }
    }
}
