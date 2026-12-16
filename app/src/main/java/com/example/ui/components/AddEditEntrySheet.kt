package com.example.ui.components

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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import com.example.R
import com.example.data.EntryType
import com.example.data.KhataEntryEntity
import com.example.data.PaymentMode
import com.example.ui.theme.GoldenOutline
import com.example.ui.theme.HeritageGold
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
    editingEntry: KhataEntryEntity? = null,
    onDismiss: () -> Unit,
    onSaveNew: (KhataEntryEntity, Double, PaymentMode) -> Unit,
    onUpdateExisting: (KhataEntryEntity) -> Unit
) {
    val isEditing = editingEntry != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember {
        mutableStateOf(editingEntry?.typeEnum ?: EntryType.UDHAAR)
    }
    var customerName by remember { mutableStateOf(editingEntry?.customerName ?: "") }
    var phone by remember { mutableStateOf(editingEntry?.phone ?: "") }
    var address by remember { mutableStateOf(editingEntry?.address ?: "") }
    var itemName by remember { mutableStateOf(editingEntry?.itemName ?: "") }
    var purity by remember { mutableStateOf(editingEntry?.purity ?: "22K") }
    var grossWeight by remember {
        mutableStateOf(
            editingEntry?.grossWeightGrams?.takeIf { it > 0 }?.toString() ?: ""
        )
    }
    var netWeight by remember {
        mutableStateOf(
            editingEntry?.netWeightGrams?.takeIf { it > 0 }?.toString() ?: ""
        )
    }
    var dateMillis by remember {
        mutableLongStateOf(editingEntry?.dateMillis ?: IndianFormatters.todayMillis())
    }
    var totalAmountText by remember {
        mutableStateOf(
            editingEntry?.totalAmount?.takeIf { it > 0 }?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var advancePaidText by remember { mutableStateOf("") }
    var advanceMode by remember { mutableStateOf(PaymentMode.CASH) }
    var interestRateText by remember {
        mutableStateOf(
            if (editingEntry != null && editingEntry.monthlyInterestRate > 0) {
                editingEntry.monthlyInterestRate.toString()
            } else "2.0"
        )
    }
    var estimatedReturnDateMillis by remember { mutableStateOf(editingEntry?.estimatedReturnDateMillis) }
    var notes by remember { mutableStateOf(editingEntry?.notes ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    var showEntryDatePicker by remember { mutableStateOf(false) }
    var showReturnDatePicker by remember { mutableStateOf(false) }

    val totalAmountVal = totalAmountText.toDoubleOrNull() ?: 0.0
    val advanceVal = advancePaidText.toDoubleOrNull() ?: 0.0
    val calculatedBaaki = max(0.0, totalAmountVal - advanceVal)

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
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isEditing) "Khata Edit Karein" else "Naya Khata Jodein",
                        style = MaterialTheme.typography.headlineSmall,
                        color = RoyalMaroon
                    )
                    Text(
                        text = if (selectedType == EntryType.UDHAAR) {
                            stringResource(R.string.mode_udhaar_title)
                        } else {
                            stringResource(R.string.mode_girvi_title)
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

            Spacer(modifier = Modifier.height(8.dp))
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
                            label = "Samaan / Udhaar",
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
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Scrollable Form Content
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Section 1: Customer Details
                SectionHeading("Grahak Vivaran (Customer)")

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
                        label = { Text("Pata / Address") },
                        placeholder = { Text("Bazar / Mohalla") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_address")
                    )
                }

                // Section 2: Ornament Details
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

                // Quick ornament chips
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

                // Purity Chips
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

                // Weight Inputs
                if (selectedType == EntryType.UDHAAR) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = grossWeight,
                            onValueChange = { grossWeight = filterDecimal(it) },
                            label = { Text("Weight (grams)") },
                            placeholder = { Text("e.g., 12.5") },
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
                }

                // Section 3: Amounts & Interest
                SectionHeading(
                    if (selectedType == EntryType.UDHAAR) "Hisaab (Amount & Advance)"
                    else "Girvi Raashi & Byaj (Loan & Interest)"
                )

                if (selectedType == EntryType.UDHAAR) {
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

                    if (!isEditing) {
                        OutlinedTextField(
                            value = advancePaidText,
                            onValueChange = { advancePaidText = filterDecimal(it); validationError = null },
                            label = { Text("Jama / Advance Paid (Kitna jama kiya)") },
                            prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                            placeholder = { Text("0") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_advance_paid")
                        )

                        if (advanceVal > 0.0) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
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

                        // Live Auto-Calculated Baaki Highlight Box
                        Surface(
                            color = if (calculatedBaaki > 0) UdhaarCrimsonBg else HeritageGoldContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (calculatedBaaki > 0) UdhaarCrimson.copy(alpha = 0.35f) else HeritageGold
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Auto-Calculated Baaki",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Total − Jama",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = IndianFormatters.formatRupees(calculatedBaaki),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (calculatedBaaki > 0) UdhaarCrimson else JamaEmerald,
                                    modifier = Modifier.testTag("calculated_baaki_text")
                                )
                            }
                        }
                    }
                } else {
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
                    val trimmedItem = itemName.trim()
                    val parsedTotal = totalAmountText.toDoubleOrNull()
                    val parsedAdvance = advancePaidText.toDoubleOrNull() ?: 0.0
                    val parsedRate = interestRateText.toDoubleOrNull() ?: 0.0
                    val parsedGross = grossWeight.toDoubleOrNull() ?: 0.0
                    val parsedNet = netWeight.toDoubleOrNull() ?: parsedGross

                    when {
                        trimmedName.isEmpty() -> validationError = "Kripya Grahak ka Naam darj karein."
                        trimmedPhone.length < 7 -> validationError = "Kripya sahi Mobile Number darj karein."
                        trimmedItem.isEmpty() -> validationError = "Kripya Samaan / Ornament ka naam darj karein."
                        parsedTotal == null || parsedTotal <= 0.0 -> validationError = "Kripya sahi Raashi (Amount > 0) darj karein."
                        !isEditing && selectedType == EntryType.UDHAAR && parsedAdvance > parsedTotal ->
                            validationError = "Advance Jama kul raashi se zyada nahi ho sakta."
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
                                onSaveNew(
                                    builtEntry,
                                    if (selectedType == EntryType.UDHAAR) parsedAdvance else 0.0,
                                    advanceMode
                                )
                            }
                            onDismiss()
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalMaroon,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_khata_button")
            ) {
                Text(
                    text = if (isEditing) stringResource(R.string.action_update) else stringResource(R.string.action_save),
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
