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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ReceiptLong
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
import androidx.compose.runtime.mutableStateListOf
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
import com.example.R
import com.example.data.BillItemEntity
import com.example.data.CustomerFolder
import com.example.data.DailyMetalRates
import com.example.data.DiscountType
import com.example.data.EntryType
import com.example.data.KhataEntryEntity
import com.example.data.MetalPurityOption
import com.example.data.PaymentMode
import com.example.ui.theme.BrushedGoldHorizontalBrush
import com.example.ui.theme.ChampagneTint
import com.example.ui.theme.GirviAmber
import com.example.ui.theme.GirviAmberBg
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
import com.example.ui.theme.UdhaarCrimson
import com.example.ui.theme.UdhaarCrimsonBg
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

private data class BillItemDraft(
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

private val CALC_QUICK_ITEMS = listOf("Ring", "Chain", "Payal", "Mangalsutra", "Haar", "Kangan", "Bichhiya")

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
        advanceMode: PaymentMode,
        billItems: List<BillItemEntity>
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var nextDraftUid by remember { mutableLongStateOf(2L) }
    val draftItems = remember {
        val defaultRate = dailyRates.rateFor(MetalPurityOption.GOLD_22K)
        val formattedRate = if (defaultRate % 1.0 == 0.0) defaultRate.toLong().toString() else defaultRate.toString()
        mutableStateListOf(
            BillItemDraft(
                uid = 1L,
                metal = MetalPurityOption.GOLD_22K,
                rateText = formattedRate
            )
        )
    }

    // Bill-level Discount, GST & Payment state
    var discountType by remember { mutableStateOf(DiscountType.FLAT) }
    var discountValueText by remember { mutableStateOf("") }
    var includeGst by remember { mutableStateOf(true) }
    var billDateMillis by remember { mutableLongStateOf(IndianFormatters.todayMillis()) }
    var showBillDatePicker by remember { mutableStateOf(false) }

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

    // Payment Due Reminder State (shown when remaining balance > 0)
    var enableReminder by remember { mutableStateOf(false) }
    var reminderDateMillis by remember { mutableLongStateOf(IndianFormatters.daysAheadMillis(7)) }
    var reminderNote by remember { mutableStateOf("") }
    var showReminderDatePicker by remember { mutableStateOf(false) }

    var validationError by remember { mutableStateOf<String?>(null) }

    val lineCalculations = draftItems.map { it.compute() }
    val combinedSubtotal = lineCalculations.sumOf { it.itemTotal }
    val billSummary = calculateBillSummary(
        itemTotalsSum = combinedSubtotal,
        discountType = discountType,
        discountValue = discountValueText.toDoubleOrNull() ?: 0.0,
        includeGst = includeGst
    )
    val advanceVal = advancePaidText.toDoubleOrNull() ?: 0.0
    val remainingDueBalance = max(0.0, billSummary.grandTotal - advanceVal)

    val matchingFolders = remember(customerSearchText, existingFolders) {
        val q = customerSearchText.trim().lowercase()
        val qDigits = q.filter { it.isDigit() }
        if (q.isEmpty()) existingFolders
        else existingFolders.filter { folder ->
            val pDigits = folder.phone.filter { it.isDigit() }
            folder.customerName.lowercase().contains(q) ||
                folder.phone.lowercase().contains(q) ||
                (qDigits.isNotEmpty() && pDigits.contains(qDigits))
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
                .padding(horizontal = 16.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = RoyalMaroonContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                tint = RoyalMaroon
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Create New Bill (${draftItems.size} ${if (draftItems.size == 1) "Item" else "Items"})",
                            style = MaterialTheme.typography.headlineSmall,
                            color = RoyalMaroon
                        )
                        Text(
                            text = if (prelinkedCustomer != null) {
                                "Customer: ${prelinkedCustomer.customerName} (${prelinkedCustomer.phone})"
                            } else {
                                "Multi-item rate calculator, discount, GST & reminder"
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Dynamic Multi-Item Cards with Built-in Rate Calculator
                draftItems.forEachIndexed { index, draft ->
                    BillItemCalculatorCard(
                        index = index,
                        draft = draft,
                        lineCalc = lineCalculations[index],
                        dailyRates = dailyRates,
                        canRemove = draftItems.size > 1,
                        onUpdate = { updated ->
                            draftItems[index] = updated
                            validationError = null
                        },
                        onRemove = {
                            if (draftItems.size > 1) {
                                draftItems.removeAt(index)
                            }
                        }
                    )
                }

                // "+ Add Another Item" Button
                OutlinedButton(
                    onClick = {
                        val defaultRate = dailyRates.rateFor(MetalPurityOption.GOLD_22K)
                        val formattedRate = if (defaultRate % 1.0 == 0.0) {
                            defaultRate.toLong().toString()
                        } else {
                            defaultRate.toString()
                        }
                        draftItems.add(
                            BillItemDraft(
                                uid = nextDraftUid++,
                                metal = MetalPurityOption.GOLD_22K,
                                rateText = formattedRate
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, HeritageGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ChampagneTint,
                        contentColor = RoyalMaroon
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_another_item_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = RoyalMaroon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+ Add Another Item",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                // 2. Bill Summary, Discount & GST Card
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
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bill Summary",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalMaroon
                                )
                                DatePickerField(
                                    label = "Bill Date",
                                    dateText = IndianFormatters.formatDate(billDateMillis),
                                    onClick = { showBillDatePicker = true },
                                    modifier = Modifier.width(155.dp)
                                )
                            }

                            BreakdownRow(
                                label = "Combined Subtotal (${draftItems.size} ${if (draftItems.size == 1) "item" else "items"})",
                                value = IndianFormatters.formatRupees(billSummary.combinedSubtotal),
                                bold = true
                            )

                            // Discount Section (Flat ₹ or Percentage %)
                            Text(
                                text = "Discount (Chhoot)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoyalMaroon
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DiscountType.entries.forEach { dType ->
                                    FilterChip(
                                        selected = discountType == dType,
                                        onClick = { discountType = dType },
                                        label = { Text(dType.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoyalMaroon,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("discount_type_${dType.name}")
                                    )
                                }
                                OutlinedTextField(
                                    value = discountValueText,
                                    onValueChange = { discountValueText = filterDecimal(it) },
                                    label = {
                                        Text(if (discountType == DiscountType.FLAT) "Discount ₹" else "Discount %")
                                    },
                                    prefix = { if (discountType == DiscountType.FLAT) Text("₹") },
                                    suffix = { if (discountType == DiscountType.PERCENTAGE) Text("%") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("bill_discount_input")
                                )
                            }

                            if (billSummary.discountDeducted > 0) {
                                BreakdownRow(
                                    label = if (discountType == DiscountType.PERCENTAGE) {
                                        "Discount Deducted (${discountValueText}%)"
                                    } else {
                                        "Discount Deducted"
                                    },
                                    value = "-${IndianFormatters.formatRupees(billSummary.discountDeducted)}",
                                    valueColor = JamaEmerald,
                                    bold = true
                                )
                            }

                            // 3% GST Toggle (applied after discount)
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.8.dp, GoldenOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { includeGst = !includeGst }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Apply 3% GST (Pakka Bill)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (includeGst) {
                                                "3% GST after discount: ${IndianFormatters.formatRupees(billSummary.gstAmount)}"
                                            } else {
                                                "Kaccha bill — GST excluded (0%)"
                                            },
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

                            HorizontalDivider(color = HeritageGold.copy(alpha = 0.7f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Grand Total",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalMaroon
                                )
                                Text(
                                    text = IndianFormatters.formatRupees(billSummary.grandTotal),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalMaroon,
                                    modifier = Modifier.testTag("calc_final_total")
                                )
                            }
                        }
                    }
                }

                // 3. Payment & Customer Folder Assignment Section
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
                                text = "Customer Folder & Payment",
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

                            // Amount Paid / Advance
                            OutlinedTextField(
                                value = advancePaidText,
                                onValueChange = { advancePaidText = filterDecimal(it); validationError = null },
                                label = { Text("Amount Paid / Advance (₹)") },
                                prefix = { Text("₹ ") },
                                placeholder = { Text("0 (Full Udhaar) ya ${billSummary.grandTotal.toLong()}") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("calc_advance_paid")
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                FilterChip(
                                    selected = false,
                                    onClick = { advancePaidText = billSummary.grandTotal.toLong().toString() },
                                    label = { Text("Full Paid (${IndianFormatters.formatRupees(billSummary.grandTotal)})") }
                                )
                                if (advanceVal > 0.0) {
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

                            // Remaining Due Balance Banner
                            Surface(
                                color = if (remainingDueBalance > 0.005) UdhaarCrimsonBg else HeritageGoldContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (remainingDueBalance > 0.005) UdhaarCrimson.copy(alpha = 0.35f) else HeritageGold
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
                                    Text(
                                        text = "Remaining Due Balance",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = IndianFormatters.formatRupees(remainingDueBalance),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (remainingDueBalance > 0.005) UdhaarCrimson else JamaEmerald,
                                        modifier = Modifier.testTag("bill_remaining_due")
                                    )
                                }
                            }

                            // 4. Set Payment Reminder (auto-shown when Remaining Due Balance > 0)
                            AnimatedVisibility(visible = remainingDueBalance > 0.005) {
                                Surface(
                                    color = GirviAmberBg.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, HeritageGold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { enableReminder = !enableReminder },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.NotificationsActive,
                                                    contentDescription = null,
                                                    tint = GirviAmber,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Set Payment Reminder",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = RoyalMaroon
                                                )
                                            }
                                            Switch(
                                                checked = enableReminder,
                                                onCheckedChange = { enableReminder = it },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = HeritageGold
                                                ),
                                                modifier = Modifier.testTag("bill_reminder_switch")
                                            )
                                        }

                                        if (enableReminder) {
                                            DatePickerField(
                                                label = "Next Payment / Due Date",
                                                dateText = IndianFormatters.formatDate(reminderDateMillis),
                                                onClick = { showReminderDatePicker = true },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.horizontalScroll(rememberScrollState())
                                            ) {
                                                listOf(7 to "+7 Days", 15 to "+15 Days", 30 to "+1 Month").forEach { (days, lbl) ->
                                                    FilterChip(
                                                        selected = false,
                                                        onClick = { reminderDateMillis = IndianFormatters.daysAheadMillis(days) },
                                                        label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                                                    )
                                                }
                                            }
                                            OutlinedTextField(
                                                value = reminderNote,
                                                onValueChange = { reminderNote = it },
                                                label = { Text("Reminder Note (Optional)") },
                                                placeholder = { Text("e.g., Agle mahine 10 tarikh ko denge") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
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

            // Primary Save Button
            Button(
                onClick = {
                    draftItems.forEachIndexed { idx, draft ->
                        val wt = draft.netWeightText.toDoubleOrNull() ?: 0.0
                        val rt = draft.rateText.toDoubleOrNull() ?: 0.0
                        if (draft.itemName.trim().isEmpty()) {
                            validationError = "Kripya Item #${idx + 1} ka naam darj karein."
                            return@Button
                        }
                        if (wt <= 0.0 || rt <= 0.0) {
                            validationError = "Kripya Item #${idx + 1} ka sahi Net Weight aur Rate darj karein."
                            return@Button
                        }
                    }
                    if (billSummary.grandTotal <= 0.0) {
                        validationError = "Bill Grand Total 0 se adhik hona chahiye."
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

                    if (advanceVal > billSummary.grandTotal + 0.01) {
                        validationError = "Paid amount Grand Total se zyada nahi ho sakti."
                        return@Button
                    }

                    val billItemEntities = draftItems.mapIndexed { idx, draft ->
                        val lc = lineCalculations[idx]
                        BillItemEntity(
                            entryId = 0L,
                            itemName = draft.itemName.trim(),
                            purity = draft.metal.storedPurity,
                            netWeightGrams = draft.netWeightText.toDoubleOrNull() ?: 0.0,
                            ratePerGram = draft.rateText.toDoubleOrNull() ?: 0.0,
                            wastagePercent = draft.wastagePercentText.toDoubleOrNull() ?: 0.0,
                            wastageAmount = lc.wastageCharge,
                            makingType = draft.makingType.name,
                            makingValue = draft.makingValueText.toDoubleOrNull() ?: 0.0,
                            makingChargeAmount = lc.makingCharge,
                            metalPrice = lc.metalPrice,
                            itemTotal = lc.itemTotal
                        )
                    }

                    val totalWeight = billItemEntities.sumOf { it.netWeightGrams }
                    val totalMaking = billItemEntities.sumOf { it.makingChargeAmount }
                    val totalWastage = billItemEntities.sumOf { it.wastageAmount }
                    val displayItemTitle = if (billItemEntities.size == 1) {
                        billItemEntities.first().itemName
                    } else {
                        val previewNames = billItemEntities.take(2).joinToString(" & ") { it.itemName }
                        val extra = if (billItemEntities.size > 2) " +${billItemEntities.size - 2} more" else ""
                        "$previewNames$extra (${billItemEntities.size} Items)"
                    }
                    val firstPurity = billItemEntities.map { it.purity }.distinct().let {
                        if (it.size == 1) it.first() else "Mixed"
                    }
                    val firstRate = if (billItemEntities.size == 1) billItemEntities.first().ratePerGram else 0.0

                    val calcSummary = buildString {
                        if (billItemEntities.size == 1) {
                            val single = billItemEntities.first()
                            append("${single.purity} @ ${IndianFormatters.formatRupees(single.ratePerGram)}/g")
                        } else {
                            append("${billItemEntities.size} Items • Subtotal ${IndianFormatters.formatRupees(billSummary.combinedSubtotal)}")
                        }
                        if (billSummary.discountDeducted > 0) append(" • Disc -${IndianFormatters.formatRupees(billSummary.discountDeducted)}")
                        if (includeGst) append(" • GST 3%")
                    }

                    val savedReminderDate = if (remainingDueBalance > 0.005 && enableReminder) {
                        reminderDateMillis
                    } else null
                    val savedReminderNote = if (savedReminderDate != null) reminderNote.trim() else ""

                    val newEntry = KhataEntryEntity(
                        entryType = EntryType.UDHAAR.name,
                        customerName = targetName,
                        phone = targetPhone,
                        address = targetAddress,
                        itemName = displayItemTitle,
                        purity = firstPurity,
                        grossWeightGrams = totalWeight,
                        netWeightGrams = totalWeight,
                        dateMillis = billDateMillis,
                        totalAmount = billSummary.grandTotal,
                        notes = notes.trim(),
                        ratePerGram = firstRate,
                        makingChargeAmount = totalMaking,
                        wastageAmount = totalWastage,
                        gstAmount = billSummary.gstAmount,
                        gstIncluded = includeGst,
                        rateCalculationSummary = calcSummary,
                        subtotalAmount = billSummary.combinedSubtotal,
                        discountType = discountType.name,
                        discountValue = discountValueText.toDoubleOrNull() ?: 0.0,
                        discountAmount = billSummary.discountDeducted,
                        dueReminderDateMillis = savedReminderDate,
                        dueReminderNote = savedReminderNote
                    )

                    onSaveToCustomerFolder(newEntry, advanceVal, advanceMode, billItemEntities)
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
                        "Save to Customer Folder (${IndianFormatters.formatRupees(billSummary.grandTotal)})"
                    } else {
                        "Confirm & Save Bill (${IndianFormatters.formatRupees(billSummary.grandTotal)})"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showBillDatePicker) {
        IndianDatePickerDialog(
            initialMillis = billDateMillis,
            onDismiss = { showBillDatePicker = false },
            onConfirm = { picked ->
                billDateMillis = picked
                showBillDatePicker = false
            }
        )
    }

    if (showReminderDatePicker) {
        IndianDatePickerDialog(
            initialMillis = reminderDateMillis,
            onDismiss = { showReminderDatePicker = false },
            onConfirm = { picked ->
                reminderDateMillis = picked
                showReminderDatePicker = false
            }
        )
    }
}

@Composable
private fun BillItemCalculatorCard(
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
                                .size(38.dp)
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
                CALC_QUICK_ITEMS.forEach { preset ->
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
