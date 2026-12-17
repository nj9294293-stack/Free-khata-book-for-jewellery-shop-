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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldBright
import com.example.ui.theme.HeritageGoldContainer
import com.example.ui.theme.JamaEmerald
import com.example.ui.theme.OnHeritageGoldContainer
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.RoyalMaroonContainer
import com.example.ui.theme.UdhaarCrimson
import com.example.ui.theme.UdhaarCrimsonBg
import com.example.ui.theme.WarmSurfaceVariant
import com.example.util.IndianFormatters
import kotlin.math.max

private val PURITY_OPTIONS = listOf("22K", "18K", "24K", "Silver", "Other")
private val QUICK_ITEMS = listOf("Gold Ring", "Gold Chain", "Mangalsutra", "Payal", "Gold Haar", "Kangan")
private val QUICK_RATES = listOf("1.5", "2.0", "2.5", "3.0")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditEntrySheet(
    dailyRates: DailyMetalRates,
    existingFolders: List<CustomerFolder>,
    prelinkedCustomer: CustomerFolder? = null,
    editingEntry: KhataEntryEntity? = null,
    onDismiss: () -> Unit,
    onSaveNew: (
        entry: KhataEntryEntity,
        advanceAmount: Double,
        advanceMode: PaymentMode,
        billItems: List<BillItemEntity>
    ) -> Unit,
    onUpdateExisting: (KhataEntryEntity) -> Unit
) {
    val isEditing = editingEntry != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember {
        mutableStateOf(editingEntry?.typeEnum ?: EntryType.UDHAAR)
    }

    // 1. Customer Details (pre-linked if opened from Customer Folder or editing)
    var customerName by remember {
        mutableStateOf(editingEntry?.customerName ?: prelinkedCustomer?.customerName ?: "")
    }
    var phone by remember {
        mutableStateOf(editingEntry?.phone ?: prelinkedCustomer?.phone ?: "")
    }
    var address by remember {
        mutableStateOf(editingEntry?.address ?: prelinkedCustomer?.address ?: "")
    }

    // 2A. Multi-Item Bill State (for New Samaan / Udhaar Bill)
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
    var discountType by remember { mutableStateOf(DiscountType.FLAT) }
    var discountValueText by remember { mutableStateOf("") }
    var includeGst by remember { mutableStateOf(true) }

    // 2B. Girvi / Legacy Single-Entry Edit Fields
    var itemName by remember { mutableStateOf(editingEntry?.itemName ?: "") }
    var purity by remember { mutableStateOf(editingEntry?.purity ?: "22K") }
    var grossWeight by remember {
        mutableStateOf(editingEntry?.grossWeightGrams?.takeIf { it > 0 }?.toString() ?: "")
    }
    var netWeight by remember {
        mutableStateOf(editingEntry?.netWeightGrams?.takeIf { it > 0 }?.toString() ?: "")
    }
    var totalAmountText by remember {
        mutableStateOf(
            editingEntry?.totalAmount?.takeIf { it > 0 }?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var interestRateText by remember {
        mutableStateOf(
            if (editingEntry != null && editingEntry.monthlyInterestRate > 0) {
                editingEntry.monthlyInterestRate.toString()
            } else "2.0"
        )
    }
    var estimatedReturnDateMillis by remember { mutableStateOf(editingEntry?.estimatedReturnDateMillis) }

    // Common Dates, Payments, Reminder & Notes
    var dateMillis by remember {
        mutableLongStateOf(editingEntry?.dateMillis ?: IndianFormatters.todayMillis())
    }
    var advancePaidText by remember { mutableStateOf("") }
    var advanceMode by remember { mutableStateOf(PaymentMode.CASH) }
    var notes by remember { mutableStateOf(editingEntry?.notes ?: "") }

    // Payment Reminder State (auto-shown when remaining due > 0)
    var enableReminder by remember { mutableStateOf(editingEntry?.dueReminderDateMillis != null) }
    var reminderDateMillis by remember {
        mutableLongStateOf(editingEntry?.dueReminderDateMillis ?: IndianFormatters.daysAheadMillis(7))
    }
    var reminderNote by remember { mutableStateOf(editingEntry?.dueReminderNote ?: "") }

    var validationError by remember { mutableStateOf<String?>(null) }
    var showEntryDatePicker by remember { mutableStateOf(false) }
    var showReturnDatePicker by remember { mutableStateOf(false) }
    var showReminderDatePicker by remember { mutableStateOf(false) }

    // Live Multi-Item Calculations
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

    // Quick customer suggestions when typing name/mobile on new entry
    val suggestedFolders = remember(customerName, phone, existingFolders, prelinkedCustomer, isEditing) {
        if (isEditing || prelinkedCustomer != null) {
            emptyList()
        } else {
            val nameQ = customerName.trim().lowercase()
            val phoneDigits = phone.filter { it.isDigit() }
            if (nameQ.length < 2 && phoneDigits.length < 3) {
                emptyList()
            } else {
                existingFolders.filter { folder ->
                    val folderDigits = folder.phone.filter { it.isDigit() }
                    val matchesName = nameQ.length >= 2 && folder.customerName.lowercase().contains(nameQ)
                    val matchesPhone = phoneDigits.length >= 3 && folderDigits.contains(phoneDigits)
                    val exactAlreadyFilled = folder.customerName.equals(customerName.trim(), ignoreCase = true) &&
                        folderDigits == phoneDigits
                    (matchesName || matchesPhone) && !exactAlreadyFilled
                }.take(4)
            }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEditing) "Khata Edit Karein" else "Naya Khata / New Bill",
                        style = MaterialTheme.typography.headlineSmall,
                        color = RoyalMaroon
                    )
                    Text(
                        text = when {
                            prelinkedCustomer != null -> "Customer Folder: ${prelinkedCustomer.customerName} (${prelinkedCustomer.phone})"
                            selectedType == EntryType.UDHAAR && !isEditing -> "Multi-item rate calculator, discount, GST & reminder"
                            selectedType == EntryType.UDHAAR -> stringResource(R.string.mode_udhaar_title)
                            else -> stringResource(R.string.mode_girvi_title)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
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

            // Mode A / Mode B Switcher (enabled on new entry)
            if (!isEditing) {
                Surface(
                    shape = RoundedCornerShape(15.dp),
                    color = WarmSurfaceVariant,
                    border = BorderStroke(1.dp, GoldenOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ModeTabButton(
                            label = "Samaan / New Bill",
                            icon = Icons.Outlined.AccountBalanceWallet,
                            selected = selectedType == EntryType.UDHAAR,
                            onClick = {
                                selectedType = EntryType.UDHAAR
                                validationError = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_tab_udhaar")
                        )
                        ModeTabButton(
                            label = "Girvi / Rehan",
                            icon = Icons.Outlined.Diamond,
                            selected = selectedType == EntryType.GIRVI,
                            onClick = {
                                selectedType = EntryType.GIRVI
                                validationError = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_tab_girvi")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Scrollable Unified Form Content
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // SECTION 1: CUSTOMER DETAILS
                SectionHeading("1. Grahak Vivaran (Customer Details)")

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
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it; validationError = null },
                        label = { Text("Grahak ka Naam *") },
                        placeholder = { Text("e.g., Rajeshwar Verma") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_customer_name")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { input ->
                                phone = input.filter { it.isDigit() || it == '+' || it == ' ' }.take(15)
                                validationError = null
                            },
                            label = { Text("Mobile Number *") },
                            placeholder = { Text("98XXXXXXXX") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_phone")
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Address / Village") },
                            placeholder = { Text("Bazar / Gaon") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_address")
                        )
                    }

                    // 1-tap returning customer auto-fill suggestions
                    if (suggestedFolders.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            suggestedFolders.forEach { folder ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        customerName = folder.customerName
                                        phone = folder.phone
                                        address = folder.address
                                        validationError = null
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.FolderSpecial,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    label = {
                                        Text("${folder.customerName} (${folder.phone.takeLast(4)})")
                                    }
                                )
                            }
                        }
                    }
                }

                // SECTION 2 & 3: EITHER MULTI-ITEM BILL CALCULATOR (New Udhaar) OR GIRVI / EDIT FLOW
                if (!isEditing && selectedType == EntryType.UDHAAR) {
                    // ITEMS LIST directly below Customer Details
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeading("2. Items List & Rate Calculator (${draftItems.size})")
                        Text(
                            text = "Subtotal: ${IndianFormatters.formatRupees(combinedSubtotal)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = RoyalMaroon
                        )
                    }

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

                    // "+ Add Another Item" button right inside Naya Khata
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

                    // SECTION 3: BILL SUMMARY, DISCOUNT, GST, ADVANCE, DUE & REMINDER
                    SectionHeading("3. Bill Summary & Payment")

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
                                        dateText = IndianFormatters.formatDate(dateMillis),
                                        onClick = { showEntryDatePicker = true },
                                        modifier = Modifier.width(155.dp)
                                    )
                                }

                                BreakdownRow(
                                    label = "Combined Subtotal (${draftItems.size} ${if (draftItems.size == 1) "item" else "items"})",
                                    value = IndianFormatters.formatRupees(billSummary.combinedSubtotal),
                                    bold = true
                                )

                                // Discount (% or Flat ₹)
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

                                // 3% GST Toggle (optional, applied after discount)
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

                                HorizontalDivider(color = GoldenOutline)

                                // Amount Paid / Advance
                                OutlinedTextField(
                                    value = advancePaidText,
                                    onValueChange = { advancePaidText = filterDecimal(it); validationError = null },
                                    label = { Text("Amount Paid / Advance (₹)") },
                                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                                    placeholder = { Text("0 (Full Udhaar) ya ${billSummary.grandTotal.toLong()}") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_advance_paid")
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
                                            modifier = Modifier.testTag("calculated_baaki_text")
                                        )
                                    }
                                }

                                // Payment Reminder Date picker (shown automatically when Remaining Due > 0)
                                AnimatedVisibility(visible = remainingDueBalance > 0.005) {
                                    Surface(
                                        color = GirviAmberBg.copy(alpha = 0.65f),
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
                                                    label = "Payment Reminder Date",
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
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Bill Notes (Optional)") },
                        placeholder = { Text("e.g., Box packed, hallmarked") },
                        maxLines = 2,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_notes")
                    )
                } else {
                    // GIRVI / REHAN MODE OR EDITING EXISTING ENTRY
                    SectionHeading(
                        if (selectedType == EntryType.UDHAAR) "Samaan Vivaran (Item)"
                        else "Girvi Rakhaya Samaan (Pledged Ornaments)"
                    )

                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it; validationError = null },
                        label = {
                            Text(
                                if (selectedType == EntryType.UDHAAR) "Samaan / Item Name *"
                                else "Girvi Samaan Vivaran *"
                            )
                        },
                        placeholder = {
                            Text(
                                if (selectedType == EntryType.UDHAAR) "e.g., Gold Ring, Chain, Payal"
                                else "e.g., Sone ka Mangalsutra & 2 Choodi"
                            )
                        },
                        singleLine = false,
                        maxLines = 2,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_item_name")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QUICK_ITEMS.forEach { preset ->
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

                    Text(
                        text = "Purity / Shuddhata",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PURITY_OPTIONS.forEach { option ->
                            FilterChip(
                                selected = purity == option,
                                onClick = { purity = option },
                                label = { Text(option) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalMaroon,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("purity_chip_$option")
                            )
                        }
                    }

                    if (selectedType == EntryType.UDHAAR) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = grossWeight,
                                onValueChange = { grossWeight = filterDecimal(it) },
                                label = { Text("Weight (grams)") },
                                suffix = { Text("g") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_weight")
                            )
                            DatePickerField(
                                label = "Date Given",
                                dateText = IndianFormatters.formatDate(dateMillis),
                                onClick = { showEntryDatePicker = true },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        SectionHeading("Hisaab (Amount)")
                        OutlinedTextField(
                            value = totalAmountText,
                            onValueChange = { totalAmountText = filterDecimal(it); validationError = null },
                            label = { Text("Total Amount (Kitne ka diya) *") },
                            prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_total_amount")
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = grossWeight,
                                onValueChange = { grossWeight = filterDecimal(it) },
                                label = { Text("Gross Wt (g)") },
                                placeholder = { Text("e.g., 18.4") },
                                suffix = { Text("g") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_gross_weight")
                            )
                            OutlinedTextField(
                                value = netWeight,
                                onValueChange = { netWeight = filterDecimal(it) },
                                label = { Text("Net Wt (g)") },
                                placeholder = { Text("e.g., 17.6") },
                                suffix = { Text("g") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_net_weight")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DatePickerField(
                                label = "Date Girvi Rakha",
                                dateText = IndianFormatters.formatDate(dateMillis),
                                onClick = { showEntryDatePicker = true },
                                modifier = Modifier.weight(1f)
                            )
                            DatePickerField(
                                label = "Est. Return (Opt.)",
                                dateText = estimatedReturnDateMillis?.let { IndianFormatters.formatDate(it) } ?: "Set Date",
                                onClick = { showReturnDatePicker = true },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        SectionHeading("Girvi Raashi & Byaj (Loan & Interest)")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = totalAmountText,
                                onValueChange = { totalAmountText = filterDecimal(it); validationError = null },
                                label = { Text("Girvi Amount Given *") },
                                prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .testTag("input_girvi_amount")
                            )
                            OutlinedTextField(
                                value = interestRateText,
                                onValueChange = { interestRateText = filterDecimal(it); validationError = null },
                                label = { Text("Byaj % / mo") },
                                suffix = { Text("%") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .testTag("input_interest_rate")
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            QUICK_RATES.forEach { rate ->
                                FilterChip(
                                    selected = interestRateText == rate,
                                    onClick = { interestRateText = rate },
                                    label = { Text("$rate% / mo") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = HeritageGold,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes / Locker No. (Optional)") },
                        placeholder = { Text("e.g., Packet #G-105 ya koi vishesh jaankari") },
                        maxLines = 2,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_notes")
                    )
                }

                // Validation Error Banner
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

                Spacer(modifier = Modifier.height(4.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sticky Primary Submit Button
            Button(
                onClick = {
                    val trimmedName = customerName.trim()
                    val trimmedPhone = phone.trim()

                    if (trimmedName.isEmpty()) {
                        validationError = "Kripya Grahak ka Naam darj karein."
                        return@Button
                    }
                    if (trimmedPhone.length < 7) {
                        validationError = "Customer Folder ke liye sahi Mobile Number darj karein."
                        return@Button
                    }

                    if (!isEditing && selectedType == EntryType.UDHAAR) {
                        // Validate Multi-Item Bill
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
                        if (advanceVal > billSummary.grandTotal + 0.01) {
                            validationError = "Amount Paid Grand Total se zyada nahi ho sakti."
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
                            customerName = trimmedName,
                            phone = trimmedPhone,
                            address = address.trim(),
                            itemName = displayItemTitle,
                            purity = firstPurity,
                            grossWeightGrams = totalWeight,
                            netWeightGrams = totalWeight,
                            dateMillis = dateMillis,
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

                        onSaveNew(newEntry, advanceVal, advanceMode, billItemEntities)
                        onDismiss()
                    } else {
                        // Validate Girvi or Edit Existing Entry
                        val trimmedItem = itemName.trim()
                        val parsedTotal = totalAmountText.toDoubleOrNull()
                        val parsedRate = interestRateText.toDoubleOrNull() ?: 0.0
                        val parsedGross = grossWeight.toDoubleOrNull() ?: 0.0
                        val parsedNet = netWeight.toDoubleOrNull() ?: parsedGross

                        when {
                            trimmedItem.isEmpty() -> validationError = "Kripya Samaan / Ornament ka naam darj karein."
                            parsedTotal == null || parsedTotal <= 0.0 -> validationError = "Kripya sahi Raashi (Amount > 0) darj karein."
                            selectedType == EntryType.GIRVI && parsedRate < 0.0 ->
                                validationError = "Byaj dar 0 ya usse adhik honi chahiye."
                            else -> {
                                val builtEntry = (editingEntry ?: KhataEntryEntity(
                                    customerName = trimmedName,
                                    phone = trimmedPhone,
                                    itemName = trimmedItem,
                                    totalAmount = parsedTotal
                                )).copy(
                                    entryType = selectedType.name,
                                    customerName = trimmedName,
                                    phone = trimmedPhone,
                                    address = address.trim(),
                                    itemName = trimmedItem,
                                    purity = purity,
                                    grossWeightGrams = parsedGross,
                                    netWeightGrams = if (selectedType == EntryType.GIRVI) parsedNet else parsedGross,
                                    dateMillis = dateMillis,
                                    totalAmount = parsedTotal,
                                    monthlyInterestRate = if (selectedType == EntryType.GIRVI) parsedRate else 0.0,
                                    estimatedReturnDateMillis = if (selectedType == EntryType.GIRVI) estimatedReturnDateMillis else null,
                                    notes = notes.trim(),
                                    isSample = false
                                )
                                if (isEditing) {
                                    onUpdateExisting(builtEntry)
                                } else {
                                    onSaveNew(builtEntry, 0.0, advanceMode, emptyList())
                                }
                                onDismiss()
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalMaroon,
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, HeritageGoldBright.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_khata_button")
            ) {
                Text(
                    text = when {
                        isEditing -> stringResource(R.string.action_update)
                        selectedType == EntryType.UDHAAR -> "Save to Customer Folder (${IndianFormatters.formatRupees(billSummary.grandTotal)})"
                        else -> stringResource(R.string.action_save)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showEntryDatePicker) {
        IndianDatePickerDialog(
            initialMillis = dateMillis,
            onDismiss = { showEntryDatePicker = false },
            onConfirm = { picked ->
                dateMillis = picked
                showEntryDatePicker = false
            }
        )
    }

    if (showReturnDatePicker) {
        IndianDatePickerDialog(
            initialMillis = estimatedReturnDateMillis ?: IndianFormatters.todayMillis(),
            onDismiss = { showReturnDatePicker = false },
            onConfirm = { picked ->
                estimatedReturnDateMillis = picked
                showReturnDatePicker = false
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
private fun ModeTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        color = if (selected) RoyalMaroon else Color.Transparent,
        shape = RoundedCornerShape(11.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) HeritageGoldContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = RoyalMaroon,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
fun DatePickerField(
    label: String,
    dateText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        OutlinedTextField(
            value = dateText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = stringResource(R.string.cd_pick_date),
                    tint = RoyalMaroon
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onClick)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndianDatePickerDialog(
    initialMillis: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let(onConfirm) ?: onDismiss()
                }
            ) {
                Text("Select", fontWeight = FontWeight.Bold, color = RoyalMaroon)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    ) {
        DatePicker(state = pickerState)
    }
}

internal fun filterDecimal(raw: String): String {
    var dotSeen = false
    val sb = StringBuilder()
    for (ch in raw) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == '.' && !dotSeen) {
            dotSeen = true
            sb.append(ch)
        }
    }
    return sb.toString()
}
