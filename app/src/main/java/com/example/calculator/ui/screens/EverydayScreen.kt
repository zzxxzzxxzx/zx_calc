package com.example.calculator.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.EverydayEngine
import com.example.calculator.model.EverydayState
import com.example.calculator.model.EverydaySubMode
import com.example.calculator.ui.components.AmbientM3HeroCard
import com.example.calculator.ui.components.AnimatedBreakdownBar
import com.example.calculator.ui.components.AnimatedCopyButton
import com.example.calculator.ui.components.BouncyIconButton
import com.example.calculator.ui.components.RollingDigitsText
import com.example.calculator.ui.components.StaggeredEntrance
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Currency
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

private fun utcIsoFormatter(): SimpleDateFormat {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
        isLenient = false
    }
}

private fun isoToUtcMillis(iso: String): Long? {
    return runCatching { utcIsoFormatter().parse(iso.trim())?.time }.getOrNull()
}

private fun utcMillisToIso(millis: Long): String {
    return utcIsoFormatter().format(Date(millis))
}

private fun shiftIsoDays(baseIso: String, daysToAdd: Int): String {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    val base = isoToUtcMillis(baseIso)
    if (base != null) cal.timeInMillis = base
    cal.add(Calendar.DAY_OF_YEAR, daysToAdd)
    return utcIsoFormatter().format(cal.time)
}

private fun todayIsoUtc(): String {
    return utcIsoFormatter().format(Date())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EverydayScreen(
    state: EverydayState,
    onSelectSubMode: (EverydaySubMode) -> Unit,
    onUpdateState: ((EverydayState) -> EverydayState) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val currencySymbol = remember {
        runCatching { Currency.getInstance(Locale.getDefault()).symbol }.getOrDefault("")
    }

    // Native M3 DatePickerDialog state: null = closed, true = start date, false = end date
    var pickingStartDate by remember { mutableStateOf<Boolean?>(null) }

    val copyResult = { text: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Tool Result", text))
        Toast.makeText(context, "Copied $text", Toast.LENGTH_SHORT).show()
    }

    pickingStartDate?.let { isStart ->
        val initialIso = if (isStart) state.startDateIso else state.endDateIso
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoToUtcMillis(initialIso) ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { pickingStartDate = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val newIso = utcMillisToIso(millis)
                            onUpdateState {
                                if (isStart) it.copy(startDateIso = newIso) else it.copy(endDateIso = newIso)
                            }
                        }
                        pickingStartDate = null
                    }
                ) {
                    Text("OK", fontFamily = Outfit, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingStartDate = null }) {
                    Text("Cancel", fontFamily = Outfit)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sub-mode FilterChips with crisp icons and spring bounce
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EverydaySubMode.entries.forEach { sub ->
                val selected = state.subMode == sub
                val chipScale by animateFloatAsState(
                    targetValue = if (selected) 1.04f else 1f,
                    animationSpec = ZxMotion.bouncySpring(),
                    label = "tool_chip_scale_${sub.name}"
                )
                val icon = when (sub) {
                    EverydaySubMode.VAT -> Icons.Rounded.Percent
                    EverydaySubMode.DISCOUNT -> Icons.Rounded.LocalOffer
                    EverydaySubMode.SPLIT -> Icons.Rounded.Groups
                    EverydaySubMode.LOAN -> Icons.Rounded.AccountBalance
                    EverydaySubMode.DATE -> Icons.Rounded.CalendarMonth
                }
                FilterChip(
                    selected = selected,
                    onClick = { onSelectSubMode(sub) },
                    label = {
                        Text(
                            text = sub.label,
                            fontFamily = Outfit,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    leadingIcon = {
                        AnimatedContent(
                            targetState = selected,
                            transitionSpec = { ZxMotion.iconMorphTransition() },
                            label = "tool_chip_icon_${sub.name}"
                        ) { isSel ->
                            Icon(
                                imageVector = if (isSel) Icons.Rounded.Check else icon,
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
                    border = if (selected) null else FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = false,
                        borderColor = scheme.outlineVariant.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.graphicsLayer {
                        scaleX = chipScale
                        scaleY = chipScale
                    }
                )
            }
        }

        AnimatedContent(
            targetState = state.subMode,
            transitionSpec = { ZxMotion.modeTransition(if (targetState.ordinal >= initialState.ordinal) 1 else -1) },
            label = "everyday_submode_transition"
        ) { subMode ->
            when (subMode) {
                EverydaySubMode.VAT -> {
                    val res = remember(state.vatAmount, state.vatRate, state.vatInclusive) {
                        EverydayEngine.calculateVat(state.vatAmount, state.vatRate, state.vatInclusive)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        StaggeredEntrance(index = 0) {
                            ElevatedCard(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = scheme.surfaceContainerLow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    NumericField("Amount ($currencySymbol)", "0", state.vatAmount) { v ->
                                        onUpdateState { it.copy(vatAmount = v) }
                                    }
                                    NumericField("VAT Rate (%)", "7", state.vatRate) { v ->
                                        onUpdateState { it.copy(vatRate = v) }
                                    }
                                    PresetChipRow(
                                        presets = listOf("7", "10", "15", "20"),
                                        suffix = "%",
                                        activeValue = state.vatRate,
                                        onSelect = { preset -> onUpdateState { it.copy(vatRate = preset) } }
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = scheme.surfaceContainerHigh.copy(alpha = 0.7f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text("Price includes VAT", fontFamily = Outfit, fontWeight = FontWeight.Medium, color = scheme.onSurface)
                                                Text(
                                                    text = if (state.vatInclusive) "Extract VAT from total" else "Add VAT on top",
                                                    fontFamily = Outfit,
                                                    fontSize = 12.sp,
                                                    color = scheme.onSurfaceVariant
                                                )
                                            }
                                            Switch(
                                                checked = state.vatInclusive,
                                                onCheckedChange = { checked -> onUpdateState { it.copy(vatInclusive = checked) } },
                                                thumbContent = if (state.vatInclusive) {
                                                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(SwitchDefaults.IconSize)) }
                                                } else null
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        StaggeredEntrance(index = 1) {
                            val totalStr = "$currencySymbol${EverydayEngine.formatMoney(res.totalAmount)}"
                            ResultCard(
                                rows = listOf(
                                    "Before VAT" to "$currencySymbol${EverydayEngine.formatMoney(res.baseAmount)}",
                                    "VAT (${state.vatRate.ifBlank { "0" }}%)" to "$currencySymbol${EverydayEngine.formatMoney(res.vatAmount)}"
                                ),
                                highlightLabel = "Total",
                                highlightValue = totalStr,
                                onCopy = { copyResult(totalStr) },
                                breakdownFraction = if (res.totalAmount > 0.0) (res.baseAmount / res.totalAmount).toFloat() else null,
                                breakdownPrimaryLabel = "Base",
                                breakdownSecondaryLabel = "VAT"
                            )
                        }
                    }
                }

                EverydaySubMode.DISCOUNT -> {
                    val res = remember(state.discountPrice, state.discountPercent) {
                        EverydayEngine.calculateDiscount(state.discountPrice, state.discountPercent)
                    }
                    val pctFloat = (state.discountPercent.toFloatOrNull() ?: 0f).coerceIn(0f, 100f)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        StaggeredEntrance(index = 0) {
                            ElevatedCard(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = scheme.surfaceContainerLow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    NumericField("Original Price ($currencySymbol)", "0", state.discountPrice) { v ->
                                        onUpdateState { it.copy(discountPrice = v) }
                                    }
                                    NumericField("Discount (%)", "0", state.discountPercent) { v ->
                                        onUpdateState { it.copy(discountPercent = v) }
                                    }
                                    Slider(
                                        value = pctFloat,
                                        onValueChange = { sliderVal ->
                                            onUpdateState { it.copy(discountPercent = sliderVal.roundToInt().toString()) }
                                        },
                                        valueRange = 0f..100f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = scheme.primary,
                                            activeTrackColor = scheme.primary,
                                            inactiveTrackColor = scheme.surfaceContainerHighest
                                        )
                                    )
                                    PresetChipRow(
                                        presets = listOf("10", "20", "30", "50"),
                                        suffix = "%",
                                        activeValue = state.discountPercent,
                                        onSelect = { preset -> onUpdateState { it.copy(discountPercent = preset) } }
                                    )
                                }
                            }
                        }

                        StaggeredEntrance(index = 1) {
                            val origPrice = state.discountPrice.toDoubleOrNull() ?: 0.0
                            val finalStr = "$currencySymbol${EverydayEngine.formatMoney(res.finalPrice)}"
                            ResultCard(
                                rows = listOf("You save" to "$currencySymbol${EverydayEngine.formatMoney(res.savedAmount)}"),
                                highlightLabel = "Final Price",
                                highlightValue = finalStr,
                                onCopy = { copyResult(finalStr) },
                                breakdownFraction = if (origPrice > 0.0) (res.finalPrice / origPrice).toFloat() else null,
                                breakdownPrimaryLabel = "You pay",
                                breakdownSecondaryLabel = "Saved"
                            )
                        }
                    }
                }

                EverydaySubMode.SPLIT -> {
                    val res = remember(state.splitTotal, state.splitPeople, state.splitTipPercent) {
                        EverydayEngine.calculateBillSplit(state.splitTotal, state.splitPeople, state.splitTipPercent)
                    }
                    val peopleCount = (state.splitPeople.toIntOrNull() ?: 1).coerceAtLeast(1)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        StaggeredEntrance(index = 0) {
                            ElevatedCard(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = scheme.surfaceContainerLow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    NumericField("Bill Total ($currencySymbol)", "0", state.splitTotal) { v ->
                                        onUpdateState { it.copy(splitTotal = v) }
                                    }

                                    // Interactive People Stepper
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = scheme.surfaceContainerHigh.copy(alpha = 0.7f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text("People", fontFamily = Outfit, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                                                Text("Split evenly", fontFamily = Outfit, fontSize = 12.sp, color = scheme.onSurfaceVariant)
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                BouncyIconButton(
                                                    onClick = {
                                                        val next = (peopleCount - 1).coerceAtLeast(1)
                                                        onUpdateState { it.copy(splitPeople = next.toString()) }
                                                    },
                                                    enabled = peopleCount > 1,
                                                    size = 36.dp,
                                                    containerColor = scheme.secondaryContainer,
                                                    contentColor = scheme.onSecondaryContainer
                                                ) {
                                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease people", modifier = Modifier.size(18.dp))
                                                }
                                                RollingDigitsText(
                                                    text = peopleCount.toString(),
                                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = scheme.onSurface
                                                )
                                                BouncyIconButton(
                                                    onClick = {
                                                        val next = (peopleCount + 1).coerceAtMost(99)
                                                        onUpdateState { it.copy(splitPeople = next.toString()) }
                                                    },
                                                    size = 36.dp,
                                                    containerColor = scheme.primaryContainer,
                                                    contentColor = scheme.onPrimaryContainer
                                                ) {
                                                    Icon(Icons.Rounded.Add, contentDescription = "Increase people", modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }

                                    NumericField("Tip / Service (%)", "0", state.splitTipPercent) { v ->
                                        onUpdateState { it.copy(splitTipPercent = v) }
                                    }
                                    PresetChipRow(
                                        presets = listOf("0", "10", "15", "20"),
                                        suffix = "%",
                                        activeValue = state.splitTipPercent,
                                        onSelect = { preset -> onUpdateState { it.copy(splitTipPercent = preset) } }
                                    )
                                }
                            }
                        }

                        StaggeredEntrance(index = 1) {
                            val perPersonStr = "$currencySymbol${EverydayEngine.formatMoney(res.perPerson)}"
                            ResultCard(
                                rows = listOf(
                                    "Tip / Service" to "$currencySymbol${EverydayEngine.formatMoney(res.tipAmount)}",
                                    "Grand Total" to "$currencySymbol${EverydayEngine.formatMoney(res.grandTotal)}"
                                ),
                                highlightLabel = "Per Person",
                                highlightValue = perPersonStr,
                                onCopy = { copyResult(perPersonStr) }
                            )
                        }
                    }
                }

                EverydaySubMode.LOAN -> {
                    val res = remember(state.loanPrincipal, state.loanAnnualRate, state.loanMonths) {
                        EverydayEngine.calculateLoan(state.loanPrincipal, state.loanAnnualRate, state.loanMonths)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        StaggeredEntrance(index = 0) {
                            ElevatedCard(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = scheme.surfaceContainerLow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    NumericField("Loan Principal ($currencySymbol)", "0", state.loanPrincipal) { v ->
                                        onUpdateState { it.copy(loanPrincipal = v) }
                                    }
                                    NumericField("Annual Interest (%)", "0", state.loanAnnualRate) { v ->
                                        onUpdateState { it.copy(loanAnnualRate = v) }
                                    }
                                    NumericField("Term (Months)", "12", state.loanMonths) { v ->
                                        onUpdateState { it.copy(loanMonths = v) }
                                    }
                                    PresetChipRow(
                                        presets = listOf("12", "24", "36", "60"),
                                        suffix = "m",
                                        activeValue = state.loanMonths,
                                        onSelect = { preset -> onUpdateState { it.copy(loanMonths = preset) } }
                                    )
                                }
                            }
                        }

                        StaggeredEntrance(index = 1) {
                            val principal = state.loanPrincipal.toDoubleOrNull() ?: 0.0
                            val monthlyStr = "$currencySymbol${EverydayEngine.formatMoney(res.monthlyPayment)}"
                            ResultCard(
                                rows = listOf(
                                    "Total Interest" to "$currencySymbol${EverydayEngine.formatMoney(res.totalInterest)}",
                                    "Total Payment" to "$currencySymbol${EverydayEngine.formatMoney(res.totalPayment)}"
                                ),
                                highlightLabel = "Monthly Payment",
                                highlightValue = monthlyStr,
                                onCopy = { copyResult(monthlyStr) },
                                breakdownFraction = if (res.totalPayment > 0.0) (principal / res.totalPayment).toFloat() else null,
                                breakdownPrimaryLabel = "Principal",
                                breakdownSecondaryLabel = "Interest"
                            )
                        }
                    }
                }

                EverydaySubMode.DATE -> {
                    val res = remember(state.startDateIso, state.endDateIso) {
                        EverydayEngine.calculateDateDiff(state.startDateIso, state.endDateIso)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        StaggeredEntrance(index = 0) {
                            ElevatedCard(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = scheme.surfaceContainerLow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DatePickerFieldCard(
                                        label = "Start Date",
                                        dateIso = state.startDateIso,
                                        onClick = { pickingStartDate = true }
                                    )
                                    DatePickerFieldCard(
                                        label = "End Date",
                                        dateIso = state.endDateIso,
                                        onClick = { pickingStartDate = false }
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AssistChip(
                                            onClick = {
                                                val today = todayIsoUtc()
                                                onUpdateState { it.copy(startDateIso = today, endDateIso = today) }
                                            },
                                            label = { Text("Today", fontFamily = Outfit, fontSize = 12.sp) },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        AssistChip(
                                            onClick = { onUpdateState { it.copy(endDateIso = shiftIsoDays(it.startDateIso, 7)) } },
                                            label = { Text("+7 days", fontFamily = Outfit, fontSize = 12.sp) },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        AssistChip(
                                            onClick = { onUpdateState { it.copy(endDateIso = shiftIsoDays(it.startDateIso, 30)) } },
                                            label = { Text("+30 days", fontFamily = Outfit, fontSize = 12.sp) },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        AssistChip(
                                            onClick = { onUpdateState { it.copy(endDateIso = shiftIsoDays(it.startDateIso, 365)) } },
                                            label = { Text("+1 year", fontFamily = Outfit, fontSize = 12.sp) },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        StaggeredEntrance(index = 1) {
                            if (res != null) {
                                val daysStr = "${res.days} days"
                                ResultCard(
                                    rows = listOf(
                                        "Weeks + Days" to "${res.weeks} wk ${res.remainingDays} d",
                                        "Approx. Months" to String.format(Locale.US, "%.1f mo", res.approxMonths)
                                    ),
                                    highlightLabel = "Total Days",
                                    highlightValue = daysStr,
                                    onCopy = { copyResult(daysStr) }
                                )
                            } else {
                                Text(
                                    text = "Tap a date card above to choose valid dates.",
                                    fontFamily = Outfit,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChipRow(
    presets: List<String>,
    suffix: String,
    activeValue: String,
    onSelect: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        presets.forEach { preset ->
            val isActive = activeValue == preset
            AssistChip(
                onClick = { onSelect(preset) },
                label = {
                    Text(
                        text = "$preset$suffix",
                        fontFamily = Outfit,
                        fontSize = 12.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (isActive) scheme.secondaryContainer else scheme.surfaceContainerHigh.copy(alpha = 0.6f),
                    labelColor = if (isActive) scheme.onSecondaryContainer else scheme.onSurfaceVariant
                ),
                border = null,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun DatePickerFieldCard(
    label: String,
    dateIso: String,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceContainerHigh.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = scheme.primaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = label,
                        fontFamily = Outfit,
                        fontSize = 12.sp,
                        color = scheme.onSurfaceVariant
                    )
                    AnimatedContent(
                        targetState = dateIso,
                        transitionSpec = { ZxMotion.flipTransition() },
                        label = "date_val_$label"
                    ) { d ->
                        Text(
                            text = d,
                            fontFamily = Outfit,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )
                    }
                }
            }
            Text(
                text = "Change",
                fontFamily = Outfit,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = scheme.primary
            )
        }
    }
}

@Composable
private fun NumericField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            if (raw.all { it.isDigit() || it == '.' }) onValueChange(raw)
        },
        label = { Text(label, fontFamily = Outfit) },
        placeholder = { Text(placeholder, fontFamily = Outfit) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ResultCard(
    rows: List<Pair<String, String>>,
    highlightLabel: String,
    highlightValue: String,
    onCopy: () -> Unit,
    breakdownFraction: Float? = null,
    breakdownPrimaryLabel: String = "",
    breakdownSecondaryLabel: String = ""
) {
    val scheme = MaterialTheme.colorScheme
    AmbientM3HeroCard(
        shape = RoundedCornerShape(26.dp),
        containerColor = scheme.surfaceContainerLow,
        borderColor = scheme.outlineVariant.copy(alpha = 0.4f),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            rows.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, fontFamily = Outfit, fontSize = 14.sp, color = scheme.onSurfaceVariant)
                    RollingDigitsText(
                        text = value,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface
                    )
                }
            }

            if (breakdownFraction != null) {
                Spacer(modifier = Modifier.height(2.dp))
                AnimatedBreakdownBar(
                    primaryFraction = breakdownFraction,
                    primaryLabel = breakdownPrimaryLabel,
                    secondaryLabel = breakdownSecondaryLabel,
                    primaryColor = scheme.primary,
                    secondaryColor = scheme.tertiary
                )
            }

            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = highlightLabel,
                        fontFamily = Outfit,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.primary
                    )
                    RollingDigitsText(
                        text = highlightValue,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = scheme.primary
                    )
                }
                AnimatedCopyButton(
                    onCopy = onCopy,
                    contentDescription = "Copy $highlightLabel",
                    size = 40.dp,
                    iconSize = 19.dp,
                    containerColor = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer
                )
            }
        }
    }
}
