package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DailyMetalRates
import com.example.data.DiscountType
import com.example.data.MetalPurityOption
import com.example.ui.theme.GoldenOutlineStrong
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldContainer
import com.example.ui.theme.OnHeritageGoldContainer
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.RoyalMaroonContainer
import com.example.ui.theme.RoyalMaroonDark
import com.example.ui.theme.UdhaarCrimson
import com.example.ui.theme.WarmSurfaceVariant
import com.example.util.IndianFormatters
import kotlin.math.max
import kotlin.math.roundToLong

enum class MakingChargeType(val label: String) {
    PERCENTAGE("Percentage (%)"),
    FLAT("Flat Amount (₹)")
}

enum class FlatMakingUnit(val label: String) {
    FIXED_RUPEES("Fixed ₹"),
    PER_GRAM("₹ / gram")
}

data class ItemLineCalculation(
    val metalPrice: Double,
    val wastageCharge: Double,
    val makingCharge: Double,
    val itemTotal: Double
)

data class BillSummaryCalculation(
    val combinedSubtotal: Double,
    val discountDeducted: Double,
    val taxableAfterDiscount: Double,
    val gstAmount: Double,
    val grandTotal: Double
)

fun calculateItemLinePrice(
    netWeightGrams: Double,
    ratePerGram: Double,
    wastagePercent: Double,
    makingType: MakingChargeType,
    flatUnit: FlatMakingUnit,
    makingValue: Double
): ItemLineCalculation {
    val safeWeight = netWeightGrams.coerceAtLeast(0.0)
    val safeRate = ratePerGram.coerceAtLeast(0.0)
    val safeWastage = wastagePercent.coerceAtLeast(0.0)
    val safeMakingVal = makingValue.coerceAtLeast(0.0)

    val metalPrice = safeWeight * safeRate
    val wastageCharge = metalPrice * (safeWastage / 100.0)
    val makingCharge = when (makingType) {
        MakingChargeType.PERCENTAGE -> metalPrice * (safeMakingVal / 100.0)
        MakingChargeType.FLAT -> when (flatUnit) {
            FlatMakingUnit.PER_GRAM -> safeWeight * safeMakingVal
            FlatMakingUnit.FIXED_RUPEES -> safeMakingVal
        }
    }
    val metalRounded = metalPrice.roundToLong().toDouble()
    val wastageRounded = wastageCharge.roundToLong().toDouble()
    val makingRounded = makingCharge.roundToLong().toDouble()
    val itemTotal = metalRounded + wastageRounded + makingRounded

    return ItemLineCalculation(
        metalPrice = metalRounded,
        wastageCharge = wastageRounded,
        makingCharge = makingRounded,
        itemTotal = itemTotal
    )
}

fun calculateBillSummary(
    itemTotalsSum: Double,
    discountType: DiscountType,
    discountValue: Double,
    includeGst: Boolean
): BillSummaryCalculation {
    val safeSubtotal = itemTotalsSum.coerceAtLeast(0.0)
    val safeDiscountVal = discountValue.coerceAtLeast(0.0)
    val rawDiscount = when (discountType) {
        DiscountType.FLAT -> safeDiscountVal
        DiscountType.PERCENTAGE -> safeSubtotal * (safeDiscountVal.coerceAtMost(100.0) / 100.0)
    }
    val discountDeducted = rawDiscount.coerceAtMost(safeSubtotal).roundToLong().toDouble()
    val taxable = max(0.0, safeSubtotal - discountDeducted)
    val gstAmount = if (includeGst) (taxable * 0.03).roundToLong().toDouble() else 0.0
    val grandTotal = (taxable + gstAmount).roundToLong().toDouble()

    return BillSummaryCalculation(
        combinedSubtotal = safeSubtotal.roundToLong().toDouble(),
        discountDeducted = discountDeducted,
        taxableAfterDiscount = taxable,
        gstAmount = gstAmount,
        grandTotal = grandTotal
    )
}

internal data class BillItemDraft(
    val uid: Long,
    val itemName: String = "",
    val metal: MetalPurityOption = MetalPurityOption.GOLD_22K,
    val rateText: String = "",
    val rateManuallyOverridden: Boolean = false,
    val netWeightText: String = "",
    val makingType: MakingChargeType = MakingChargeType.PERCENTAGE,
    val flatUnit: FlatMakingUnit = FlatMakingUnit.FIXED_RUPEES,
    val makingValueText: String = "10",
    val wastagePercentText: String = ""
) {
    fun compute(): ItemLineCalculation = calculateItemLinePrice(
        netWeightGrams = netWeightText.toDoubleOrNull() ?: 0.0,
        ratePerGram = rateText.toDoubleOrNull() ?: 0.0,
        wastagePercent = wastagePercentText.toDoubleOrNull() ?: 0.0,
        makingType = makingType,
        flatUnit = flatUnit,
        makingValue = makingValueText.toDoubleOrNull() ?: 0.0
    )
}

private val BILL_QUICK_ITEMS = listOf("Ring", "Chain", "Payal", "Mangalsutra", "Haar", "Kangan", "Bichhiya")

@Composable
internal fun BillItemCalculatorCard(
    index: Int,
    draft: BillItemDraft,
    lineCalc: ItemLineCalculation,
    dailyRates: DailyMetalRates,
    canRemove: Boolean,
    onUpdate: (BillItemDraft) -> Unit,
    onRemove: () -> Unit
) {
    var metalDropdownExpanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, GoldenOutlineStrong),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bill_item_card_$index")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Item Card Header + Live Item Total Pill + Remove button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = RoyalMaroonContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Item #${index + 1}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = RoyalMaroon,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = HeritageGoldContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.7.dp, HeritageGold)
                    ) {
                        Text(
                            text = "Item Total: ${IndianFormatters.formatRupees(lineCalc.itemTotal)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = OnHeritageGoldContainer,
                            modifier = Modifier
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                .testTag("item_total_$index")
                        )
                    }
                    if (canRemove) {
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("remove_item_$index")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove Item #${index + 1}",
                                tint = UdhaarCrimson,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // Item Name / Description
            OutlinedTextField(
                value = draft.itemName,
                onValueChange = { onUpdate(draft.copy(itemName = it)) },
                label = { Text("Item Name / Description *") },
                placeholder = { Text("e.g., Ring, Chain, Payal") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_item_name_$index")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BILL_QUICK_ITEMS.forEach { preset ->
                    FilterChip(
                        selected = draft.itemName.equals(preset, ignoreCase = true),
                        onClick = { onUpdate(draft.copy(itemName = preset)) },
                        label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HeritageGoldContainer,
                            selectedLabelColor = OnHeritageGoldContainer
                        )
                    )
                }
            }

            // Metal & Purity Dropdown + Per-Gram Rate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = draft.metal.displayLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Metal & Purity") },
                        trailingIcon = { Icon(Icons.Outlined.ArrowDropDown, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { metalDropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = metalDropdownExpanded,
                        onDismissRequest = { metalDropdownExpanded = false }
                    ) {
                        MetalPurityOption.entries.forEach { option ->
                            val savedRate = dailyRates.rateFor(option)
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(option.displayLabel, fontWeight = FontWeight.SemiBold)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("${IndianFormatters.formatRupees(savedRate)}/g", color = RoyalMaroon)
                                    }
                                },
                                onClick = {
                                    val rStr = if (savedRate % 1.0 == 0.0) {
                                        savedRate.toLong().toString()
                                    } else {
                                        savedRate.toString()
                                    }
                                    onUpdate(
                                        draft.copy(
                                            metal = option,
                                            rateText = rStr,
                                            rateManuallyOverridden = false
                                        )
                                    )
                                    metalDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = draft.rateText,
                    onValueChange = {
                        onUpdate(draft.copy(rateText = filterDecimal(it), rateManuallyOverridden = true))
                    },
                    label = { Text(if (draft.rateManuallyOverridden) "Rate (Custom)" else "Today Rate") },
                    prefix = { Text("₹") },
                    suffix = { Text("/g") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_rate_input_$index")
                )
            }

            // Net Weight + Wastage %
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft.netWeightText,
                    onValueChange = { onUpdate(draft.copy(netWeightText = filterDecimal(it))) },
                    label = { Text("Net Weight (g) *") },
                    placeholder = { Text("12.450") },
                    suffix = { Text("g") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("calc_net_weight_$index")
                )
                OutlinedTextField(
                    value = draft.wastagePercentText,
                    onValueChange = { onUpdate(draft.copy(wastagePercentText = filterDecimal(it))) },
                    label = { Text("Wastage %") },
                    placeholder = { Text("0") },
                    suffix = { Text("%") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("calc_wastage_percent_$index")
                )
            }

            // Making Charge Toggle (% vs Flat ₹) + Value
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MakingChargeType.entries.forEach { mType ->
                    FilterChip(
                        selected = draft.makingType == mType,
                        onClick = {
                            val defaultVal = if (mType == MakingChargeType.PERCENTAGE &&
                                (draft.makingValueText == "2500" || draft.makingValueText == "650")
                            ) {
                                "10"
                            } else if (mType == MakingChargeType.FLAT && draft.makingValueText == "10") {
                                if (draft.flatUnit == FlatMakingUnit.FIXED_RUPEES) "2500" else "650"
                            } else {
                                draft.makingValueText
                            }
                            onUpdate(draft.copy(makingType = mType, makingValueText = defaultVal))
                        },
                        label = { Text(mType.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalMaroon,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                OutlinedTextField(
                    value = draft.makingValueText,
                    onValueChange = { onUpdate(draft.copy(makingValueText = filterDecimal(it))) },
                    label = {
                        Text(
                            when {
                                draft.makingType == MakingChargeType.PERCENTAGE -> "Making %"
                                draft.flatUnit == FlatMakingUnit.PER_GRAM -> "₹ / g"
                                else -> "Flat ₹"
                            }
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_making_value_$index")
                )
            }

            if (draft.makingType == MakingChargeType.FLAT) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlatMakingUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = draft.flatUnit == unit,
                            onClick = { onUpdate(draft.copy(flatUnit = unit)) },
                            label = { Text(unit.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HeritageGold,
                                selectedLabelColor = RoyalMaroonDark
                            )
                        )
                    }
                }
            }

            // Live Item Mini-Breakdown Strip
            Surface(
                color = WarmSurfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = buildString {
                        append("Metal ${IndianFormatters.formatRupees(lineCalc.metalPrice)}")
                        if (lineCalc.wastageCharge > 0) {
                            append(" + Wastage ${IndianFormatters.formatRupees(lineCalc.wastageCharge)}")
                        }
                        append(" + Making ${IndianFormatters.formatRupees(lineCalc.makingCharge)}")
                        append(" = ${IndianFormatters.formatRupees(lineCalc.itemTotal)}")
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = RoyalMaroonDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
internal fun BreakdownRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = valueColor
        )
    }
}
