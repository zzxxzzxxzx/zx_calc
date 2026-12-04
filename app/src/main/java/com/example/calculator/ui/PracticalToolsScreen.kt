package com.example.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.CalculatorEngine
import com.example.calculator.engine.PracticalToolsEngine
import com.example.calculator.model.PracticalToolTab
import com.example.calculator.model.PracticalToolsState
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticalToolsScreen(
    state: PracticalToolsState,
    onSelectTab: (PracticalToolTab) -> Unit,
    onPriceChange: (String) -> Unit,
    onDiscountChange: (Double) -> Unit,
    onExtraDiscountChange: (Double) -> Unit,
    onVatChange: (Double) -> Unit,
    onVatInclusiveChange: (Boolean) -> Unit,
    onBillChange: (String) -> Unit,
    onTipChange: (Double) -> Unit,
    onPeopleChange: (Int) -> Unit,
    onStartDateChange: (Long) -> Unit,
    onEndDateChange: (Long) -> Unit,
    onSwapDates: () -> Unit,
    onDateOffsetInputChange: (String) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val context = LocalContext.current

    var pickingStartDate by remember { mutableStateOf(false) }
    var pickingEndDate by remember { mutableStateOf(false) }

    val copyValue = { label: String, value: Double ->
        val formatted = CalculatorEngine.formatNumber(value)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, formatted))
        Toast.makeText(context, "Copied $formatted", Toast.LENGTH_SHORT).show()
    }

    val copyPlainText = { label: String, text: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Copied $text", Toast.LENGTH_SHORT).show()
    }

    if (pickingStartDate) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.startDateMillisUtc)
        DatePickerDialog(
            onDismissRequest = { pickingStartDate = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let(onStartDateChange)
                        pickingStartDate = false
                    }
                ) {
                    Text("Confirm", fontFamily = Outfit, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingStartDate = false }) {
                    Text("Cancel", fontFamily = Outfit)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (pickingEndDate) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.endDateMillisUtc)
        DatePickerDialog(
            onDismissRequest = { pickingEndDate = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let(onEndDateChange)
                        pickingEndDate = false
                    }
                ) {
                    Text("Confirm", fontFamily = Outfit, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingEndDate = false }) {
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            PracticalToolTab.values().forEachIndexed { index, tab ->
                SegmentedButton(
                    selected = state.activeTab == tab,
                    onClick = { onSelectTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = PracticalToolTab.values().size)
                ) {
                    Text(
                        text = tab.label,
                        fontFamily = Outfit,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        when (state.activeTab) {
            PracticalToolTab.DISCOUNT_VAT -> {
                val price = PracticalToolsEngine.parseSafeAmount(state.priceInput)
                val result = PracticalToolsEngine.calculateDiscountAndTax(
                    originalPrice = price,
                    discountPercent = state.discountPercent,
                    vatPercent = state.vatPercent,
                    isVatInclusive = state.isVatInclusive,
                    extraDiscountPercent = state.extraDiscountPercent
                )

                OutlinedTextField(
                    value = state.priceInput,
                    onValueChange = onPriceChange,
                    label = { Text("Original Price", fontFamily = Outfit) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Primary Discount (%)",
                    color = colors.displaySecondaryText,
                    fontFamily = Outfit,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0.0, 5.0, 10.0, 15.0, 20.0, 30.0, 50.0).forEach { pct ->
                        FilterChip(
                            selected = state.discountPercent == pct,
                            onClick = { onDiscountChange(pct) },
                            label = { Text("${pct.toInt()}%", fontFamily = Outfit, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.equalsKeyBg,
                                selectedLabelColor = colors.equalsKeyText
                            )
                        )
                    }
                }

                Text(
                    text = "Extra Stacked Discount (%)",
                    color = colors.displaySecondaryText,
                    fontFamily = Outfit,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0.0, 5.0, 10.0, 15.0, 20.0, 30.0).forEach { extra ->
                        FilterChip(
                            selected = state.extraDiscountPercent == extra,
                            onClick = { onExtraDiscountChange(extra) },
                            label = {
                                Text(
                                    text = if (extra == 0.0) "None" else "+${extra.toInt()}%",
                                    fontFamily = Outfit,
                                    fontSize = 13.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.equalsKeyBg,
                                selectedLabelColor = colors.equalsKeyText
                            )
                        )
                    }
                }

                Text(
                    text = "VAT / Tax (%)",
                    color = colors.displaySecondaryText,
                    fontFamily = Outfit,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0.0, 7.0, 10.0, 15.0).forEach { vat ->
                        FilterChip(
                            selected = state.vatPercent == vat,
                            onClick = { onVatChange(vat) },
                            label = { Text("${vat.toInt()}%", fontFamily = Outfit, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.equalsKeyBg,
                                selectedLabelColor = colors.equalsKeyText
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.isVatInclusive) "Price already includes VAT (Extract)" else "Add VAT on top (Exclude)",
                            color = colors.displayText,
                            fontFamily = Outfit,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Switch(
                        checked = state.isVatInclusive,
                        onCheckedChange = onVatInclusiveChange
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainer,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryRow(
                            "Discount (${state.discountPercent.toInt()}%)",
                            "-${CalculatorEngine.formatNumber(result.firstDiscountAmount)}"
                        )
                        if (state.extraDiscountPercent > 0.0) {
                            SummaryRow(
                                "Extra Discount (${state.extraDiscountPercent.toInt()}%)",
                                "-${CalculatorEngine.formatNumber(result.extraDiscountAmount)}"
                            )
                        }
                        SummaryRow(
                            "Total Saved (${CalculatorEngine.formatNumber(result.effectiveDiscountPercent)}%)",
                            CalculatorEngine.formatNumber(result.discountAmount),
                            highlightValue = true
                        )
                        SummaryRow("After Discount", CalculatorEngine.formatNumber(result.priceAfterDiscount))
                        if (state.isVatInclusive) {
                            SummaryRow("Net (before VAT)", CalculatorEngine.formatNumber(result.netPriceBeforeVat))
                        }
                        SummaryRow("VAT (${state.vatPercent.toInt()}%)", CalculatorEngine.formatNumber(result.vatAmount))
                        HorizontalDivider(color = colors.divider)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Final Total",
                                color = colors.displayText,
                                fontFamily = Outfit,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = CalculatorEngine.formatNumber(result.finalTotal),
                                    color = colors.displayResult,
                                    fontFamily = Outfit,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { copyValue("Final Total", result.finalTotal) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy total",
                                        tint = colors.displaySecondaryText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        FilledTonalButton(
                            onClick = { onSendToCalculator(result.finalTotal) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use Total in Calculator", fontFamily = Outfit, fontSize = 13.sp)
                        }
                    }
                }
            }

            PracticalToolTab.SPLIT_BILL -> {
                val bill = PracticalToolsEngine.parseSafeAmount(state.billInput)
                val split = PracticalToolsEngine.calculateSplitBill(
                    totalAmount = bill,
                    tipPercent = state.tipPercent,
                    peopleCount = state.peopleCount
                )

                OutlinedTextField(
                    value = state.billInput,
                    onValueChange = onBillChange,
                    label = { Text("Bill Subtotal", fontFamily = Outfit) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Tip / Service Charge (%)",
                    color = colors.displaySecondaryText,
                    fontFamily = Outfit,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0.0, 5.0, 10.0, 15.0, 20.0).forEach { tip ->
                        FilterChip(
                            selected = state.tipPercent == tip,
                            onClick = { onTipChange(tip) },
                            label = { Text("${tip.toInt()}%", fontFamily = Outfit, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.equalsKeyBg,
                                selectedLabelColor = colors.equalsKeyText
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Split between ${state.peopleCount} people",
                        color = colors.displayText,
                        fontFamily = Outfit,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onPeopleChange(state.peopleCount - 1) },
                            modifier = Modifier.semantics { contentDescription = "Decrease people count" }
                        ) {
                            Text("−", fontFamily = Outfit, fontSize = 16.sp)
                        }
                        OutlinedButton(
                            onClick = { onPeopleChange(state.peopleCount + 1) },
                            modifier = Modifier.semantics { contentDescription = "Increase people count" }
                        ) {
                            Text("+", fontFamily = Outfit, fontSize = 16.sp)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainer,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryRow("Tip (${state.tipPercent.toInt()}%)", CalculatorEngine.formatNumber(split.tipAmount))
                        SummaryRow("Grand Total", CalculatorEngine.formatNumber(split.grandTotal))
                        HorizontalDivider(color = colors.divider)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Per Person",
                                color = colors.displayText,
                                fontFamily = Outfit,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = CalculatorEngine.formatNumber(split.perPersonAmount),
                                    color = colors.displayResult,
                                    fontFamily = Outfit,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { copyValue("Per Person", split.perPersonAmount) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy per person",
                                        tint = colors.displaySecondaryText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        FilledTonalButton(
                            onClick = { onSendToCalculator(split.perPersonAmount) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use Per Person in Calculator", fontFamily = Outfit, fontSize = 13.sp)
                        }
                    }
                }
            }

            PracticalToolTab.DATE_DIFF -> {
                val diff = PracticalToolsEngine.calculateDateDifference(
                    startMillisUtc = state.startDateMillisUtc,
                    endMillisUtc = state.endDateMillisUtc
                )
                val offsetDays = state.dateOffsetDaysInput.toIntOrNull() ?: 0
                val offsetTargetMillis = PracticalToolsEngine.addDaysToDate(
                    baseMillisUtc = state.startDateMillisUtc,
                    deltaDays = offsetDays
                )

                DateSelectorCard(
                    label = "Start Date",
                    formattedDate = PracticalToolsEngine.formatDateUtc(state.startDateMillisUtc),
                    onClick = { pickingStartDate = true },
                    testTag = "btn_pick_start_date"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    FilledTonalButton(
                        onClick = onSwapDates,
                        modifier = Modifier.testTag("btn_swap_dates")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapVert,
                            contentDescription = "Swap start and end dates",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Swap Dates", fontFamily = Outfit, fontSize = 13.sp)
                    }
                }

                DateSelectorCard(
                    label = "End Date",
                    formattedDate = PracticalToolsEngine.formatDateUtc(state.endDateMillisUtc),
                    onClick = { pickingEndDate = true },
                    testTag = "btn_pick_end_date"
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainer,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val breakdown = buildList {
                            if (diff.years > 0) add("${diff.years} yr")
                            if (diff.months > 0) add("${diff.months} mo")
                            add("${diff.days} d")
                        }.joinToString(" ")

                        SummaryRow("Calendar Breakdown", breakdown)
                        SummaryRow(
                            "Weeks",
                            "${diff.totalWeeks} wk ${diff.remainderDays} d"
                        )
                        SummaryRow(
                            "Approx. Months",
                            "${CalculatorEngine.formatNumber(diff.totalApproxMonths)} months"
                        )
                        HorizontalDivider(color = colors.divider)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Total Days",
                                    color = colors.displayText,
                                    fontFamily = Outfit,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (diff.isReversed) {
                                    Text(
                                        text = "End date is earlier than start date",
                                        color = colors.displaySecondaryText,
                                        fontFamily = Outfit,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${diff.absoluteDays} d",
                                    color = colors.displayResult,
                                    fontFamily = Outfit,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { copyPlainText("Total Days", diff.absoluteDays.toString()) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy total days",
                                        tint = colors.displaySecondaryText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        FilledTonalButton(
                            onClick = { onSendToCalculator(diff.absoluteDays.toDouble()) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use Days in Calculator", fontFamily = Outfit, fontSize = 13.sp)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainer,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Add or Subtract Days from Start Date",
                            color = colors.displayText,
                            fontFamily = Outfit,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedTextField(
                            value = state.dateOffsetDaysInput,
                            onValueChange = onDateOffsetInputChange,
                            label = { Text("Days (+/-)", fontFamily = Outfit) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("date_offset_input")
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(-30, -7, -1, 1, 7, 30, 90).forEach { preset ->
                                FilterChip(
                                    selected = offsetDays == preset,
                                    onClick = { onDateOffsetInputChange(preset.toString()) },
                                    label = {
                                        Text(
                                            text = if (preset > 0) "+$preset d" else "$preset d",
                                            fontFamily = Outfit,
                                            fontSize = 12.sp
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colors.equalsKeyBg,
                                        selectedLabelColor = colors.equalsKeyText
                                    )
                                )
                            }
                        }
                        SummaryRow(
                            "Resulting Date",
                            PracticalToolsEngine.formatDateUtc(offsetTargetMillis),
                            highlightValue = true
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DateSelectorCard(
    label: String,
    formattedDate: String,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalCalculatorColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.divider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    color = colors.displaySecondaryText,
                    fontFamily = Outfit,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = formattedDate,
                    color = colors.displayText,
                    fontFamily = Outfit,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(
                imageVector = Icons.Outlined.CalendarMonth,
                contentDescription = "Select $label",
                tint = colors.accent
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    highlightValue: Boolean = false
) {
    val colors = LocalCalculatorColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = colors.displaySecondaryText,
            fontFamily = Outfit,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            color = if (highlightValue) colors.accent else colors.displayText,
            fontFamily = Outfit,
            fontSize = 14.sp,
            fontWeight = if (highlightValue) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}
