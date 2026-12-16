package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.EntryType
import com.example.data.KhataEntryWithPayments
import com.example.data.PaymentMode
import com.example.ui.theme.GirviAmber
import com.example.ui.theme.GirviAmberBg
import com.example.ui.theme.GoldenOutline
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldContainer
import com.example.ui.theme.IvoryBackground
import com.example.ui.theme.JamaEmerald
import com.example.ui.theme.JamaEmeraldBg
import com.example.ui.theme.OnHeritageGoldContainer
import com.example.ui.theme.RoyalMaroon
import com.example.ui.theme.RoyalMaroonContainer
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.UdhaarCrimson
import com.example.ui.theme.UdhaarCrimsonBg
import com.example.util.IndianFormatters
import kotlin.math.max

@Composable
fun JamaPaymentDialog(
    item: KhataEntryWithPayments,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double, dateMillis: Long, mode: PaymentMode, note: String) -> Unit
) {
    val isUdhaar = item.entry.typeEnum == EntryType.UDHAAR
    val suggestedAmount = if (isUdhaar) item.udhaarBaaki else item.effectiveGirviPayable
    var amountText by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(PaymentMode.CASH) }
    var dateMillis by remember { mutableLongStateOf(IndianFormatters.todayMillis()) }
    var note by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Payments,
                    contentDescription = null,
                    tint = RoyalMaroon
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = stringResource(R.string.action_jama_karein),
                        style = MaterialTheme.typography.headlineSmall,
                        color = RoyalMaroon
                    )
                    Text(
                        text = item.entry.customerName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = if (isUdhaar) UdhaarCrimsonBg else GirviAmberBg,
                    shape = RoundedCornerShape(12.dp),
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
                            text = if (isUdhaar) "Baaki Raashi" else "Anumanit Kul Deey",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = IndianFormatters.formatRupees(suggestedAmount),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isUdhaar) UdhaarCrimson else GirviAmber
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = filterDecimal(it); errorText = null },
                    label = { Text("Jama Raashi (₹) *") },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jama_amount_input")
                )

                // Quick Fill Full Balance chip
                if (suggestedAmount > 0) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = {
                                amountText = if (suggestedAmount % 1.0 == 0.0) {
                                    suggestedAmount.toLong().toString()
                                } else {
                                    suggestedAmount.toString()
                                }
                                errorText = null
                            },
                            label = { Text("Full (${IndianFormatters.formatRupees(suggestedAmount)})") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = JamaEmeraldBg,
                                labelColor = JamaEmerald
                            )
                        )
                        val half = (suggestedAmount / 2.0).toLong()
                        if (half > 0) {
                            FilterChip(
                                selected = false,
                                onClick = { amountText = half.toString(); errorText = null },
                                label = { Text("50% (${IndianFormatters.formatRupees(half.toDouble())})") }
                            )
                        }
                    }
                }

                Text(
                    text = "Payment Mode",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    PaymentMode.entries.forEach { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalMaroon,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                DatePickerField(
                    label = "Jama Date",
                    dateText = IndianFormatters.formatDate(dateMillis),
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Vivaran / Note (Optional)") },
                    placeholder = { Text("e.g., GPay se bheja / Counter cash") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = UdhaarCrimson
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    if (amt == null || amt <= 0.0) {
                        errorText = "Kripya sahi Jama Raashi darj karein."
                    } else {
                        onConfirmPayment(amt, dateMillis, selectedMode, note.trim())
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalMaroon, contentColor = Color.White),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_jama_button")
            ) {
                Text("Jama Save Karein")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )

    if (showDatePicker) {
        IndianDatePickerDialog(
            initialMillis = dateMillis,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                dateMillis = picked
                showDatePicker = false
            }
        )
    }
}

@Composable
fun GirviSettleDialog(
    item: KhataEntryWithPayments,
    onDismiss: () -> Unit,
    onConfirmSettle: (
        finalInterest: Double,
        netPayable: Double,
        settlementDateMillis: Long,
        mode: PaymentMode,
        note: String
    ) -> Unit
) {
    val entry = item.entry
    var settlementDateMillis by remember { mutableLongStateOf(IndianFormatters.todayMillis()) }
    val calc = remember(settlementDateMillis, entry.totalAmount, entry.monthlyInterestRate, entry.dateMillis) {
        IndianFormatters.calculateGirviInterest(
            principal = entry.totalAmount,
            monthlyRatePercent = entry.monthlyInterestRate,
            startMillis = entry.dateMillis,
            endMillis = settlementDateMillis
        )
    }

    var interestText by remember {
        mutableStateOf(calc.calculatedInterest.toLong().toString())
    }
    LaunchedEffect(settlementDateMillis) {
        interestText = calc.calculatedInterest.toLong().toString()
    }

    var selectedMode by remember { mutableStateOf(PaymentMode.CASH) }
    var note by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val editedInterest = interestText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val grossDue = entry.totalAmount + editedInterest
    val netPayable = max(0.0, grossDue - item.totalJama)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Key,
                    contentDescription = null,
                    tint = HeritageGold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Girvi Chhudayein",
                        style = MaterialTheme.typography.headlineSmall,
                        color = RoyalMaroon
                    )
                    Text(
                        text = "${entry.customerName} • ${entry.itemName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DatePickerField(
                    label = "Chhudai Date (Settlement)",
                    dateText = IndianFormatters.formatDate(settlementDateMillis),
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                )

                // Auto Calculation Breakdown Card
                Surface(
                    color = IvoryBackground,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GoldenOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SummaryLine("Girvi Date", IndianFormatters.formatDate(entry.dateMillis))
                        SummaryLine("Kul Samay", calc.durationLabel, valueColor = RoyalMaroon)
                        SummaryLine("Byaj Dar", "${entry.monthlyInterestRate}% per month")
                        SummaryLine("Girvi Mool (Principal)", IndianFormatters.formatRupees(entry.totalAmount))
                        SummaryLine(
                            "Auto-Calculated Byaj",
                            IndianFormatters.formatRupees(calc.calculatedInterest),
                            valueColor = GirviAmber
                        )
                        if (item.totalJama > 0) {
                            SummaryLine(
                                "Pehle Jama (Less)",
                                "-${IndianFormatters.formatRupees(item.totalJama)}",
                                valueColor = JamaEmerald
                            )
                        }
                    }
                }

                // Editable / Waivable Interest Input
                OutlinedTextField(
                    value = interestText,
                    onValueChange = { interestText = filterDecimal(it) },
                    label = { Text("Final Byaj (Edit / Waive karein)") },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settle_interest_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = editedInterest == 0.0,
                        onClick = { interestText = "0" },
                        label = { Text("Byaj Maaf (₹0)") },
                        modifier = Modifier.testTag("waive_interest_chip")
                    )
                    FilterChip(
                        selected = editedInterest == calc.calculatedInterest,
                        onClick = { interestText = calc.calculatedInterest.toLong().toString() },
                        label = { Text("Auto (${IndianFormatters.formatRupees(calc.calculatedInterest)})") }
                    )
                }

                // Net Payable Banner
                Surface(
                    color = HeritageGoldContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, HeritageGold),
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
                                text = "Kul Chhudai Raashi",
                                style = MaterialTheme.typography.labelMedium,
                                color = OnHeritageGoldContainer
                            )
                            Text(
                                text = "Mool + Final Byaj − Jama",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnHeritageGoldContainer.copy(alpha = 0.8f)
                            )
                        }
                        Text(
                            text = IndianFormatters.formatRupees(netPayable),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoyalMaroon,
                            modifier = Modifier.testTag("settle_net_payable")
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf(PaymentMode.CASH, PaymentMode.UPI, PaymentMode.BANK).forEach { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalMaroon,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Chhudai Note (Optional)") },
                    placeholder = { Text("e.g., Samaan surakshit wapas diya") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmSettle(editedInterest, netPayable, settlementDateMillis, selectedMode, note.trim())
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = HeritageGold, contentColor = Color.White),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_settle_girvi_button")
            ) {
                Text("Chhudayein & Close")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )

    if (showDatePicker) {
        IndianDatePickerDialog(
            initialMillis = settlementDateMillis,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                settlementDateMillis = picked
                showDatePicker = false
            }
        )
    }
}

@Composable
fun ParchiReceiptDialog(
    item: KhataEntryWithPayments,
    onDismiss: () -> Unit,
    onCopyWhatsApp: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onPrintParchi: () -> Unit
) {
    val e = item.entry
    val isGirvi = e.typeEnum == EntryType.GIRVI
    val isSettled = item.isEffectivelySettled

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, HeritageGold),
            shadowElevation = 10.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Royal Maroon Heritage Parchi Header Band
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(com.example.ui.theme.RoyalVelvetGradientBrush)
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog),
                            tint = com.example.ui.theme.HeritageGoldBright
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.shri_ganeshay),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = com.example.ui.theme.HeritageGoldBright
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "ABHISHEK JEWELLERS",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = com.example.ui.theme.PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isGirvi) "Girvi / Rehan Khata Parchi" else "Samaan / Udhaar Khata Parchi",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        RoyalDiamondDivider(
                            lineColor = com.example.ui.theme.HeritageGoldLight,
                            diamondColor = com.example.ui.theme.HeritageGoldBright,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }

                // Brushed Gold Seam Trim
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(com.example.ui.theme.BrushedGoldHorizontalBrush)
                )

                // Parchment Body with Corner Filigree Ornament
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(com.example.ui.theme.ChampagneTint.copy(alpha = 0.35f))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Parchi Meta + Heritage Stamp Seal Row
                        Surface(
                            color = IvoryBackground,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GoldenOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Parchi #AJ-${e.id}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = RoyalMaroon
                                    )
                                    Text(
                                        text = "Date: ${IndianFormatters.formatDate(e.dateMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                // Heritage Seal Stamp
                                val stampColor = when {
                                    isSettled -> JamaEmerald
                                    isGirvi -> GirviAmber
                                    else -> UdhaarCrimson
                                }
                                val stampText = when {
                                    isSettled && isGirvi -> "CHHUDA • RELEASED"
                                    isSettled -> "CHUKTA • SETTLED"
                                    isGirvi -> "GIRVI ACTIVE"
                                    else -> "UDHAAR BAAKI"
                                }
                                Surface(
                                    color = stampColor.copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.2.dp, stampColor.copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = stampText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = stampColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Filigree-framed Ledger Details Box
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GoldenOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind {
                                        drawGoldCornerFiligree(
                                            color = HeritageGold.copy(alpha = 0.55f),
                                            insetPx = 6.dp.toPx(),
                                            armLengthPx = 14.dp.toPx(),
                                            strokeWidthPx = 1.4.dp.toPx()
                                        )
                                    }
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                SummaryLine("Grahak", e.customerName, boldValue = true)
                                if (e.phone.isNotBlank()) SummaryLine("Mobile", e.phone)
                                if (e.address.isNotBlank()) SummaryLine("Pata", e.address)
                                HorizontalDivider(color = SubtleDivider)
                                SummaryLine("Samaan", e.itemName, boldValue = true)
                                SummaryLine("Purity", e.purity, valueColor = OnHeritageGoldContainer, boldValue = true)
                                if (e.grossWeightGrams > 0) {
                                    val wt = if (isGirvi && e.netWeightGrams > 0 && e.netWeightGrams != e.grossWeightGrams) {
                                        "Gross ${IndianFormatters.formatWeight(e.grossWeightGrams)} / Net ${IndianFormatters.formatWeight(e.netWeightGrams)}"
                                    } else {
                                        IndianFormatters.formatWeight(e.grossWeightGrams)
                                    }
                                    SummaryLine("Weight", wt)
                                }

                                HorizontalDivider(color = SubtleDivider)

                                if (isGirvi) {
                                    val calc = item.liveGirviInterest
                                    SummaryLine("Girvi Raashi (Mool)", IndianFormatters.formatRupees(e.totalAmount), boldValue = true)
                                    SummaryLine("Byaj Dar", "${e.monthlyInterestRate}% / month")
                                    if (isSettled) {
                                        SummaryLine("Final Byaj", IndianFormatters.formatRupees(e.settledInterestAmount))
                                        SummaryLine("Kul Jama", IndianFormatters.formatRupees(item.totalJama), valueColor = JamaEmerald, boldValue = true)
                                    } else {
                                        SummaryLine("Samay", calc.durationLabel)
                                        SummaryLine("Anumanit Byaj", IndianFormatters.formatRupees(calc.calculatedInterest), valueColor = GirviAmber)
                                        if (item.totalJama > 0) {
                                            SummaryLine("Abhi tak Jama", IndianFormatters.formatRupees(item.totalJama), valueColor = JamaEmerald)
                                        }
                                        SummaryLine("Anumanit Kul Deey", IndianFormatters.formatRupees(item.effectiveGirviPayable), valueColor = RoyalMaroon, boldValue = true)
                                    }
                                } else {
                                    SummaryLine("Kul Raashi", IndianFormatters.formatRupees(e.totalAmount), boldValue = true)
                                    SummaryLine("Kul Jama", IndianFormatters.formatRupees(item.totalJama), valueColor = JamaEmerald)
                                    SummaryLine(
                                        label = if (isSettled) "Status" else "Baaki Raashi",
                                        value = if (isSettled) "SETTLED / CHUKTA" else IndianFormatters.formatRupees(item.udhaarBaaki),
                                        valueColor = if (isSettled) JamaEmerald else UdhaarCrimson,
                                        boldValue = true
                                    )
                                }

                                if (item.sortedPayments.isNotEmpty()) {
                                    HorizontalDivider(color = SubtleDivider)
                                    Text(
                                        text = "Jama Vivaran (${item.sortedPayments.size})",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = RoyalMaroon
                                    )
                                    item.sortedPayments.forEach { p ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${IndianFormatters.formatDate(p.dateMillis)} • ${p.mode}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = IndianFormatters.formatRupees(p.amount),
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = JamaEmerald
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Parchi Actions: Copy WhatsApp, Share, Print/PDF
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onCopyWhatsApp,
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = JamaEmerald, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("parchi_copy_whatsapp")
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(stringResource(R.string.parchi_copy_whatsapp), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onShareWhatsApp,
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(1.dp, RoyalMaroon),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalMaroon),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(0.85f)
                                .height(48.dp)
                                .testTag("parchi_share_button")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.parchi_share), maxLines = 1)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onPrintParchi,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.2.dp, HeritageGold),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = com.example.ui.theme.ChampagneTint,
                            contentColor = RoyalMaroon
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("parchi_print_button")
                    ) {
                        Icon(Icons.Outlined.Print, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.parchi_print), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupToolsSheet(
    sampleCount: Int,
    totalCount: Int,
    onDismiss: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJsonMerge: () -> Unit,
    onImportJsonReplace: () -> Unit,
    onClearSampleData: () -> Unit,
    onReloadSampleData: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmClearSamples by remember { mutableStateOf(false) }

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
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Backup, Export & Sample Data",
                style = MaterialTheme.typography.headlineSmall,
                color = RoyalMaroon
            )
            Text(
                text = "Abhi kul $totalCount khata entries safe offline database mein stored hain.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(2.dp))

            BackupActionCard(
                title = stringResource(R.string.backup_export_csv),
                subtitle = "Excel / Google Sheets ke liye poora khata (.csv)",
                icon = Icons.Outlined.TableView,
                accentColor = JamaEmerald,
                onClick = { onDismiss(); onExportCsv() },
                testTag = "export_csv_button"
            )

            BackupActionCard(
                title = stringResource(R.string.backup_export_json),
                subtitle = "Sabhi entries aur payment history ka full backup (.json)",
                icon = Icons.Outlined.Download,
                accentColor = RoyalMaroon,
                onClick = { onDismiss(); onExportJson() },
                testTag = "export_json_button"
            )

            BackupActionCard(
                title = "Import JSON Backup (Merge)",
                subtitle = "Backup entries ko maujooda khate mein jodein",
                icon = Icons.Outlined.FileUpload,
                accentColor = HeritageGold,
                onClick = { onDismiss(); onImportJsonMerge() },
                testTag = "import_json_merge_button"
            )

            BackupActionCard(
                title = "Restore JSON Backup (Replace All)",
                subtitle = "Poora khata JSON backup file se replace karein",
                icon = Icons.Outlined.Restore,
                accentColor = GirviAmber,
                onClick = { onDismiss(); onImportJsonReplace() },
                testTag = "import_json_replace_button"
            )

            HorizontalDivider(color = SubtleDivider, modifier = Modifier.padding(vertical = 4.dp))

            if (sampleCount > 0) {
                BackupActionCard(
                    title = "${stringResource(R.string.backup_clear_sample)} ($sampleCount)",
                    subtitle = "Sirf pre-loaded demo entries hatayein, aapke real khate surakshit rahenge",
                    icon = Icons.Outlined.DeleteSweep,
                    accentColor = UdhaarCrimson,
                    onClick = { confirmClearSamples = true },
                    testTag = "clear_sample_data_button"
                )
            } else {
                BackupActionCard(
                    title = stringResource(R.string.backup_reload_sample),
                    subtitle = "Testing ke liye realistic Udhaar aur Girvi sample entries load karein",
                    icon = Icons.Outlined.Restore,
                    accentColor = RoyalMaroon,
                    onClick = { onDismiss(); onReloadSampleData() },
                    testTag = "reload_sample_data_button"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (confirmClearSamples) {
        AlertDialog(
            onDismissRequest = { confirmClearSamples = false },
            title = { Text("Sample Data Hatayein?", color = RoyalMaroon) },
            text = {
                Text("Kya aap sabhi $sampleCount sample entries hatana chahte hain? Aapki banayi hui real customer entries safe rahengi.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmClearSamples = false
                        onDismiss()
                        onClearSampleData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdhaarCrimson, contentColor = Color.White)
                ) {
                    Text("Haan, Hatayein")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearSamples = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun BackupActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = IvoryBackground,
        border = BorderStroke(1.dp, GoldenOutline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(42.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    boldValue: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (boldValue) FontWeight.Bold else FontWeight.Medium
            ),
            color = valueColor,
            textAlign = TextAlign.End
        )
    }
}
