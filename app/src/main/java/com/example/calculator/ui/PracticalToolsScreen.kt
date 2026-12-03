package com.example.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ContentCopy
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
    onVatChange: (Double) -> Unit,
    onVatInclusiveChange: (Boolean) -> Unit,
    onBillChange: (String) -> Unit,
    onTipChange: (Double) -> Unit,
    onPeopleChange: (Int) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val context = LocalContext.current

    val copyValue = { label: String, value: Double ->
        val formatted = CalculatorEngine.formatNumber(value)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, formatted))
        Toast.makeText(context, "Copied $formatted", Toast.LENGTH_SHORT).show()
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
                    Text(text = tab.label, fontFamily = Outfit, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        if (state.activeTab == PracticalToolTab.DISCOUNT_VAT) {
            val price = state.priceInput.toDoubleOrNull() ?: 0.0
            val result = PracticalToolsEngine.calculateDiscountAndTax(
                originalPrice = price,
                discountPercent = state.discountPercent,
                vatPercent = state.vatPercent,
                isVatInclusive = state.isVatInclusive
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
                text = "Discount (%)",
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
                    SummaryRow("Discount (-${state.discountPercent.toInt()}%)", "-${CalculatorEngine.formatNumber(result.discountAmount)}")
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
                            fontWeight = FontWeight.SemiBold
                        )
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
        } else {
            val bill = state.billInput.toDoubleOrNull() ?: 0.0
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
                    fontWeight = FontWeight.Medium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onPeopleChange(state.peopleCount - 1) }) {
                        Text("−", fontFamily = Outfit, fontSize = 16.sp)
                    }
                    OutlinedButton(onClick = { onPeopleChange(state.peopleCount + 1) }) {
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
                            fontWeight = FontWeight.SemiBold
                        )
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
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    val colors = LocalCalculatorColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = colors.displaySecondaryText, fontFamily = Outfit, fontSize = 14.sp)
        Text(text = value, color = colors.displayText, fontFamily = Outfit, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
