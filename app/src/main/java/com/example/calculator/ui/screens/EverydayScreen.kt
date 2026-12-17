package com.example.calculator.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.engine.EverydayEngine
import com.example.calculator.model.EverydayState
import com.example.calculator.model.EverydaySubMode
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.Outfit
import com.example.ui.theme.ZxMotion
import java.util.Currency
import java.util.Locale

@Composable
fun EverydayScreen(
    state: EverydayState,
    onSelectSubMode: (EverydaySubMode) -> Unit,
    onUpdateState: ((EverydayState) -> EverydayState) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val currencySymbol = remember {
        runCatching { Currency.getInstance(Locale.getDefault()).symbol }.getOrDefault("")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sub-mode chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EverydaySubMode.entries.forEach { sub ->
                val selected = state.subMode == sub
                FilterChip(
                    selected = selected,
                    onClick = { onSelectSubMode(sub) },
                    label = {
                        Text(
                            text = sub.label,
                            fontFamily = Outfit,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.equalsKeyBg,
                        selectedLabelColor = colors.equalsKeyText,
                        containerColor = colors.surfaceContainer,
                        labelColor = colors.displayText
                    ),
                    border = if (selected) null else BorderStroke(1.dp, colors.divider),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        AnimatedContent(
            targetState = state.subMode,
            transitionSpec = { ZxMotion.modeTransition(if (targetState.ordinal > initialState.ordinal) 1 else -1) },
            label = "everyday_submode_transition"
        ) { subMode ->
            when (subMode) {
                EverydaySubMode.VAT -> {
                    val res = remember(state.vatAmount, state.vatRate, state.vatInclusive) {
                        EverydayEngine.calculateVat(state.vatAmount, state.vatRate, state.vatInclusive)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumericField("Amount ($currencySymbol)", "0", state.vatAmount) { v ->
                            onUpdateState { it.copy(vatAmount = v) }
                        }
                        NumericField("VAT Rate (%)", "Enter rate", state.vatRate) { v ->
                            onUpdateState { it.copy(vatRate = v) }
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainer,
                            border = BorderStroke(1.dp, colors.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Price includes VAT", fontFamily = Outfit, color = colors.displayText)
                                Switch(
                                    checked = state.vatInclusive,
                                    onCheckedChange = { checked -> onUpdateState { it.copy(vatInclusive = checked) } }
                                )
                            }
                        }
                        ResultCard(
                            rows = listOf(
                                "Before VAT" to "$currencySymbol${EverydayEngine.formatMoney(res.baseAmount)}",
                                "VAT (${state.vatRate.ifBlank { "0" }}%)" to "$currencySymbol${EverydayEngine.formatMoney(res.vatAmount)}"
                            ),
                            highlightLabel = "Total",
                            highlightValue = "$currencySymbol${EverydayEngine.formatMoney(res.totalAmount)}"
                        )
                    }
                }

                EverydaySubMode.DISCOUNT -> {
                    val res = remember(state.discountPrice, state.discountPercent) {
                        EverydayEngine.calculateDiscount(state.discountPrice, state.discountPercent)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumericField("Original Price ($currencySymbol)", "0", state.discountPrice) { v ->
                            onUpdateState { it.copy(discountPrice = v) }
                        }
                        NumericField("Discount (%)", "0", state.discountPercent) { v ->
                            onUpdateState { it.copy(discountPercent = v) }
                        }
                        ResultCard(
                            rows = listOf("You save" to "$currencySymbol${EverydayEngine.formatMoney(res.savedAmount)}"),
                            highlightLabel = "Final Price",
                            highlightValue = "$currencySymbol${EverydayEngine.formatMoney(res.finalPrice)}"
                        )
                    }
                }

                EverydaySubMode.SPLIT -> {
                    val res = remember(state.splitTotal, state.splitPeople, state.splitTipPercent) {
                        EverydayEngine.calculateBillSplit(state.splitTotal, state.splitPeople, state.splitTipPercent)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumericField("Bill Total ($currencySymbol)", "0", state.splitTotal) { v ->
                            onUpdateState { it.copy(splitTotal = v) }
                        }
                        NumericField("Number of People", "1", state.splitPeople) { v ->
                            onUpdateState { it.copy(splitPeople = v) }
                        }
                        NumericField("Tip / Service (%)", "0", state.splitTipPercent) { v ->
                            onUpdateState { it.copy(splitTipPercent = v) }
                        }
                        ResultCard(
                            rows = listOf(
                                "Tip / Service" to "$currencySymbol${EverydayEngine.formatMoney(res.tipAmount)}",
                                "Grand Total" to "$currencySymbol${EverydayEngine.formatMoney(res.grandTotal)}"
                            ),
                            highlightLabel = "Per Person",
                            highlightValue = "$currencySymbol${EverydayEngine.formatMoney(res.perPerson)}"
                        )
                    }
                }

                EverydaySubMode.LOAN -> {
                    val res = remember(state.loanPrincipal, state.loanAnnualRate, state.loanMonths) {
                        EverydayEngine.calculateLoan(state.loanPrincipal, state.loanAnnualRate, state.loanMonths)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumericField("Loan Principal ($currencySymbol)", "0", state.loanPrincipal) { v ->
                            onUpdateState { it.copy(loanPrincipal = v) }
                        }
                        NumericField("Annual Interest (%)", "0", state.loanAnnualRate) { v ->
                            onUpdateState { it.copy(loanAnnualRate = v) }
                        }
                        NumericField("Months", "12", state.loanMonths) { v ->
                            onUpdateState { it.copy(loanMonths = v) }
                        }
                        ResultCard(
                            rows = listOf(
                                "Total Interest" to "$currencySymbol${EverydayEngine.formatMoney(res.totalInterest)}",
                                "Total Payment" to "$currencySymbol${EverydayEngine.formatMoney(res.totalPayment)}"
                            ),
                            highlightLabel = "Monthly Payment",
                            highlightValue = "$currencySymbol${EverydayEngine.formatMoney(res.monthlyPayment)}"
                        )
                    }
                }

                EverydaySubMode.DATE -> {
                    val res = remember(state.startDateIso, state.endDateIso) {
                        EverydayEngine.calculateDateDiff(state.startDateIso, state.endDateIso)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = state.startDateIso,
                            onValueChange = { v -> onUpdateState { it.copy(startDateIso = v) } },
                            label = { Text("Start Date (YYYY-MM-DD)", fontFamily = Outfit) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = state.endDateIso,
                            onValueChange = { v -> onUpdateState { it.copy(endDateIso = v) } },
                            label = { Text("End Date (YYYY-MM-DD)", fontFamily = Outfit) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (res != null) {
                            ResultCard(
                                rows = listOf(
                                    "Weeks + Days" to "${res.weeks} wk ${res.remainingDays} d",
                                    "Approx. Months" to String.format(Locale.US, "%.1f mo", res.approxMonths)
                                ),
                                highlightLabel = "Total Days",
                                highlightValue = "${res.days} days"
                            )
                        } else {
                            Text(
                                text = "Enter valid dates in YYYY-MM-DD format.",
                                fontFamily = Outfit,
                                color = colors.displaySecondaryText
                            )
                        }
                    }
                }
            }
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
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ResultCard(
    rows: List<Pair<String, String>>,
    highlightLabel: String,
    highlightValue: String
) {
    val colors = LocalCalculatorColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, fontFamily = Outfit, fontSize = 14.sp, color = colors.displaySecondaryText)
                    AnimatedContent(
                        targetState = value,
                        transitionSpec = { ZxMotion.numberTickerTransition(up = true) },
                        label = "everyday_row_$label"
                    ) { txt ->
                        Text(txt, fontFamily = Outfit, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = colors.displayText)
                    }
                }
            }
            HorizontalDivider(color = colors.divider)
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(highlightLabel, fontFamily = Outfit, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = colors.accent)
                AnimatedContent(
                    targetState = highlightValue,
                    transitionSpec = { ZxMotion.numberTickerTransition(up = true) },
                    label = "everyday_highlight"
                ) { txt ->
                    Text(txt, fontFamily = Outfit, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = colors.displayResult)
                }
            }
        }
    }
}
