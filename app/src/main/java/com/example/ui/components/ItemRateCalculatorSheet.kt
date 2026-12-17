package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomerFolder
import com.example.data.DailyMetalRates
import com.example.data.EntryType
import com.example.data.KhataEntryEntity
import com.example.data.MetalPurityOption
import com.example.data.PaymentMode
import com.example.ui.theme.BrushedGoldHorizontalBrush
import com.example.ui.theme.ChampagneTint
import com.example.ui.theme.GirviAmber
import com.example.ui.theme.GoldenOutline
import com.example.ui.theme.GoldenOutlineStrong
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldBright
import com.example.ui.theme.HeritageGoldContainer
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.JamaEmerald
import com.example.ui.theme.OnHeritageGoldContainer
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.RoyalMaroonContainer
import com.example.ui.theme.RoyalMaroonDark
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.UdhaarCrimson
import com.example.ui.theme.UdhaarCrimsonBg
import com.example.ui.theme.WarmSurfaceVariant
import com.example.util.IndianFormatters
import kotlin.math.max
import kotlin.math.roundToLong

enum class MakingChargeType(val label: String) {
    PERCENTAGE("Percentage (%)"),
    FLAT("Flat Amount")
}

enum class FlatMakingUnit(val label: String) {
    PER_GRAM("₹ / gram"),
    FIXED_RUPEES("Fixed ₹")
}

data class ItemRateCalculation(
    val metalPrice: Double,
    val wastageCharge: Double,
    val makingCharge: Double,
    val subtotal: Double,
    val gstAmount: Double,
    val finalTotal: Double
)

fun calculateItemPrice(
    netWeightGrams: Double,
    ratePerGram: Double,
    wastagePercent: Double,
    makingType: MakingChargeType,
    flatUnit: FlatMakingUnit,
    makingValue: Double,
    includeGst: Boolean
): ItemRateCalculation {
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
    val subtotal = metalPrice + wastageCharge + makingCharge
    val gstAmount = if (includeGst) subtotal * 0.03 else 0.0
    val finalTotal = (subtotal + gstAmount).roundToLong().toDouble()

    return ItemRateCalculation(
        metalPrice = metalPrice.roundToLong().toDouble(),
        wastageCharge = wastageCharge.roundToLong().toDouble(),
        makingCharge = makingCharge.roundToLong().toDouble(),
        subtotal = subtotal.roundToLong().toDouble(),
        gstAmount = gstAmount.roundToLong().toDouble(),
        finalTotal = finalTotal
    )
}

private val CALC_QUICK_ITEMS = listOf("Chain", "Ring", "Mangalsutra", "Payal", "Haar", "Kangan", "Bichhiya")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemRateCalculatorSheet(
    dailyRates: DailyMetalRates,
    existingFolders: List<CustomerFolder>,
    prelinkedCustomer: CustomerFolder? = null,
    onDismiss: () -> Unit,
    onSaveToCustomerFolder: (
        entry: KhataEntryEntity,
        advanceAmount: Double,
        advanceMode: PaymentMode
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var itemName by remember { mutableStateOf("") }
    var selectedMetal by remember { mutableStateOf(MetalPurityOption.GOLD_22K) }
    var metalDropdownExpanded by remember { mutableStateOf(false) }

    var rateText by remember {
        val initialRate = dailyRates.rateFor(MetalPurityOption.GOLD_22K)
        mutableStateOf(if (initialRate % 1.0 == 0.0) initialRate.toLong().toString() else initialRate.toString())
    }
    var rateManuallyOverridden by remember { mutableStateOf(false) }

    var netWeightText by remember { mutableStateOf("") }
    var makingType by remember { mutableStateOf(MakingChargeType.PERCENTAGE) }
    var flatUnit by remember { mutableStateOf(FlatMakingUnit.PER_GRAM) }
    var makingValueText by remember { mutableStateOf("10") }
    var wastagePercentText by remember { mutableStateOf("") }
    var includeGst by remember { mutableStateOf(true) }
    var billDateMillis by remember { mutableLongStateOf(IndianFormatters.todayMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Customer Folder Linking State
    var showSaveCustomerSection by remember { mutableStateOf(prelinkedCustomer != null) }
    var useExistingCustomer by remember { mutableStateOf(prelinkedCustomer != null || existingFolders.isNotEmpty()) }
    var customerSearchText by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf(prelinkedCustomer) }

    var newCustomerName by remember { mutableStateOf("") }
    var newCustomerPhone by remember { mutableStateOf("") }
    var newCustomerAddress by remember { mutableStateOf("") }
    var advancePaidText by remember { mutableStateOf("") }
    var advanceMode by remember { mutableStateOf(PaymentMode.CASH) }
    var notes by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val netWeightVal = netWeightText.toDoubleOrNull() ?: 0.0
    val rateVal = rateText.toDoubleOrNull() ?: 0.0
    val wastageVal = wastagePercentText.toDoubleOrNull() ?: 0.0
    val makingVal = makingValueText.toDoubleOrNull() ?: 0.0

    val calc = remember(netWeightVal, rateVal, wastageVal, makingType, flatUnit, makingVal, includeGst) {
        calculateItemPrice(
            netWeightGrams = netWeightVal,
            ratePerGram = rateVal,
            wastagePercent = wastageVal,
            makingType = makingType,
            flatUnit = flatUnit,
            makingValue = makingVal,
            includeGst = includeGst
        )
    }

    val matchingFolders = remember(customerSearchText, existingFolders) {
        val q = customerSearchText.trim().lowercase()
        if (q.isEmpty()) existingFolders
        else existingFolders.filter { folder ->
            folder.customerName.lowercase().contains(q) ||
                folder.phone.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = RoyalMaroonContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Calculate,
                                contentDescription = null,
                                tint = RoyalMaroon
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Item Rate Calculator",
                            style = MaterialTheme.typography.headlineSmall,
                            color = RoyalMaroon
                        )
                        Text(
                            text = if (prelinkedCustomer != null) {
                                "Linked to: ${prelinkedCustomer.customerName} (${prelinkedCustomer.phone})"
                            } else {
                                "Live gold/silver billing & customer folder save"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            RoyalDiamondDivider(
                lineColor = HeritageGold,
                diamondColor = HeritageGold,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // 1. Item Name / Description
                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it; validationError = null },
                    label = { Text("Item Name / Description *") },
                    placeholder = { Text("e.g., 22K Gold Chain, Ring, Payal") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_item_name")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CALC_QUICK_ITEMS.forEach { preset ->
                        FilterChip(
                            selected = itemName.equals(preset, ignoreCase = true),
                            onClick = { itemName = preset; validationError = null },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HeritageGoldContainer,
                                selectedLabelColor = OnHeritageGoldContainer
                            )
                        )
                    }
                }

                // 2. Metal & Purity Dropdown + Auto-filled Rate (with Manual Override)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = selectedMetal.displayLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Metal & Purity") },
                            trailingIcon = {
                                Icon(Icons.Outlined.ArrowDropDown, contentDescription = null)
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { metalDropdownExpanded = true }
                                .testTag("calc_metal_dropdown")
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
                                            Text(
                                                "${IndianFormatters.formatRupees(savedRate)}/g",
                                                color = RoyalMaroon
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedMetal = option
                                        rateManuallyOverridden = false
                                        rateText = if (savedRate % 1.0 == 0.0) {
                                            savedRate.toLong().toString()
                                        } else {
                                            savedRate.toString()
                                        }
                                        metalDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = rateText,
                        onValueChange = {
                            rateText = filterDecimal(it)
                            rateManuallyOverridden = true
                            validationError = null
                        },
                        label = {
                            Text(if (rateManuallyOverridden) "Rate (Custom)" else "Today Rate")
                        },
                        prefix = { Text("₹") },
                        suffix = { Text("/g") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_rate_input")
                    )
                }

                // 3. Net Weight (decimals like 12.450) & Wastage % (optional)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = netWeightText,
                        onValueChange = { netWeightText = filterDecimal(it); validationError = null },
                        label = { Text("Net Weight (g) *") },
                        placeholder = { Text("e.g., 12.450") },
                        suffix = { Text("g") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("calc_net_weight")
                    )
                    OutlinedTextField(
                        value = wastagePercentText,
                        onValueChange = { wastagePercentText = filterDecimal(it) },
                        label = { Text("Wastage % (Opt.)") },
                        placeholder = { Text("0") },
                        suffix = { Text("%") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("calc_wastage_percent")
                    )
                }

                // 4. Making Charge Selector: Percentage (%) vs Flat Amount (₹/g or Fixed ₹)
                Text(
                    text = "Making Charge",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = RoyalMaroon
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MakingChargeType.entries.forEach { type ->
                        FilterChip(
                            selected = makingType == type,
                            onClick = {
                                makingType = type
                                if (type == MakingChargeType.PERCENTAGE && makingValueText == "650") {
                                    makingValueText = "10"
                                } else if (type == MakingChargeType.FLAT && makingValueText == "10") {
                                    makingValueText = if (flatUnit == FlatMakingUnit.PER_GRAM) "650" else "2500"
                                }
                            },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalMaroon,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (makingType == MakingChargeType.FLAT) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FlatMakingUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = flatUnit == unit,
                                onClick = { flatUnit = unit },
                                label = { Text(unit.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HeritageGold,
                                    selectedLabelColor = RoyalMaroonDark
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = makingValueText,
                        onValueChange = { makingValueText = filterDecimal(it) },
                        label = {
                            Text(
                                when {
                                    makingType == MakingChargeType.PERCENTAGE -> "Making %"
                                    flatUnit == FlatMakingUnit.PER_GRAM -> "Making ₹ / gram"
                                    else -> "Fixed Making ₹"
                                }
                            )
                        },
                        prefix = {
                            if (makingType == MakingChargeType.FLAT) Text("₹ ")
                        },
                        suffix = {
                            if (makingType == MakingChargeType.PERCENTAGE) Text("%")
                            else if (flatUnit == FlatMakingUnit.PER_GRAM) Text("/g")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_making_value")
                    )

                    DatePickerField(
                        label = "Bill Date",
                        dateText = IndianFormatters.formatDate(billDateMillis),
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                // 5. GST Toggle (3% Pakka vs Kaccha Bill)
                Surface(
                    color = WarmSurfaceVariant.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, GoldenOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { includeGst = !includeGst }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Include 3% GST (Pakka Bill)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (includeGst) "3% GST joda ja raha hai" else "Kaccha bill — GST excluded (0%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = includeGst,
                            onCheckedChange = { includeGst = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = RoyalMaroon
                            ),
                            modifier = Modifier.testTag("calc_gst_switch")
                        )
                    }
                }

                // 6. Live Price Breakdown Card
                Surface(
                    color = ChampagneTint,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.3.dp, HeritageGold),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(BrushedGoldHorizontalBrush)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Live Price Breakdown",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = RoyalMaroon
                            )
                            BreakdownRow(
                                label = "Metal Price (${IndianFormatters.formatWeight(netWeightVal)} × ${IndianFormatters.formatRupees(rateVal)}/g)",
                                value = IndianFormatters.formatRupees(calc.metalPrice)
                            )
                            if (wastageVal > 0.0 || calc.wastageCharge > 0.0) {
                                BreakdownRow(
                                    label = "Wastage Charge (${wastagePercentText.ifBlank { "0" }}%)",
                                    value = IndianFormatters.formatRupees(calc.wastageCharge)
                                )
                            }
                            BreakdownRow(
                                label = when {
                                    makingType == MakingChargeType.PERCENTAGE -> "Making Charge (${makingValueText.ifBlank { "0" }}%)"
                                    flatUnit == FlatMakingUnit.PER_GRAM -> "Making Charge (${IndianFormatters.formatRupees(makingVal)}/g)"
                                    else -> "Making Charge (Fixed)"
                                },
                                value = IndianFormatters.formatRupees(calc.makingCharge)
                            )
                            HorizontalDivider(color = GoldenOutline)
                            BreakdownRow(
                                label = "Subtotal",
                                value = IndianFormatters.formatRupees(calc.subtotal),
                                bold = true
                            )
                            if (includeGst) {
                                BreakdownRow(
                                    label = "GST (3%)",
                                    value = IndianFormatters.formatRupees(calc.gstAmount),
                                    valueColor = GirviAmber
                                )
                            }
                            HorizontalDivider(color = HeritageGold.copy(alpha = 0.7f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Final Total Amount",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalMaroon
                                )
                                Text(
                                    text = IndianFormatters.formatRupees(calc.finalTotal),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalMaroon,
                                    modifier = Modifier.testTag("calc_final_total")
                                )
                            }
                        }
                    }
                }

                // 7. Save to Customer Folder Section (expanded inline when Save button tapped or pre-linked)
                AnimatedVisibility(visible = showSaveCustomerSection) {
                    Surface(
                        color = IvoryBackground,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, GoldenOutlineStrong),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Customer Folder Details",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = RoyalMaroon
                            )

                            if (prelinkedCustomer != null) {
                                Surface(
                                    color = RoyalMaroonContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.FolderSpecial,
                                            contentDescription = null,
                                            tint = RoyalMaroon
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = prelinkedCustomer.customerName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = RoyalMaroon
                                            )
                                            Text(
                                                text = listOfNotNull(
                                                    prelinkedCustomer.phone.takeIf { it.isNotBlank() },
                                                    prelinkedCustomer.address.takeIf { it.isNotBlank() }
                                                ).joinToString(" • "),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = useExistingCustomer,
                                        onClick = { useExistingCustomer = true; validationError = null },
                                        label = { Text("Existing Folder") },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.FolderSpecial, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoyalMaroon,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = !useExistingCustomer,
                                        onClick = { useExistingCustomer = false; validationError = null },
                                        label = { Text("New Customer") },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoyalMaroon,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (useExistingCustomer) {
                                    OutlinedTextField(
                                        value = customerSearchText,
                                        onValueChange = { customerSearchText = it },
                                        label = { Text("Search Customer Name / Last 4 Digits") },
                                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (matchingFolders.isEmpty()) {
                                        Text(
                                            text = "Koi matching customer folder nahi mila. 'New Customer' chunein.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            matchingFolders.take(4).forEach { folder ->
                                                val isPicked = selectedFolder?.folderId == folder.folderId
                                                Surface(
                                                    onClick = { selectedFolder = folder; validationError = null },
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (isPicked) RoyalMaroonContainer else MaterialTheme.colorScheme.surface,
                                                    border = BorderStroke(
                                                        width = if (isPicked) 1.5.dp else 0.8.dp,
                                                        color = if (isPicked) RoyalMaroon else GoldenOutline
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = folder.customerName,
                                                                style = MaterialTheme.typography.titleSmall,
                                                                color = RoyalMaroon
                                                            )
                                                            Text(
                                                                text = folder.phone.ifBlank { "No Mobile" },
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        Text(
                                                            text = if (isPicked) "Selected ✓" else "Due: ${IndianFormatters.formatRupees(folder.totalPendingDue)}",
                                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = if (isPicked) RoyalMaroon else UdhaarCrimson
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = newCustomerName,
                                        onValueChange = { newCustomerName = it; validationError = null },
                                        label = { Text("Customer Name *") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("calc_new_cust_name")
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = newCustomerPhone,
                                            onValueChange = { input ->
                                                newCustomerPhone = input.filter { it.isDigit() || it == '+' }.take(15)
                                                validationError = null
                                            },
                                            label = { Text("Mobile Number *") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("calc_new_cust_phone")
                                        )
                                        OutlinedTextField(
                                            value = newCustomerAddress,
                                            onValueChange = { newCustomerAddress = it },
                                            label = { Text("Address / Village") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            // Advance / Paid at purchase time
                            OutlinedTextField(
                                value = advancePaidText,
                                onValueChange = { advancePaidText = filterDecimal(it); validationError = null },
                                label = { Text("Paid / Advance Amount (Optional)") },
                                prefix = { Text("₹ ") },
                                placeholder = { Text("0 (Full Udhaar) ya ${calc.finalTotal.toLong()}") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("calc_advance_paid")
                            )

                            val advVal = advancePaidText.toDoubleOrNull() ?: 0.0
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                FilterChip(
                                    selected = false,
                                    onClick = { advancePaidText = calc.finalTotal.toLong().toString() },
                                    label = { Text("Full Paid (${IndianFormatters.formatRupees(calc.finalTotal)})") }
                                )
                                if (advVal > 0.0) {
                                    listOf(PaymentMode.CASH, PaymentMode.UPI, PaymentMode.BANK).forEach { mode ->
                                        FilterChip(
                                            selected = advanceMode == mode,
                                            onClick = { advanceMode = mode },
                                            label = { Text(mode.label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = JamaEmerald,
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Bill Note (Optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (validationError != null) {
                    Surface(
                        color = UdhaarCrimsonBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = UdhaarCrimson,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary "Save to Customer Folder" Button
            Button(
                onClick = {
                    val trimmedItem = itemName.trim()
                    if (trimmedItem.isEmpty()) {
                        validationError = "Kripya Item Name darj karein."
                        return@Button
                    }
                    if (netWeightVal <= 0.0 || rateVal <= 0.0 || calc.finalTotal <= 0.0) {
                        validationError = "Kripya sahi Net Weight aur Rate darj karein."
                        return@Button
                    }
                    if (!showSaveCustomerSection) {
                        showSaveCustomerSection = true
                        return@Button
                    }

                    val targetName: String
                    val targetPhone: String
                    val targetAddress: String
                    if (prelinkedCustomer != null) {
                        targetName = prelinkedCustomer.customerName
                        targetPhone = prelinkedCustomer.phone
                        targetAddress = prelinkedCustomer.address
                    } else if (useExistingCustomer) {
                        val picked = selectedFolder
                        if (picked == null) {
                            validationError = "Kripya list se koi Customer Folder chunein ya 'New Customer' select karein."
                            return@Button
                        }
                        targetName = picked.customerName
                        targetPhone = picked.phone
                        targetAddress = picked.address
                    } else {
                        val cName = newCustomerName.trim()
                        val cPhone = newCustomerPhone.trim()
                        if (cName.isEmpty()) {
                            validationError = "Kripya Customer Name darj karein."
                            return@Button
                        }
                        if (cPhone.length < 7) {
                            validationError = "Unique folder ke liye sahi Mobile Number darj karein."
                            return@Button
                        }
                        targetName = cName
                        targetPhone = cPhone
                        targetAddress = newCustomerAddress.trim()
                    }

                    val advAmt = advancePaidText.toDoubleOrNull() ?: 0.0
                    if (advAmt > calc.finalTotal + 0.01) {
                        validationError = "Advance payment Final Total se zyada nahi ho sakti."
                        return@Button
                    }

                    val calcSummary = buildString {
                        append("${selectedMetal.shortLabel} @ ${IndianFormatters.formatRupees(rateVal)}/g")
                        if (calc.wastageCharge > 0) append(" • Wastage ${IndianFormatters.formatRupees(calc.wastageCharge)}")
                        if (calc.makingCharge > 0) append(" • Making ${IndianFormatters.formatRupees(calc.makingCharge)}")
                        if (includeGst) append(" • GST 3%")
                    }

                    val newEntry = KhataEntryEntity(
                        entryType = EntryType.UDHAAR.name,
                        customerName = targetName,
                        phone = targetPhone,
                        address = targetAddress,
                        itemName = trimmedItem,
                        purity = selectedMetal.storedPurity,
                        grossWeightGrams = netWeightVal,
                        netWeightGrams = netWeightVal,
                        dateMillis = billDateMillis,
                        totalAmount = calc.finalTotal,
                        notes = notes.trim(),
                        ratePerGram = rateVal,
                        makingChargeAmount = calc.makingCharge,
                        wastageAmount = calc.wastageCharge,
                        gstAmount = calc.gstAmount,
                        gstIncluded = includeGst,
                        rateCalculationSummary = calcSummary
                    )

                    onSaveToCustomerFolder(newEntry, advAmt, advanceMode)
                    onDismiss()
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalMaroon,
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, HeritageGoldBright.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_to_customer_folder_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.FolderSpecial,
                    contentDescription = null,
                    tint = HeritageGoldBright,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (!showSaveCustomerSection) {
                        "Save to Customer Folder"
                    } else {
                        "Confirm & Save (${IndianFormatters.formatRupees(calc.finalTotal)})"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showDatePicker) {
        IndianDatePickerDialog(
            initialMillis = billDateMillis,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                billDateMillis = picked
                showDatePicker = false
            }
        )
    }
}

@Composable
private fun BreakdownRow(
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
